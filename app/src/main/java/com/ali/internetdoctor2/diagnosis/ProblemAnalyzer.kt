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

    // ✅ ✅ ✅ پینگ واقعی با ICMP (ping command) - دقیق‌ترین روش
    private fun measurePingRobust(): PingResult {
        val times = mutableListOf<Long>()
        val attempts = 4
        val hosts = listOf("1.1.1.1", "8.8.8.8", "185.228.168.9", "45.156.127.174")

        for (i in 0 until attempts) {
            val host = hosts[i % hosts.size]
            val ping = realIcmpPing(host)
            if (ping > 0) {
                times.add(ping)
            } else {
                // fallback به TCP handshake
                val tcp = tryTcpPing(host, 443, 2000)
                if (tcp > 0) times.add(tcp)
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

    // ✅ ✅ ✅ ICMP ping واقعی با parse خروجی ping command
    private fun realIcmpPing(host: String): Long {
        return try {
            val process = Runtime.getRuntime().exec("ping -c 3 -W 2 $host")
            val output = process.inputStream.bufferedReader().readText()
            process.waitFor()
            process.destroy()
            // خروجی: rtt min/avg/max/mdev = 45.123/50.456/55.789/2.1 ms
            val regex = Regex("=\\s*([\\d.]+)/([\\d.]+)")
            val match = regex.find(output)
            val avg = match?.groupValues?.get(2)?.toDoubleOrNull() ?: -1.0
            if (avg > 0) avg.toLong() else -1
        } catch (e: Exception) {
            -1
        }
    }

    private fun tryTcpPing(host: String, port: Int, timeout: Int): Long {
        return try {
            val start = System.currentTimeMillis()
            val socket = Socket()
            socket.connect(InetSocketAddress(host, port), timeout)
            val dur = System.currentTimeMillis() - start
            socket.close()
            dur
        } catch (e: Exception) {
            -1
        }
    }

    // ✅ ✅ ✅ دانلود با سرورهای مطمئن + چک responseCode + غیرفعال کردن gzip
    private fun measureDownloadRobust(): Double {
        // (url, expectedMinBytes)
        val urls = listOf(
            "https://proof.ovh.net/files/1Mb.dat" to 500_000L,
            "http://speedtest.tele2.net/1MB.zip" to 500_000L,
            "https://www.google.com" to 10_000L,
            "https://www.aparat.com" to 10_000L,
            "https://www.divar.ir" to 10_000L,
            "https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js" to 100_000L,
            "https://unpkg.com/react-dom@18/umd/react-dom.production.min.js" to 100_000L,
            "https://cdnjs.cloudflare.com/ajax/libs/jquery/3.7.0/jquery.min.js" to 50_000L,
            "https://code.jquery.com/jquery-3.7.0.min.js" to 50_000L
        )

        for ((u, minBytes) in urls) {
            val speed = tryDownload(u, minBytes)
            if (speed > 0) return speed
        }
        return 0.0
    }

    private fun tryDownload(link: String, minBytes: Long): Double {
        return try {
            val start = System.currentTimeMillis()
            val conn = URL(link).openConnection() as HttpURLConnection
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            conn.useCaches = false
            conn.instanceFollowRedirects = true
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 12) AppleWebKit/537.36")
            // ✅ ✅ ✅ غیرفعال کردن gzip تا size واقعی بخوانیم
            conn.setRequestProperty("Accept-Encoding", "identity")
            conn.connect()

            // ✅ چک responseCode قبل از خواندن
            val code = conn.responseCode
            if (code !in 200..299) {
                conn.disconnect()
                return 0.0
            }

            val input = conn.inputStream
            val buffer = ByteArray(65536)
            var total = 0L
            var read: Int
            val maxTime = 10000L
            while (input.read(buffer).also { read = it } != -1) {
                total += read
                if (total >= 8_000_000) break
                if (System.currentTimeMillis() - start > maxTime) break
            }
            input.close()
            conn.disconnect()

            val dur = (System.currentTimeMillis() - start) / 1000.0
            // ✅ حداقل bytes لازم برای اطمینان از سرعت واقعی
            if (dur <= 0 || total < minBytes) return 0.0
            String.format("%.2f", (total * 8.0) / (dur * 1_000_000)).toDouble()
        } catch (e: Exception) {
            0.0
        }
    }

    // ✅ ✅ ✅ آپلود با سرورهای مطمئن + چک responseCode
    private fun measureUploadRobust(): Double {
        val urls = listOf(
            "https://httpbin.org/post",
            "https://postman-echo.com/post",
            "https://jsonplaceholder.typicode.com/posts"
        )
        for (u in urls) {
            val speed = tryUpload(u)
            if (speed > 0) return speed
        }
        return 0.0
    }

    private fun tryUpload(link: String): Double {
        return try {
            val size = 300_000
            val payload = ByteArray(size) { 0x42.toByte() }
            val start = System.currentTimeMillis()
            val conn = URL(link).openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            conn.setRequestProperty("Content-Type", "application/octet-stream")
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 12) AppleWebKit/537.36")
            conn.connect()

            val os: OutputStream = conn.outputStream
            os.write(payload)
            os.flush()
            os.close()

            val code = conn.responseCode
            conn.disconnect()

            // ✅ فقط اگر موفق بود سرعت را حساب کن
            if (code !in 200..299) return 0.0

            val dur = (System.currentTimeMillis() - start) / 1000.0
            if (dur <= 0) return 0.0
            String.format("%.2f", (size * 8.0) / (dur * 1_000_000)).toDouble()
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
