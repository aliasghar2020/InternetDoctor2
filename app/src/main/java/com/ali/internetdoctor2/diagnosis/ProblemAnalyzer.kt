package com.ali.internetdoctor2.diagnosis

import android.content.Context
import com.ali.internetdoctor2.data.ConnectionType
import com.ali.internetdoctor2.data.DiagnosisResult
import com.ali.internetdoctor2.data.LineQuality
import com.ali.internetdoctor2.data.ModemSettings
import com.ali.internetdoctor2.network.NetworkInfoProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

class ProblemAnalyzer(private val context: Context) {
    private val networkInfoProvider = NetworkInfoProvider(context)
    
    suspend fun analyzeNetwork(): DiagnosisResult = withContext(Dispatchers.IO) {
        try {
            val pingResult = performPing("8.8.8.8", count = 4)
            val signalStrength = networkInfoProvider.getWifiSignalStrength()
            
            val quality = LineQuality(
                pingMs = pingResult.avgPing,
                downloadSpeedMbps = 5.0,
                packetLossPercent = pingResult.packetLoss,
                signalStrengthDbm = signalStrength
            )
            
            evaluateQuality(quality)
        } catch (e: Exception) {
            DiagnosisResult(
                isHealthy = false,
                summary = "خطا در اندازه‌گیری: ${e.message}",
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
    
    private fun evaluateQuality(quality: LineQuality): DiagnosisResult {
        val isHealthy = quality.pingMs <= 100 && quality.packetLossPercent <= 1.0
        
        val summary = buildString {
            append("📊 نتایج اندازه‌گیری:\n")
            append("• پینگ: ${quality.pingMs} میلی‌ثانیه\n")
            append("• افت بسته: ${quality.packetLossPercent}٪\n")
            append("• قدرت سیگنال: ${quality.signalStrengthDbm} dBm\n\n")
            if (!isHealthy) append("⚠️ کیفیت خط پایین است.")
            else append("✅ خط شما سالم است.")
        }
        
        val suggestedSettings = if (!isHealthy) {
            suggestOptimization(networkInfoProvider.getConnectionType(), quality)
        } else null
        
        return DiagnosisResult(isHealthy, summary, suggestedSettings)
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
