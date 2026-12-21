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
                // ✅ پیش‌تست: بررسی اتصال به اینترنت
                val connectivity = checkConnectivity()
                if (!connectivity.isConnected) {
                    return@withContext DiagnosisResult(
                        false,
                        "❌ اتصال اینترنت قطع است!\n\n" +
                        connectivity.message + "\n\n" +
                        "💡 راه‌حل‌ها:\n" +
                        "• WiFi یا داده موبایل را روشن کنید\n" +
                        "• VPN را خاموش کنید\n" +
                        "• حالت هواپیما را بررسی کنید",
                        null, null
                    )
                }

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
                val result = evaluateQuality(quality, server, connectivity)
                saveLocationTest(result)
                result
            } catch (e: Exception) {
                DiagnosisResult(false, "❌ خطا در اندازه‌گیری:\n${e.message}", null, null)
            }
        }

    private data class ConnectivityCheck(
        val isConnected: Boolean,
        val isVpnActive: Boolean,
        val connectionType: String,
        val message: String
    )

    private fun checkConnectivity(): ConnectivityCheck {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
            val network = cm.activeNetwork
            val caps = network?.let { cm.getNetworkCapabilities(it) }

            if (caps == null) {
                return ConnectivityCheck(false, false, "نامشخص", "هیچ اتصال فعالی وجود ندارد")
            }

            val isInternet = caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
            val isVpn = caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_VPN)
            val isWifi = caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI)
            val isCellular = caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR)

            val type = when {
                isVpn -> "VPN"
                isWifi -> "WiFi"
                isCellular -> "داده موبایل"
                else -> "نامشخص"
            }

            if (!isInternet) {
                return ConnectivityCheck(false, isVpn, type, "اتصال وجود دارد ولی اینترنت قطع است")
            }

            val message = when {
                isVpn -> "⚠️ VPN روشن است - ممکن است نتایج را خراب کند"
                isCellular -> "📱 اتصال از طریق داده موبایل"
                else -> "✅ اتصال برقرار است"
            }

            ConnectivityCheck(true, isVpn, type, message)
        } catch (e: Exception) {
            ConnectivityCheck(true, false, "نامشخص", "خطا در بررسی اتصال")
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

    private fun realIcmpPing(host: String): Long {
        return try {
            val process = Runtime.getRuntime().exec("ping -c 3 -W 2 $host")
            val output = process.inputStream.bufferedReader().readText()
            process.waitFor()
            process.destroy()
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

    private fun measureDownloadRobust(): Double {
        val rawSpeed = measureDownloadRawSocket()
        if (rawSpeed > 0) return rawSpeed

        val iranUrls = listOf(
            "https://www.aparat.com" to 10_000L,
            "https://www.divar.ir" to 10_000L,
            "https://www.snapp.ir" to 10_000L,
            "https://www.digikala.com" to 10_000L,
            "https://www.google.com" to 10_000L
        )
        for ((u, minBytes) in iranUrls) {
            val speed = tryDownload(u, minBytes)
            if (speed > 0) return speed
        }

        val globalUrls = listOf(
            "https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js" to 100_000L,
            "https://unpkg.com/react-dom@18/umd/react-dom.production.min.js" to 100_000L,
            "https://cdnjs.cloudflare.com/ajax/libs/jquery/3.7.0/jquery.min.js" to 50_000L,
            "https://code.jquery.com/jquery-3.7.0.min.js" to 50_000L,
            "https://dl.google.com/android/repository/repository2-1.xml" to 100_000L
        )
        for ((u, minBytes) in globalUrls) {
            val speed = tryDownload(u, minBytes)
            if (speed > 0) return speed
        }

        return 0.0
    }

    private fun measureDownloadRawSocket(): Double {
        val servers = listOf(
            Triple("178.216.249.133", 80, "digikala"),
            Triple("185.143.33.33", 80, "aparat"),
            Triple("142.250.185.196", 80, "google"),
            Triple("104.16.0.0", 80, "cloudflare")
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

    private fun tryDownload(link: String, minBytes: Long): Double {
        return try {
            val start = System.currentTimeMillis()
            val conn = URL(link).openConnection() as HttpURLConnection
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            conn.useCaches = false
            conn.instanceFollowRedirects = true
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 12) AppleWebKit/537.36")
            conn.setRequestProperty("Accept-Encoding", "identity")
            conn.connect()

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
            if (dur <= 0 || total < minBytes) return 0.0
            String.format("%.2f", (total * 8.0) / (dur * 1_000_000)).toDouble()
        } catch (e: Exception) {
            0.0
        }
    }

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

            if (code !in 200..299) return 0.0

            val dur = (System.currentTimeMillis() - start) / 1000.0
            if (dur <= 0) return 0.0
            String.format("%.2f", (size * 8.0) / (dur * 1_000_000)).toDouble()
        } catch (e: Exception) {
            0.0
        }
    }

    // ✅ ✅ ✅ تابع evaluateQuality اصلاح شده - امتیازدهی منطقی‌تر
    private fun evaluateQuality(
        quality: LineQuality,
        server: TestServer,
        connectivity: ConnectivityCheck
    ): DiagnosisResult {
        // ✅ ✅ ✅ شرط isHealthy اصلاح شد - packetLoss تا 25% قابل قبول
        val isHealthy = quality.pingMs <= 200 &&
                quality.packetLossPercent <= 25.0 &&
                quality.downloadSpeedMbps >= 1.0

        // ✅ ✅ ✅ تشخیص اینکه اصلاً اینترنت وصل است یا نه
        val hasInternet = quality.downloadSpeedMbps > 0 || quality.pingMs < 999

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
            if (connectivity.isVpnActive) {
                append("\n⚠️ **VPN روشن است** - نتایج ممکن است دقیق نباشند\n")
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
                    !hasInternet ->
                        append("❌ اتصال اینترنت قطع است")
                    quality.downloadSpeedMbps < 1.0 && connectivity.isVpnActive ->
                        append("❌ سرعت صفر + VPN روشن → VPN را خاموش کنید و دوباره تست کنید")
                    quality.downloadSpeedMbps < 1.0 ->
                        append("⚠️ سرعت پایین - نیاز به بهینه‌سازی")
                    quality.pingMs > 200 ->
                        append("⚠️ پینگ بالا - احتمال VPN یا نویز شبکه")
                    quality.packetLossPercent > 25.0 ->
                        append("⚠️ افت بسته زیاد - احتمال قطعی یا تداخل")
                    else ->
                        append("⚠️ نیاز به بررسی")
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
