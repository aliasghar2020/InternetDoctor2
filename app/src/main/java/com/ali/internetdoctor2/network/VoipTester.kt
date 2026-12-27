package com.ali.internetdoctor2.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress

data class VoipResult(
    val latency: Long,           // ms
    val jitter: Long,            // ms
    val packetLoss: Double,      // %
    val mosScore: Double,        // 1.0 - 5.0
    val quality: VoipQuality,    // کیفیت
    val codec: String,           // codec پیشنهادی
    val details: String
)

enum class VoipQuality {
    EXCELLENT,   // MOS 4.3-5.0
    GOOD,        // MOS 4.0-4.3
    FAIR,        // MOS 3.6-4.0
    POOR,        // MOS 3.1-3.6
    BAD          // MOS < 3.1
}

class VoipTester {

    suspend fun testVoipQuality(): VoipResult = withContext(Dispatchers.IO) {
        try {
            // ✅ شبیه‌سازی ۵۰ پکت VoIP
            val pings = mutableListOf<Long>()
            val targetHost = "8.8.8.8"  // Google DNS

            for (i in 1..50) {
                val rtt = measurePing(targetHost)
                if (rtt > 0) {
                    pings.add(rtt)
                }
                kotlinx.coroutines.delay(20)  // 20ms بین پکت‌ها (شبیه VoIP)
            }

            if (pings.isEmpty()) {
                return@withContext VoipResult(
                    latency = 0,
                    jitter = 0,
                    packetLoss = 100.0,
                    mosScore = 1.0,
                    quality = VoipQuality.BAD,
                    codec = "N/A",
                    details = "❌ عدم دسترسی به اینترنت"
                )
            }

            val avgLatency = pings.average().toLong()
            val jitter = calculateJitter(pings)
            val packetLoss = ((50 - pings.size) / 50.0) * 100

            // ✅ محاسبه MOS Score
            val mosScore = calculateMosScore(avgLatency, jitter, packetLoss)
            val quality = getQualityFromMos(mosScore)
            val codec = recommendCodec(quality)

            val details = buildDetails(avgLatency, jitter, packetLoss, mosScore, quality, codec)

            VoipResult(
                latency = avgLatency,
                jitter = jitter,
                packetLoss = packetLoss,
                mosScore = mosScore,
                quality = quality,
                codec = codec,
                details = details
            )
        } catch (e: Exception) {
            VoipResult(
                latency = 0,
                jitter = 0,
                packetLoss = 100.0,
                mosScore = 1.0,
                quality = VoipQuality.BAD,
                codec = "N/A",
                details = "❌ خطا: ${e.message}"
            )
        }
    }

    private fun measurePing(host: String): Long {
        return try {
            val startTime = System.currentTimeMillis()
            val reachable = InetAddress.getByName(host).isReachable(2000)
            val endTime = System.currentTimeMillis()

            if (reachable) {
                endTime - startTime
            } else {
                0
            }
        } catch (e: Exception) {
            0
        }
    }

    private fun calculateJitter(pings: List<Long>): Long {
        if (pings.size < 2) return 0

        var jitterSum = 0L
        for (i in 1 until pings.size) {
            jitterSum += Math.abs(pings[i] - pings[i - 1])
        }

        return (jitterSum / (pings.size - 1))
    }

    private fun calculateMosScore(latency: Long, jitter: Long, packetLoss: Double): Double {
        // ✅ فرمول ساده‌شده MOS
        // MOS = 5 - (latency_factor + jitter_factor + packet_loss_factor)

        val latencyFactor = when {
            latency < 50 -> 0.0
            latency < 100 -> 0.5
            latency < 150 -> 1.0
            latency < 200 -> 1.5
            latency < 300 -> 2.5
            else -> 3.5
        }

        val jitterFactor = when {
            jitter < 10 -> 0.0
            jitter < 20 -> 0.3
            jitter < 30 -> 0.7
            jitter < 50 -> 1.2
            else -> 2.0
        }

        val packetLossFactor = when {
            packetLoss < 1 -> 0.0
            packetLoss < 3 -> 0.5
            packetLoss < 5 -> 1.0
            packetLoss < 10 -> 2.0
            else -> 3.5
        }

        val mos = 5.0 - latencyFactor - jitterFactor - packetLossFactor
        return mos.coerceIn(1.0, 5.0)
    }

    private fun getQualityFromMos(mos: Double): VoipQuality {
        return when {
            mos >= 4.3 -> VoipQuality.EXCELLENT
            mos >= 4.0 -> VoipQuality.GOOD
            mos >= 3.6 -> VoipQuality.FAIR
            mos >= 3.1 -> VoipQuality.POOR
            else -> VoipQuality.BAD
        }
    }

    private fun recommendCodec(quality: VoipQuality): String {
        return when (quality) {
            VoipQuality.EXCELLENT -> "G.711 (بدون فشرده‌سازی)"
            VoipQuality.GOOD -> "G.722 (HD Voice)"
            VoipQuality.FAIR -> "G.729 (فشرده)"
            VoipQuality.POOR -> "Opus (تطبیقی)"
            VoipQuality.BAD -> "G.729 (حداقل پهنای باند)"
        }
    }

    private fun buildDetails(
        latency: Long,
        jitter: Long,
        packetLoss: Double,
        mos: Double,
        quality: VoipQuality,
        codec: String
    ): String {
        val sb = StringBuilder()
        sb.appendLine("📞 تست کیفیت VoIP")
        sb.appendLine()
        sb.appendLine("⏱️ تأخیر (Latency): ${latency}ms")
        sb.appendLine("📊 جیتر (Jitter): ${jitter}ms")
        sb.appendLine("📉 افت بسته (Packet Loss): ${String.format("%.1f", packetLoss)}%")
        sb.appendLine()
        sb.appendLine("🎯 امتیاز MOS: ${String.format("%.2f", mos)} / 5.0")
        sb.appendLine("✅ کیفیت: ${getQualityLabel(quality)}")
        sb.appendLine("🔧 Codec پیشنهادی: $codec")
        sb.appendLine()

        when (quality) {
            VoipQuality.EXCELLENT -> sb.appendLine("🏆 عالی برای تماس‌های VoIP و ویدیویی")
            VoipQuality.GOOD -> sb.appendLine("👍 خوب برای تماس‌های صوتی")
            VoipQuality.FAIR -> sb.appendLine("⚠️ قابل قبول ولی ممکن است کیفیت کم باشد")
            VoipQuality.POOR -> sb.appendLine("❌ ضعیف - احتمالاً قطع و وصل می‌شود")
            VoipQuality.BAD -> sb.appendLine("🚫 بسیار ضعیف - غیرقابل استفاده")
        }

        return sb.toString()
    }

    private fun getQualityLabel(quality: VoipQuality): String {
        return when (quality) {
            VoipQuality.EXCELLENT -> "عالی"
            VoipQuality.GOOD -> "خوب"
            VoipQuality.FAIR -> "متوسط"
            VoipQuality.POOR -> "ضعیف"
            VoipQuality.BAD -> "بسیار ضعیف"
        }
    }
}
