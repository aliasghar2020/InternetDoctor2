package com.ali.internetdoctor2.diagnosis

import android.content.Context
import android.location.LocationManager
import com.ali.internetdoctor2.data.ConnectionType
import com.ali.internetdoctor2.data.DiagnosisResult
import com.ali.internetdoctor2.data.LineQuality
import com.ali.internetdoctor2.data.LocationTestRepository
import com.ali.internetdoctor2.data.LocationTestResult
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
                val result = evaluateQuality(quality, server)
                saveLocationTest(result)
                result
            } catch (e: Exception) {
                DiagnosisResult(false, "❌ خطا در اندازه‌گیری:\n${e.message}", null, null)
            }
        }

    private fun saveLocationTest(result: DiagnosisResult) {
        try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val location = try { lm.getLastKnownLocation(LocationManager.GPS_PROVIDER) } catch (e: Exception) { null }
                ?: try { lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) } catch (e: Exception) { null }
                ?: try { lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER) } catch (e: Exception) { null }

            if (result.quality != null) {
                val q = result.quality!!
                val repo = LocationTestRepository(context)
                kotlinx.coroutines.runBlocking {
                    repo.addTest(
                        LocationTestResult(
                            id = System.currentTimeMillis(),
                            latitude = location?.latitude ?: 0.0,
                            longitude = location?.longitude ?: 0.0,
                            pingMs = q.pingMs,
                            downloadSpeed = q.downloadSpeedMbps,
                            uploadSpeed = q.uploadSpeedMbps,
                            signalDbm = q.signalStrengthDbm,
                            isHealthy = result.isHealthy,
                            timestamp = result.timestamp,
                            locationName = if (location != null) "📍 موقعیت GPS" else "📍 بدون موقعیت"
                        )
                    )
                }
            }
        } catch (e: Exception) { }
    }

    // ✅ ✅ ✅ پینگ با IP های مستقیم ایرانی (بدون DNS)
    private fun measurePingRobust(): PingResult {
        val times = mutableListOf<Long>()
        val attempts = 6
        val tcpHosts = listOf(
            "185.228.168.9",   // شکن
            "45.156.127.174",  // رادار گیم
            "1.1.1.1",         // Cloudflare
            "8.8.8.8",         // Google
            "178.216.249.133", // دیجی‌کالا
            "185.143.33.33"    // آپارات
        )

        repeat(attempts) { i ->
            val host = tcpHosts[i % tcpHosts.size]
            if (tryTcpPing(host, 443, 1500, times)) return@repeat
            if (tryTcpPing(host, 80, 1500, times)) return@repeat
            tryHttpPing(times)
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

    private fun tryTcpPing(host: String, port: Int, timeout: Int, times: MutableList<Long>): Boolean {
        return try {
            val start = System.currentTimeMillis()
            val socket = Socket()
            socket.connect(InetSocketAddress(host, port), timeout)
            times.add(System.currentTimeMillis() - start)
            socket.close()
            true
        } catch (e: Exception) { false }
    }

    private fun tryHttpPing(times: MutableList<Long>) {
        try {
            val start = System.currentTimeMillis()
            val conn = URL("https://www.google.com").openConnection() as HttpURLConnection
            conn.connectTimeout = 2000
            conn.readTimeout = 2000
            conn.requestMethod = "HEAD"
            conn.connect()
            conn.responseCode
            times.add(System.currentTimeMillis() - start)
            conn.disconnect()
        } catch (e: Exception) { }
    }

    // ✅ ✅ ✅ دانلود: socket خام + HTTP (روش دوگانه)
    private fun measureDownloadRobust(): Double {
        // روش ۱: socket خام با IP های مستقیم (سریع‌ترین)
        val rawSpeed = measureDownloadRawSocket()
        if (rawSpeed > 0) return rawSpeed

        // روش ۲: HTTP با سرورهای ایرانی
        val urls = listOf(
            "https://www.aparat.com/",
            "https://www.divar.ir/",
            "https://www.snapp.ir/",
            "https://www.google.com/",
            "https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js",
            "https://unpkg.com/react-dom@18/umd/react-dom.production.min.js",
            "https://cdnjs.cloudflare.com/ajax/libs/jquery/3.7.0/jquery.min.js",
            "https://code.jquery.com/jquery-3.7.0.min.js"
        )
        for (u in urls) {
            val speed = tryDownload(u)
            if (speed > 0) return speed
        }
        return 0.0
    }

    // ✅ ✅ ✅ socket خام - بدون DNS، بدون HTTPS
    private fun measureDownloadRawSocket(): Double {
        val servers = listOf(
            Triple("178.216.249.133", 80, "digikala"),
            Triple("185.143.33.33", 80, "aparat"),
            Triple("185.166.105.105", 80, "snapp"),
            Triple("142.250.185.196", 80, "google")
        )
        for ((ip, port, _) in servers) {
            try {
                val start = System.currentTimeMillis()
                val socket = Socket()
                socket.connect(InetSocketAddress(ip, port), 4000)
                socket.soTimeout = 8000
                val request = "GET / HTTP/1.1\r\nHost: $ip\r\nConnection: close\r\n\r\n"
                socket.getOutputStream().write(request.toByteArray())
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
            } catch (e: Exception) { continue }
        }
        return 0.0
    }

    private fun tryDownload(link: String): Double {
        return try {
            val start = System.currentTimeMillis()
            val conn = URL(link).openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.useCaches = false
            conn.instanceFollowRedirects = true
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 12) AppleWebKit/537.36")
            val input = conn.inputStream
            val buffer = ByteArray(32768)
            var total = 0L
            var read: Int
            while (input.read(buffer).also { read = it } != -1) {
                total += read
                if (total >= 4_000_000) break
                if (System.currentTimeMillis() - start > 8000) break
            }
            input.close()
            conn.disconnect()
            val dur = (System.currentTimeMillis() - start) / 1000.0
            if (dur <= 0 || total < 5000) return 0.0
            String.format("%.2f", (total * 8.0) / (dur * 1_000_000)).toDouble()
        } catch (e: Exception) { 0.0 }
    }

    private fun measureUploadRobust(): Double {
        val urls = listOf(
            "https://jsonplaceholder.typicode.com/posts",
            "https://httpbin.org/post",
            "https://postman-echo.com/post"
        )
        for (u in urls) {
            val speed = tryUpload(u)
            if (speed > 0) return speed
        }
        return 0.0
    }

    private fun tryUpload(link: String): Double {
        return try {
            val size = 200_000
            val payload = ByteArray(size) { 0x42.toByte() }
            val start = System.currentTimeMillis()
            val conn = URL(link).openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.setRequestProperty("Content-Type", "application/octet-stream")
            val os: OutputStream = conn.outputStream
            os.write(payload)
            os.flush()
            os.close()
            conn.responseCode
            conn.disconnect()
            val dur = (System.currentTimeMillis() - start) / 1000.0
            if (dur <= 0) return 0.0
            String.format("%.2f", (size * 8.0) / (dur * 1_000_000)).toDouble()
        } catch (e: Exception) { 0.0 }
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
                if (mobileInfo.isRoaming) append("• ⚠️ Roaming فعال است\n")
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
                append("• سیگنال موبایل: ${if (mobileInfo.signalDbm == -127) "نامشخص" else mobileInfo.signalDbm} dBm\n")
            }
            append("\n")
            if (!isHealthy) {
                when {
                    quality.pingMs > 200 -> append("⚠️ پینگ بالا - احتمال VPN یا نویز شبکه")
                    quality.packetLossPercent > 10.0 -> append("⚠️ افت بسته - احتمال قطعی یا تداخل")
                    quality.downloadSpeedMbps < 1.0 -> append("⚠️ سرعت پایین - نیاز به بهینه‌سازی")
                }
            } else {
                append("✅ خط شما در وضعیت مناسبی قرار دارد")
            }
        }

        val suggestedSettings = if (!isHealthy) {
            suggestOptimization(connectionType, quality)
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
