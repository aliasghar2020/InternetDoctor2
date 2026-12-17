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

class ProblemAnalyzer(private val context: Context) {
    private val networkInfoProvider = NetworkInfoProvider(context)

    suspend fun analyzeNetwork(server: TestServer = TestServer.GOOGLE_DNS): DiagnosisResult = 
        withContext(Dispatchers.IO) {
            try {
                val pingResult = performPing(server.host, count = 4)
                val signalStrength = networkInfoProvider.getWifiSignalStrength()

                val quality = LineQuality(
                    pingMs = pingResult.avgPing,
                    downloadSpeedMbps = 0.0,
                    packetLossPercent = pingResult.packetLoss,
                    signalStrengthDbm = signalStrength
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

            PingResult(avgPing, packetLoss)
        } catch (e: Exception) {
            PingResult(999L, 100.0)
        }
    }

    private fun evaluateQuality(quality: LineQuality, server: TestServer): DiagnosisResult {
        val isHealthy = quality.pingMs <= 100 && quality.packetLossPercent <= 1.0

        val summary = buildString {
            append("📊 نتایج تست (${server.displayName}):\n\n")
            append("• پینگ: ${quality.pingMs} ms\n")
            append("• افت بسته: ${quality.packetLossPercent}%\n")
            append("• سیگنال: ${quality.signalStrengthDbm} dBm\n\n")
            if (!isHealthy) {
                when {
                    quality.pingMs > 100 -> append("⚠️ پینگ بالا - احتمال نویز یا مشکل در سیم‌کشی")
                    quality.packetLossPercent > 1.0 -> append("⚠️ افت بسته - احتمال قطعی یا تداخل")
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

data class PingResult(val avgPing: Long, val packetLoss: Double)
