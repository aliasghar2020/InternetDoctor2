package com.ali.internetdoctor2.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class StreamingResult(
    val downloadSpeed: Double,     // Mbps
    val supportedQualities: List<VideoQuality>,
    val recommendedQuality: VideoQuality,
    val details: String
)

data class VideoQuality(
    val name: String,              // 480p, 720p, 1080p, 4K
    val requiredSpeed: Double,     // Mbps مورد نیاز
    val supported: Boolean         // آیا پشتیبانی می‌شود؟
)

class StreamingTester {

    suspend fun testStreamingQuality(): StreamingResult = withContext(Dispatchers.IO) {
        try {
            // ✅ تست سرعت دانلود
            val downloadSpeed = testDownloadSpeed()

            // ✅ کیفیت‌های ویدیویی
            val qualities = listOf(
                VideoQuality("480p (SD)", 3.0, downloadSpeed >= 3.0),
                VideoQuality("720p (HD)", 5.0, downloadSpeed >= 5.0),
                VideoQuality("1080p (Full HD)", 8.0, downloadSpeed >= 8.0),
                VideoQuality("1440p (2K)", 16.0, downloadSpeed >= 16.0),
                VideoQuality("2160p (4K)", 25.0, downloadSpeed >= 25.0)
            )

            val recommended = qualities.lastOrNull { it.supported } ?: qualities.first()

            val details = buildDetails(downloadSpeed, qualities, recommended)

            StreamingResult(
                downloadSpeed = downloadSpeed,
                supportedQualities = qualities,
                recommendedQuality = recommended,
                details = details
            )
        } catch (e: Exception) {
            StreamingResult(
                downloadSpeed = 0.0,
                supportedQualities = emptyList(),
                recommendedQuality = VideoQuality("480p (SD)", 3.0, false),
                details = "❌ خطا: ${e.message}"
            )
        }
    }

    private fun testDownloadSpeed(): Double {
        return try {
            val url = URL("https://speed.hetzner.de/100MB.bin")
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.setRequestProperty("User-Agent", "Mozilla/5.0")
            connection.connect()

            val inputStream = connection.inputStream
            val buffer = ByteArray(65536)
            var totalBytes = 0L
            var bytesRead: Int
            val startTime = System.currentTimeMillis()

            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                totalBytes += bytesRead
                if (totalBytes >= 5_000_000) break  // 5MB
                if (System.currentTimeMillis() - startTime > 10000) break
            }

            inputStream.close()
            connection.disconnect()

            val duration = (System.currentTimeMillis() - startTime) / 1000.0
            if (duration > 0 && totalBytes > 0) {
                (totalBytes * 8.0) / (duration * 1_000_000)
            } else {
                0.0
            }
        } catch (e: Exception) {
            0.0
        }
    }

    private fun buildDetails(
        speed: Double,
        qualities: List<VideoQuality>,
        recommended: VideoQuality
    ): String {
        val sb = StringBuilder()
        sb.appendLine("🎬 تست کیفیت Streaming")
        sb.appendLine()
        sb.appendLine("📥 سرعت دانلود: ${String.format("%.2f", speed)} Mbps")
        sb.appendLine()
        sb.appendLine("✅ کیفیت‌های پشتیبانی شده:")
        qualities.filter { it.supported }.forEach { q ->
            sb.appendLine("  • ${q.name} (${String.format("%.1f", q.requiredSpeed)} Mbps)")
        }
        sb.appendLine()
        sb.appendLine("❌ کیفیت‌های پشتیبانی نشده:")
        qualities.filter { !it.supported }.forEach { q ->
            sb.appendLine("  • ${q.name} (${String.format("%.1f", q.requiredSpeed)} Mbps)")
        }
        sb.appendLine()
        sb.appendLine("🎯 کیفیت پیشنهادی: ${recommended.name}")
        sb.appendLine()

        when {
            speed >= 25 -> sb.appendLine("🏆 عالی! می‌توانید 4K استریم کنید")
            speed >= 16 -> sb.appendLine("👍 بسیار خوب! 2K بدون مشکل")
            speed >= 8 -> sb.appendLine("✅ خوب! 1080p Full HD")
            speed >= 5 -> sb.appendLine("⚠️ متوسط - 720p HD")
            speed >= 3 -> sb.appendLine("📺 قابل قبول - 480p SD")
            else -> sb.appendLine("❌ ضعیف - حتی 480p هم ممکن است buffer کند")
        }

        return sb.toString()
    }
}
