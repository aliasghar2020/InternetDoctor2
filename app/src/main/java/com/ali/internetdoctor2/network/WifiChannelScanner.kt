package com.ali.internetdoctor2.network

import android.content.Context
import android.net.wifi.WifiManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class WifiChannelInfo(
    val channel: Int,
    val ssid: String,
    val signalLevel: Int,
    val frequency: Int
)

data class ChannelAnalysis(
    val bestChannel: Int,
    val currentChannel: Int,
    val crowdedChannels: List<Int>,
    val freeChannels: List<Int>,
    val recommendation: String
)

object WifiChannelScanner {

    // کانال‌های 2.4 GHz (فقط 1, 6, 11 غیر تداخلی)
    private val channels24 = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13)
    
    // کانال‌های 5 GHz (غیر تداخلی)
    private val channels5 = listOf(36, 40, 44, 48, 149, 153, 157, 161, 165)

    /**
     * ✅ اسکن شبکه‌های WiFi اطراف
     */
    suspend fun scanWifiChannels(context: Context): List<WifiChannelInfo> = withContext(Dispatchers.IO) {
        try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            if (!wifiManager.isWifiEnabled) {
                return@withContext emptyList()
            }

            // شروع اسکن
            wifiManager.startScan()
            kotlinx.coroutines.delay(2000) // صبر برای نتیجه

            val scanResults = wifiManager.scanResults ?: emptyList()
            scanResults.map { result ->
                val channel = frequencyToChannel(result.frequency)
                WifiChannelInfo(
                    channel = channel,
                    ssid = result.SSID.ifEmpty { "مخفی" },
                    signalLevel = result.level,
                    frequency = result.frequency
                )
            }.filter { it.channel > 0 }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * ✅ تحلیل کانال‌ها و پیشنهاد بهترین
     */
    suspend fun analyzeChannels(context: Context): ChannelAnalysis = withContext(Dispatchers.IO) {
        val scanned = scanWifiChannels(context)
        
        // شمارش استفاده از هر کانال
        val channelUsage = scanned.groupBy { it.channel }
            .mapValues { it.value.size }
        
        val crowdedChannels = channelUsage.filter { it.value >= 3 }.keys.toList()
        val freeChannels = channels24.filter { it !in crowdedChannels }
        
        // پیدا کردن بهترین کانال (کمترین استفاده)
        val bestChannel = freeChannels.firstOrNull() 
            ?: channelUsage.minByOrNull { it.value }?.key 
            ?: 6
        
        // کانال فعلی مودم (تقریبی - از strongest signal)
        val currentChannel = scanned.maxByOrNull { it.signalLevel }?.channel ?: 1
        
        val recommendation = when {
            bestChannel == currentChannel -> "✅ کانال فعلی شما بهینه است"
            bestChannel in listOf(1, 6, 11) -> "⚠️ کانال $currentChannel شلوغ است. به کانال $bestChannel تغییر دهید"
            else -> "⚠️ تداخل زیاد detected. به کانال $bestChannel تغییر دهید"
        }
        
        ChannelAnalysis(
            bestChannel = bestChannel,
            currentChannel = currentChannel,
            crowdedChannels = crowdedChannels,
            freeChannels = freeChannels,
            recommendation = recommendation
        )
    }

    private fun frequencyToChannel(freq: Int): Int {
        return when {
            freq == 2484 -> 14
            freq < 2484 -> (freq - 2407) / 5
            freq in 4910..4980 -> (freq - 4000) / 5
            freq < 5925 -> (freq - 5000) / 5
            freq == 5935 -> 2
            freq <= 45000 -> (freq - 5950) / 5
            freq >= 58320 && freq <= 70200 -> (freq - 56160) / 2160
            else -> -1
        }
    }
}
