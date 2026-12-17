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
                val pingResult = measurePing(server.host, count = 5)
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

    // ✅ روش جدید پینگ: اندازه‌گیری زمان اتصال TCP به پورت 53 (در همه اندرویدها کار می‌کند)
    private fun measurePing(host: String, count: Int): PingResult {
        val times = mutableListOf<Long>()
        repeat(count) {
            try {
                val socket = Socket()
                socket.connect(InetSocketAddress(host, 53), 3000)
                val time = System.currentTimeMillis()
                socket.connect(InetSocketAddress(host, 53), 3000)
                socket.close()
                times.add(System.currentTimeMillis() - time)
            } catch (e: Exception) {
                // اتصال ناموفق = افت بسته
            }
        }

        val successCount = times.size
        val avgPing = if (successCount > 0) times.sum() / successCount else 999L
        val packetLoss = ((count - successCount) * 100.0) / count

        val jitter = if (times.size > 1) {
            val avg = times.average()
            val variance = times.sumOf { (it - avg) * (it - avg) } / times.size
            Math.sqrt(variance).toLong()
        } else 0L

        return PingResult(avgPing, packetLoss, jitter)
    }

    // ✅ سرور دانلود جدید: Cloudflare (پایدار و HTTPS)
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

    // ✅ سرور آپلود جدید: Cloudflare
    private fun measureUploadSpeed(): Double {
        return try {
            val payloadSize = 1_000_000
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

            connection.responseCode
            connection.disconnect()

            val durationSeconds = (System.currentTimeMillis() - startTime) / 1000.0
            if (durationSeconds <= 0) return 0.0
            val speedMbps = (payloadSize * 8.0) / (durationSeconds * 1_000_000)
            String.format("%.2f", speedMbps).toDouble()
        } catch (e: Exception) {
            0.0
        }
    }

    private fun evaluateQuality(quality: LineQuality, server: TestServer): DiagnosisResult {
        val isHealthy = quality.pingMs <= 150 &&
                quality.packetLossPercent <= 5.0 &&
                quality.downloadSpeedMbps >= 1.0 &&
                quality.jitterMs <= 50

        val summary = buildString {
            append("📊 نتایج تست (${server.displayName}):\n\n")
            append("• پینگ: ${quality.pingMs} ms\n")
            append("• جیتر: ${quality.jitterMs} ms\n")
            append("• سرعت دانلود: ${quality.downloadSpeedMbps} Mbps\n")
            append("• سرعت آپلود: ${quality.uploadSpeedMbps} Mbps\n")
            append("• افت بسته: ${quality.packetLossPercent}%\n")
            append("• سیگنال: ${quality.signalStrengthDbm} dBm\n\n")
            if (!isHealthy) {
                when {
                    quality.pingMs > 150 -> append("⚠️ پینگ بالا - احتمال نویز یا مشکل در سیم‌کشی\n")
                    quality.packetLossPercent > 5.0 -> append("⚠️ افت بسته - احتمال قطعی یا تداخل\n")
                    quality.downloadSpeedMbps < 1.0 -> append("⚠️ سرعت پایین - نیاز به بهینه‌سازی\n")
                    quality.jitterMs > 50 -> append("⚠️ جیتر بالا - نوسان شدید در اتصال\n")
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
