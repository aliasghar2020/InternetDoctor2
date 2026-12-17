package com.ali.internetdoctor2.diagnosis

import android.content.Context
import com.ali.internetdoctor2.data.ConnectionType
import com.ali.internetdoctor2.data.DiagnosisResult
import com.ali.internetdoctor2.data.LineQuality
import com.ali.internetdoctor2.data.ModemSettings
import com.ali.internetdoctor2.network.NetworkInfoProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProblemAnalyzer(private val context: Context) {
    private val networkInfoProvider = NetworkInfoProvider(context)

    suspend fun analyzeNetwork(): DiagnosisResult = withContext(Dispatchers.IO) {
        val quality = LineQuality(
            pingMs = 45L,
            downloadSpeedMbps = 8.5,
            packetLossPercent = 0.1,
            signalStrengthDbm = networkInfoProvider.getWifiSignalStrength()
        )

        return@withContext when {
            quality.pingMs > 100 || quality.packetLossPercent > 1.0 -> {
                createResult(
                    isHealthy = false,
                    summary = "کیفیت خط پایین است. احتمال نویز یا مشکل در سیم‌کشی داخلی وجود دارد.",
                    suggestedSettings = suggestOptimization(networkInfoProvider.getConnectionType(), quality)
                )
            }
            else -> {
                createResult(
                    isHealthy = true,
                    summary = "خط شما سالم است و تنظیمات مودم مناسب به نظر می‌رسد.",
                    suggestedSettings = null
                )
            }
        }
    }

    private fun suggestOptimization(type: ConnectionType, quality: LineQuality): ModemSettings {
        return if (type == ConnectionType.WIFI && quality.signalStrengthDbm < -70) {
            ModemSettings(channel = 6, channelWidth = "20 MHz", mimoMode = "STBC", wirelessMode = "802.11n")
        } else {
            ModemSettings(channel = 36, channelWidth = "40 MHz", mimoMode = "MIMO 2x2", wirelessMode = "802.11ac")
        }
    }

    private fun createResult(isHealthy: Boolean, summary: String, suggestedSettings: ModemSettings?): DiagnosisResult {
        return DiagnosisResult(isHealthy, summary, suggestedSettings)
    }
}
