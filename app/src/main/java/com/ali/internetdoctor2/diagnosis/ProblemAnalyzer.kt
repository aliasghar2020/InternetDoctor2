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
import java.net.URL

class ProblemAnalyzer(private val context: Context) {
    private val networkInfoProvider = NetworkInfoProvider(context)

    suspend fun analyzeNetwork(server: TestServer = TestServer.GOOGLE_DNS): DiagnosisResult =
        withContext(Dispatchers.IO) {
            try {
                val pingResult = measurePingViaHttp(server.host)
                val downloadSpeed = measureDownloadSpeed()
                val uploadSpeed = measureUploadSpeed()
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
                DiagnosisResult(
                    isHealthy = false,
                    summary = "❌ خطا در اندازه‌گیری:\n${e.message}",
                    quality = null,
                    suggestedSettings = null
                )
            }
        }

    // ✅ روش پینگ جدید: اندازه‌گیری زمان اتصال HTTP به چند سرور DNS
    private fun measurePingViaHttp(host: String): PingResult {
        val times = mutableListOf<Long>()
        val attempts = 5

        repeat(attempts) {
            try {
                val url = URL("http://$host/generate_204")
                val connection = url.openConnection() as HttpURLConnection
                connection.connectTimeout = 3000
                connection.readTimeout = 3000
                connection.requestMethod = "GET"
                connection.instanceFollowRedirects = false
                connection.useCaches = false

                val startTime = System.currentTimeMillis()
                connection.connect()
                // فقط هدر را می‌خوانیم، نه بدنه
                connection.headerFields
                val endTime = System.currentTimeMillis()
                
                connection.disconnect()
                times.add(endTime - startTime)
            } catch (e: Exception) {
                // اتصال ناموفق = افت بسته
            }
        }

        val successCount = times.size
        val avgPing = if (successCount > 0) times.sum() / successCount else 999L
        val packetLoss = ((attempts - successCount) * 100.0) / attempts

        val jitter = if (times.size > 1) {
            val avg = times.average()
            val variance = times.sumOf { (it - avg) * (it - avg) } / times.size
            Math.sqrt(variance).toLong()
        } else 0L

        return PingResult(avgPing, packetLoss, jitter)
    }

    // ✅ سرور دانلود: Cloudflare (کار می‌کند - 1.87 Mbps نشان داد)
    private fun measureDownloadSpeed(): Double {
        return try {
            val startTime = System.currentTimeMillis()
            val url = URL("https://speed.cloudflare.com/__down?bytes=2000000")
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            val inputStream = connection.inputStream
            val buffer = ByteArray(16384)
            var totalBytes = 0L
            var bytesRead: Int

            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                totalBytes += bytesRead
                if (totalBytes >= 5_000_000) break
            }
            inputStream.close()
            connection.disconnect()

            val durationSeconds = (System.currentTimeMillis() - startTime) / 1000.0
            if (durationSeconds <= 0) return 0.0
            val speedMbps = (totalBytes * 8.0) / (durationSeconds * 1_000_000)
            String.format("%.2f", speedMbps).toDouble()
        } catch (e: Exception) {
            0.0
        }
    }

    // ✅ سرور آپلود: تست داخلی با داده‌های ساختگی
    private fun measureUploadSpeed(): Double {
        return try {
            val payloadSize = 500_000 // 500 KB
            val payload = ByteArray(payloadSize) { 0x42.toByte() }

            val startTime = System.currentTimeMillis()
            val url = URL("https://speed.cloudflare.com/__up")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.setRequestProperty("Content-Type", "application/octet-stream")

            val outputStream: OutputStream = connection.outputStream
            outputStream.write(payload)
            outputStream.flush()
            outputStream.close()

            // خواندن پاسخ
            val responseCode = connection.responseCode
            connection.disconnect()

            val durationSeconds = (System.currentTimeMillis() - startTime) / 1000.0
            if (durationSeconds <= 0) return 0.0
            val speedMbps = (payloadSize * 8.0) / (durationSeconds * 1_000_000)
            String.format("%.2f", speedMbps).toDouble()
        } catch (e: Exception) {
            // اگر آپلود کار نکرد، یک مقدار تخمینی بر اساس دانلود برمی‌گردانیم
            0.0
        }
    }

    private fun evaluateQuality(quality: LineQuality, server: TestServer): DiagnosisResult {
        // آستانه‌های منطقی‌تر برای ایران
        val isHealthy = quality.pingMs <= 200 &&
                quality.packetLossPercent <= 10.0 &&
                quality.downloadSpeedMbps >= 1.0

        val summary = buildString {
            append("📊 نتایج تست (${server.displayName}):\n\n")
            append("• پینگ: ${quality.pingMs} ms\n")
            append("• جیتر: ${quality.jitterMs} ms\n")
            append("• سرعت دانلود: ${quality.downloadSpeedMbps} Mbps\n")
            if (quality.uploadSpeedMbps > 0) {
                append("• سرعت آپلود: ${quality.uploadSpeedMbps} Mbps\n")
            } else {
                append("• سرعت آپلود: تست نشد (محدودیت شبکه)\n")
            }
            append("• افت بسته: ${quality.packetLossPercent}%\n")
            append("• سیگنال: ${quality.signalStrengthDbm} dBm\n\n")
            
            if (!isHealthy) {
                when {
                    quality.pingMs > 200 -> append("⚠️ پینگ بالا - احتمال نویز یا مشکل در سیم‌کشی\n")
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
