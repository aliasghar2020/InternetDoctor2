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
                val pingResult = measurePingViaTcp(server.host)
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
                DiagnosisResult(false, "❌ خطا در اندازه‌گیری:\n${e.message}", null, null)
            }
        }

    // ✅ اصلاح‌شده: TCP connect به پورت 443 (به جای generate_204 نامعتبر)
    private fun measurePingViaTcp(host: String): PingResult {
        val times = mutableListOf<Long>()
        val attempts = 5
        repeat(attempts) {
            try {
                val start = System.currentTimeMillis()
                val socket = Socket()
                socket.connect(InetSocketAddress(host, 443), 3000)
                times.add(System.currentTimeMillis() - start)
                socket.close()
            } catch (e: Exception) { }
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

    private fun measureDownloadSpeed(): Double {
        return try {
            val startTime = System.currentTimeMillis()
            val connection = URL("https://speed.cloudflare.com/__down?bytes=2000000").openConnection() as HttpURLConnection
            connection.connectTimeout = 15000; connection.readTimeout = 15000
            val inputStream = connection.inputStream
            val buffer = ByteArray(16384); var totalBytes = 0L; var bytesRead: Int
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                totalBytes += bytesRead; if (totalBytes >= 5_000_000) break
            }
            inputStream.close(); connection.disconnect()
            val dur = (System.currentTimeMillis() - startTime) / 1000.0
            if (dur <= 0) return 0.0
            String.format("%.2f", (totalBytes * 8.0) / (dur * 1_000_000)).toDouble()
        } catch (e: Exception) { 0.0 }
    }

    private fun measureUploadSpeed(): Double {
        return try {
            val payloadSize = 1_000_000
            val payload = ByteArray(payloadSize) { 0x42.toByte() }
            val startTime = System.currentTimeMillis()
            val connection = URL("https://speed.cloudflare.com/__up").openConnection() as HttpURLConnection
            connection.requestMethod = "POST"; connection.doOutput = true
            connection.connectTimeout = 15000; connection.readTimeout = 15000
            connection.setRequestProperty("Content-Type", "application/octet-stream")
            val os: OutputStream = connection.outputStream
            os.write(payload); os.flush(); os.close()
            connection.responseCode; connection.disconnect()
            val dur = (System.currentTimeMillis() - startTime) / 1000.0
            if (dur <= 0) return 0.0
            String.format("%.2f", (payloadSize * 8.0) / (dur * 1_000_000)).toDouble()
        } catch (e: Exception) { 0.0 }
    }

    private fun evaluateQuality(quality: LineQuality, server: TestServer): DiagnosisResult {
        val isHealthy = quality.pingMs <= 200 && quality.packetLossPercent <= 10.0 && quality.downloadSpeedMbps >= 1.0
        val summary = buildString {
            append("📊 نتایج تست (${server.displayName}):\n\n")
            append("• پینگ: ${quality.pingMs} ms\n")
            append("• جیتر: ${quality.jitterMs} ms\n")
            append("• سرعت دانلود: ${quality.downloadSpeedMbps} Mbps\n")
            append(if (quality.uploadSpeedMbps > 0) "• سرعت آپلود: ${quality.uploadSpeedMbps} Mbps\n" else "• سرعت آپلود: تست نشد (محدودیت شبکه)\n")
            append("• افت بسته: ${quality.packetLossPercent}%\n")
            append("• سیگنال: ${if (quality.signalStrengthDbm <= -120) "غیرفعال (داده موبایل)" else "${quality.signalStrengthDbm} dBm"}\n\n")
            if (!isHealthy) {
                when {
                    quality.pingMs > 200 -> append("⚠️ پینگ بالا - احتمال نویز یا مشکل در سیم‌کشی\n")
                    quality.packetLossPercent > 10.0 -> append("⚠️ افت بسته - احتمال قطعی یا تداخل\n")
                    quality.downloadSpeedMbps < 1.0 -> append("⚠️ سرعت پایین - نیاز به بهینه‌سازی\n")
                }
            } else append("✅ خط شما در وضعیت مناسبی قرار دارد")
        }
        val suggestedSettings = if (!isHealthy) suggestOptimization(networkInfoProvider.getConnectionType(), quality) else null
        return DiagnosisResult(isHealthy, summary, quality, suggestedSettings)
    }

    private fun suggestOptimization(type: ConnectionType, quality: LineQuality): ModemSettings {
        return if (type == ConnectionType.WIFI && quality.signalStrengthDbm < -70)
            ModemSettings(6, "20 MHz", "STBC", "802.11n")
        else ModemSettings(36, "40 MHz", "MIMO 2x2", "802.11ac")
    }
}

data class PingResult(val avgPing: Long, val packetLoss: Double, val jitter: Long)
