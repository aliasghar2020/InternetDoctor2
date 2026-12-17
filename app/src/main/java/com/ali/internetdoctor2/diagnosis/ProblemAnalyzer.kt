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
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL

class ProblemAnalyzer(private val context: Context) {
    private val networkInfoProvider = NetworkInfoProvider(context)

    suspend fun analyzeNetwork(server: TestServer = TestServer.GOOGLE_DNS): DiagnosisResult = 
        withContext(Dispatchers.IO) {
            try {
                val pingResult = performPing(server.host, count = 10)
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

    private fun performPing(host: String, count: Int): PingResult {
        return try {
            val process = Runtime.getRuntime().exec(
                arrayOf("/system/bin/ping", "-c", count.toString(), "-W", "2", host)
            )
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val output = reader.readText()
            process.waitFor()

            val avgPing = Regex("avg[^=]*=\\s*[\\d.]+/([\\d.]+)")
                .find(output)?.groupValues?.get(1)?.toDoubleOrNull()?.toLong() ?: 999L

            val packetLoss = Regex("([\\d.]+)% packet loss")
                .find(output)?.groupValues?.get(1)?.toDoubleOrNull() ?: 100.0

            val jitter = Regex("mdev[^=]*=\\s*[\\d.]+/([\\d.]+)")
                .find(output)?.groupValues?.get(1)?.toDoubleOrNull()?.toLong() ?: 0L

            PingResult(avgPing, packetLoss, jitter)
        } catch (e: Exception) {
            PingResult(999L, 100.0, 0L)
        }
    }

    private fun measureDownloadSpeed(): Double {
        return try {
            val startTime = System.currentTimeMillis()
            val url = URL("http://speedtest.tele2.net/1MB.zip")
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val inputStream = connection.inputStream
            val buffer = ByteArray(8192)
            var totalBytes = 0L
            var bytesRead: Int

            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                totalBytes += bytesRead
                if (totalBytes >= 2_000_000) break
            }
            inputStream.close()
            connection.disconnect()

            val durationSeconds = (System.currentTimeMillis() - startTime) / 1000.0
            val speedMbps = (totalBytes * 8.0) / (durationSeconds * 1_000_000)
            String.format("%.2f", speedMbps).toDouble()
        } catch (e: Exception) {
            0.0
        }
    }

    private fun measureUploadSpeed(): Double {
        return try {
            val payloadSize = 1_000_000 // 1 MB
            val payload = ByteArray(payloadSize) { 0x42.toByte() } // داده‌های ساختگی
            
            val startTime = System.currentTimeMillis()
            val url = URL("https://httpbin.org/post")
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

            // خواندن پاسخ برای اطمینان از تکمیل آپلود
            val responseCode = connection.responseCode
            connection.disconnect()

            val durationSeconds = (System.currentTimeMillis() - startTime) / 1000.0
            val speedMbps = (payloadSize * 8.0) / (durationSeconds * 1_000_000)
            String.format("%.2f", speedMbps).toDouble()
        } catch (e: Exception) {
            0.0
        }
    }

    private fun evaluateQuality(quality: LineQuality, server: TestServer): DiagnosisResult {
        val isHealthy = quality.pingMs <= 100 && 
                quality.packetLossPercent <= 1.0 && 
                quality.downloadSpeedMbps >= 2.0 &&
                quality.jitterMs <= 30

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
                    quality.pingMs > 100 -> append("⚠️ پینگ بالا - احتمال نویز یا مشکل در سیم‌کشی\n")
                    quality.packetLossPercent > 1.0 -> append("⚠️ افت بسته - احتمال قطعی یا تداخل\n")
                    quality.downloadSpeedMbps < 2.0 -> append("⚠️ سرعت پایین - نیاز به بهینه‌سازی\n")
                    quality.jitterMs > 30 -> append("⚠️ جیتر بالا - نوسان شدید در اتصال\n")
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
