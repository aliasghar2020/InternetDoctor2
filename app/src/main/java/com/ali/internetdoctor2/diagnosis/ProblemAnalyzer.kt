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
        val tcpHosts = listOf("1.1.1.1", "8.8.8.8", "208.67.222.222")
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
                } catch (e2: Exception) {
                    try {
                        val start = System.currentTimeMillis()
                        val conn = URL("https://cdn.jsdelivr.net").openConnection() as HttpURLConnection
                        conn.connectTimeout = 3000
                        conn.readTimeout = 3000
                        conn.requestMethod = "HEAD"
                        conn.connect()
                        conn.responseCode
                        times.add(System.currentTimeMillis() - start)
                        conn.disconnect()
                    } catch (e3: Exception) { }
                }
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

    // ✅ سرورهای دانلود با fallback ایرانی + جهانی (jsdelivr در ایران باز است)
    private fun measureDownloadRobust(): Double {
        val urls = listOf(
            // سرورهای باز در ایران
            "https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js",
            "https://cdn.jsdelivr.net/npm/jquery@3.7.0/dist/jquery.min.js",
            "https://unpkg.com/react@18/umd/react.production.min.js",
            "https://cdnjs.cloudflare.com/ajax/libs/jquery/3.7.0/jquery.min.js",
            // سرورهای جهانی
            "https://dl.google.com/android/repository/repository2-1.xml",
            "https://raw.githubusercontent.com/torvalds/linux/master/MAINTAINERS",
            "https://speed.cloudflare.com/__down?bytes=2000000"
        )
        for (u in urls) {
            val speed = tryDownload(u)
            if (speed > 0) return speed
        }
        return 0.0
    }

    private fun tryDownload(link: String): Double {
        return try {
            val startTime = System.currentTimeMillis()
            val connection = URL(link).openConnection() as HttpURLConnection
            connection.connectTimeout = 8000
            connection.readTimeout = 8000
            connection.instanceFollowRedirects = true
            val inputStream = connection.inputStream
            val buffer = ByteArray(16384)
            var totalBytes = 0L
            var bytesRead: Int
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                totalBytes += bytesRead
                if (totalBytes >= 3_000_000) break
            }
            inputStream.close()
            connection.disconnect()
            val dur = (System.currentTimeMillis() - startTime) / 1000.0
            if (dur <= 0 || totalBytes < 1000) return 0.0
            String.format("%.2f", (totalBytes * 8.0) / (dur * 1_000_000)).toDouble()
        } catch (e: Exception) {
            0.0
        }
    }

    // ✅ سرورهای آپلود با fallback (jsonplaceholder سبک و باز است)
    private fun measureUploadRobust(): Double {
        val urls = listOf(
            "https://jsonplaceholder.typicode.com/posts",
            "https://httpbin.org/post",
            "https://postman-echo.com/post",
            "https://speed.cloudflare.com/__up"
        )
        for (u in urls) {
            val speed = tryUpload(u)
            if (speed > 0) return speed
        }
        return 0.0
    }

    private fun tryUpload(link: String): Double {
        return try {
            val payloadSize = 300_000
            val payload = ByteArray(payloadSize) { 0x42.toByte() }
            val startTime = System.currentTimeMillis()
            val connection = URL(link).openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.connectTimeout = 8000
            connection.readTimeout = 8000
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

    // ✅ اصلاح‌شده: پشتیبانی کامل از موبایل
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
            append(if (quality.uploadSpeedMbps > 0) "• سرعت آپلود: ${quality.uploadSpeedMbps} Mbps\n" else "• سرعت آپلود: تست نشد (محدودیت شبکه)\n")
            append("• افت بسته: ${quality.packetLossPercent}%\n")

            if (connectionType == ConnectionType.WIFI) {
                append("• سیگنال WiFi: ${quality.signalStrengthDbm} dBm\n")
            } else if (connectionType == ConnectionType.MOBILE && mobileInfo != null) {
                val signalText = if (mobileInfo.signalDbm == -127) "نامشخص" else "${mobileInfo.signalDbm}"
                append("• سیگنال موبایل: $signalText dBm\n")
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
