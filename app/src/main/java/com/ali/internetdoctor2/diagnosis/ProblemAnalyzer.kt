package com.ali.internetdoctor2.diagnosis

import android.content.Context
import com.ali.internetdoctor2.data.ConnectionType
import com.ali.internetdoctor2.data.DiagnosisResult
import com.ali.internetdoctor2.data.LineQuality
import com.ali.internetdoctor2.data.ModemSettings
import com.ali.internetdoctor2.data.TestServer
import com.ali.internetdoctor2.network.NetworkInfoProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedOutputStream
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL

class ProblemAnalyzer(private val context: Context) {
    private val networkInfoProvider = NetworkInfoProvider(context)

    suspend fun analyzeNetwork(server: TestServer = TestServer.GOOGLE_DNS): DiagnosisResult =
        withContext(Dispatchers.IO) {
            try {
                val pingResult = measurePingRobust()
                val downloadSpeed = measureDownloadRobust()
                val uploadSpeed = measureUploadRobust()
                val signalStrength = networkInfoProvider.getWifiSignalStrength()

                val quality = LineQuality(
                    pingMs = pingResult.avgPing,
                    downloadSpeedMbps = downloadSpeed,
                    uploadSpeedMbps = uploadSpeed,
                    packetLossPercent = pingResult.packetLoss,
                    signalStrengthDbm = signalStrength,
                    jitterMs = pingResult.jitter
                )
                evaluateQuality(quality, server)
            } catch (e: Exception) {
                DiagnosisResult(false, "❌ خطا در اندازه‌گیری:\n${e.message}", null, null)
            }
        }

    private fun measurePingRobust(): PingResult {
        val times = mutableListOf<Long>()
        val attempts = 5
        val tcpHosts = listOf("1.1.1.1", "8.8.8.8", "208.67.222.222", "185.228.168.9", "45.156.127.174")
        repeat(attempts) { i ->
            try {
                val host = tcpHosts[i % tcpHosts.size]
                val start = System.currentTimeMillis()
                val socket = Socket()
                socket.connect(InetSocketAddress(host, 443), 3000)
                times.add(System.currentTimeMillis() - start)
                socket.close()
            } catch (e: Exception) {
                try {
                    val host = tcpHosts[i % tcpHosts.size]
                    val start = System.currentTimeMillis()
                    val socket = Socket()
                    socket.connect(InetSocketAddress(host, 80), 3000)
                    times.add(System.currentTimeMillis() - start)
                    socket.close()
                } catch (e2: Exception) { }
            }
        }
        val successCount = times.size
        val avgPing = if (successCount > 0) times.sum() / successCount else 999L
        val packetLoss = ((attempts - successCount) * 100.0) / attempts
        val jitter = if (times.size > 1) {
            val avg = times.average()
            Math.sqrt(times.sumOf { (it - avg) * (it - avg) } / times.size).toLong()
        } else 0L
        return PingResult(avgPing, packetLoss, jitter)
    }

    // ✅ ✅ ✅ روش جدید: socket خام + IP های مستقیم
    private fun measureDownloadRobust(): Double {
        // روش ۱: socket خام با IP های مستقیم (سریع‌ترین)
        val rawSpeed = measureDownloadRawSocket()
        if (rawSpeed > 0) return rawSpeed

        // روش ۲: HTTP با IP های مستقیم
        val httpSpeed = measureDownloadHttp()
        if (httpSpeed > 0) return httpSpeed

        return 0.0
    }

    // ✅ روش socket خام - بدون HTTPS handshake
    private fun measureDownloadRawSocket(): Double {
        // IP های مستقیم سرورهای ایرانی (بدون نیاز به DNS)
        val servers = listOf(
            Triple("178.216.249.133", 80, "digikala"),
            Triple("185.143.33.33", 80, "aparat"),
            Triple("185.166.105.105", 80, "snapp"),
            Triple("141.101.120.13", 80, "cloudflare"),
            Triple("104.16.132.229", 80, "innersloth")
        )

        for ((ip, port, _) in servers) {
            try {
                val start = System.currentTimeMillis()
                val socket = Socket()
                socket.connect(InetSocketAddress(ip, port), 5000)
                socket.soTimeout = 8000

                // درخواست HTTP ساده
                val request = "GET / HTTP/1.1\r\nHost: $ip\r\nConnection: close\r\n\r\n"
                socket.getOutputStream().write(request.toByteArray())

                // خواندن پاسخ
                val buffer = ByteArray(65536)
                var totalBytes = 0L
                var bytesRead: Int
                while (socket.getInputStream().read(buffer).also { bytesRead = it } != -1) {
                    totalBytes += bytesRead
                    if (totalBytes >= 2_000_000) break
                    if (System.currentTimeMillis() - start > 8000) break
                }
                socket.close()

                val dur = (System.currentTimeMillis() - start) / 1000.0
                if (dur > 0 && totalBytes > 10000) {
                    return String.format("%.2f", (totalBytes * 8.0) / (dur * 1_000_000)).toDouble()
                }
            } catch (e: Exception) {
                continue
            }
        }
        return 0.0
    }

    // ✅ روش HTTP با timeout بیشتر و buffer بزرگ‌تر
    private fun measureDownloadHttp(): Double {
        val urls = listOf(
            "http://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js",
            "http://code.jquery.com/jquery-3.7.0.min.js",
            "http://unpkg.com/react-dom@18/umd/react-dom.production.min.js",
            "http://cdnjs.cloudflare.com/ajax/libs/jquery/3.7.0/jquery.min.js",
            "http://registry.npmjs.org/react/-/react-18.2.0.tgz",
            "http://www.google.com/",
            "http://www.gstatic.com/generate_204"
        )

        for (u in urls) {
            val speed = tryDownload(u)
            if (speed > 0) return speed
            Thread.sleep(200)
        }
        return 0.0
    }

    private fun tryDownload(link: String): Double {
        return try {
            val startTime = System.currentTimeMillis()
            val connection = URL(link).openConnection() as HttpURLConnection
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.useCaches = false
            connection.instanceFollowRedirects = true
            connection.setRequestProperty(
                "User-Agent",
                "Mozilla/5.0 (Linux; Android 12) AppleWebKit/537.36 Chrome/119.0.0.0 Mobile Safari/537.36"
            )
            connection.setRequestProperty("Connection", "keep-alive")
            val inputStream = connection.inputStream
            val buffer = ByteArray(65536)
            var totalBytes = 0L
            var bytesRead: Int
            val maxTime = 12000L
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                totalBytes += bytesRead
                if (totalBytes >= 10_000_000) break
                if (System.currentTimeMillis() - startTime > maxTime) break
            }
            inputStream.close()
            connection.disconnect()
            val dur = (System.currentTimeMillis() - startTime) / 1000.0
            if (dur <= 0 || totalBytes < 10000) return 0.0
            String.format("%.2f", (totalBytes * 8.0) / (dur * 1_000_000)).toDouble()
        } catch (e: Exception) {
            0.0
        }
    }

    // ✅ ✅ ✅ آپلود با socket خام
    private fun measureUploadRobust(): Double {
        // روش ۱: socket خام
        val rawSpeed = measureUploadRawSocket()
        if (rawSpeed > 0) return rawSpeed

        // روش ۲: HTTP POST
        val urls = listOf(
            "http://jsonplaceholder.typicode.com/posts",
            "http://httpbin.org/post",
            "http://postman-echo.com/post"
        )
        for (u in urls) {
            val speed = tryUpload(u)
            if (speed > 0) return speed
            Thread.sleep(200)
        }
        return 0.0
    }

    private fun measureUploadRawSocket(): Double {
        val servers = listOf(
            Triple("54.164.193.117", 80, "httpbin"),
            Triple("52.20.40.66", 80, "postman-echo")
        )

        for ((ip, port, _) in servers) {
            try {
                val payloadSize = 200_000
                val payload = ByteArray(payloadSize) { 0x42.toByte() }
                val start = System.currentTimeMillis()
                val socket = Socket()
                socket.connect(InetSocketAddress(ip, port), 5000)
                socket.soTimeout = 10000

                val request = "POST /post HTTP/1.1\r\n" +
                    "Host: $ip\r\n" +
                    "Content-Type: application/octet-stream\r\n" +
                    "Content-Length: $payloadSize\r\n" +
                    "Connection: close\r\n\r\n"

                val os = BufferedOutputStream(socket.getOutputStream())
                os.write(request.toByteArray())
                os.write(payload)
                os.flush()

                // خواندن پاسخ
                val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    if (line!!.isEmpty()) break
                }
                socket.close()

                val dur = (System.currentTimeMillis() - start) / 1000.0
                if (dur > 0) {
                    return String.format("%.2f", (payloadSize * 8.0) / (dur * 1_000_000)).toDouble()
                }
            } catch (e: Exception) {
                continue
            }
        }
        return 0.0
    }

    private fun tryUpload(link: String): Double {
        return try {
            val payloadSize = 200_000
            val payload = ByteArray(payloadSize) { 0x42.toByte() }
            val startTime = System.currentTimeMillis()
            val connection = URL(link).openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.useCaches = false
            connection.setRequestProperty("Content-Type", "application/octet-stream")
            val os: OutputStream = connection.outputStream
            os.write(payload)
            os.flush()
            os.close()
            connection.responseCode
            connection.disconnect()
            val dur = (System.currentTimeMillis() - startTime) / 1000.0
            if (dur <= 0) return 0.0
            String.format("%.2f", (payloadSize * 8.0) / (dur * 1_000_000)).toDouble()
        } catch (e: Exception) {
            0.0
        }
    }

    private fun evaluateQuality(quality: LineQuality, server: TestServer): DiagnosisResult {
        val isHealthy = quality.pingMs <= 200 &&
                quality.packetLossPercent <= 10.0 &&
                quality.downloadSpeedMbps >= 1.0

        val connectionType = networkInfoProvider.getConnectionType()
        val connectionIcon = networkInfoProvider.getConnectionIcon()
        val connectionName = networkInfoProvider.getConnectionTypeName()
        val mobileInfo = networkInfoProvider.getMobileNetworkInfo()

        val summary = buildString {
            append("📊 نتایج تست (${server.displayName}):\n\n")
            append("• نوع اتصال: $connectionIcon $connectionName\n")

            if (mobileInfo != null) {
                append("• اپراتور: ${mobileInfo.operatorName}\n")
                append("• نوع شبکه: ${mobileInfo.networkType}\n")
                if (mobileInfo.isRoaming) {
                    append("• ⚠️ در حالت Roaming هستید\n")
                }
            }

            append("\n")
            append("• پینگ: ${quality.pingMs} ms\n")
            append("• جیتر: ${quality.jitterMs} ms\n")
            append("• سرعت دانلود: ${quality.downloadSpeedMbps} Mbps\n")
            append(if (quality.uploadSpeedMbps > 0) "• سرعت آپلود: ${quality.uploadSpeedMbps} Mbps\n" else "• سرعت آپلود: نامشخص\n")
            append("• افت بسته: ${quality.packetLossPercent}%\n")

            if (connectionType == ConnectionType.WIFI) {
                append("• سیگنال WiFi: ${quality.signalStrengthDbm} dBm\n")
            } else if (connectionType == ConnectionType.MOBILE && mobileInfo != null) {
                if (mobileInfo.signalDbm == -127) {
                    if (!mobileInfo.hasLocationPermission) {
                        append("• سیگنال موبایل: ⚠️ دسترسی Location لازم است\n")
                    } else {
                        append("• سیگنال موبایل: نامشخص\n")
                    }
                } else {
                    append("• سیگنال موبایل: ${mobileInfo.signalDbm} dBm\n")
                }
            } else {
                append("• سیگنال: ${quality.signalStrengthDbm} dBm\n")
            }

            append("\n")
            if (!isHealthy) {
                when {
                    quality.pingMs > 200 -> append("⚠️ پینگ بالا - احتمال VPN یا نویز شبکه\n")
                    quality.packetLossPercent > 10.0 -> append("⚠️ افت بسته - احتمال قطعی یا تداخل\n")
                    quality.downloadSpeedMbps < 1.0 -> append("⚠️ سرعت پایین - نیاز به بهینه‌سازی\n")
                }
            } else {
                append("✅ خط شما در وضعیت مناسبی قرار دارد")
            }
        }

        val suggestedSettings = if (!isHealthy) {
            suggestOptimization(networkInfoProvider.getConnectionType(), quality)
        } else null

        return DiagnosisResult(isHealthy, summary, quality, suggestedSettings)
    }

    private fun suggestOptimization(type: ConnectionType, quality: LineQuality): ModemSettings {
        return if (type == ConnectionType.WIFI && quality.signalStrengthDbm < -70) {
            ModemSettings(6, "20 MHz", "STBC", "802.11n")
        } else {
            ModemSettings(36, "40 MHz", "MIMO 2x2", "802.11ac")
        }
    }
}

data class PingResult(val avgPing: Long, val packetLoss: Double, val jitter: Long)
