package com.ali.internetdoctor2.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class ThrottlingResult(
    val smallFileSpeed: Double,
    val mediumFileSpeed: Double,
    val largeFileSpeed: Double,
    val streamingSpeed: Double,
    val isThrottled: Boolean,
    val throttleType: ThrottleType,
    val confidence: Int,
    val details: String
)

enum class ThrottleType {
    NONE, STREAMING, LARGE_DOWNLOAD, P2P, TIME_BASED, UNKNOWN
}

// ✅ ✅ ✅ data class به جای nested Pair
data class ThrottleAnalysis(
    val isThrottled: Boolean,
    val throttleType: ThrottleType,
    val confidence: Int,
    val details: String
)

class ThrottlingTester {

    suspend fun testThrottling(): ThrottlingResult = withContext(Dispatchers.IO) {
        try {
            val smallSpeed = testDownloadSpeed("https://speed.hetzner.de/100MB.bin", 500_000, 10000)
            val mediumSpeed = testDownloadSpeed("https://speed.hetzner.de/100MB.bin", 5_000_000, 15000)
            val largeSpeed = testDownloadSpeed("https://speed.hetzner.de/100MB.bin", 20_000_000, 20000)
            val streamingSpeed = testStreamingSimulation()

            // ✅ ✅ ✅ استفاده از data class به جای nested Pair
            val analysis = analyzeResults(smallSpeed, mediumSpeed, largeSpeed, streamingSpeed)

            ThrottlingResult(
                smallFileSpeed = smallSpeed,
                mediumFileSpeed = mediumSpeed,
                largeFileSpeed = largeSpeed,
                streamingSpeed = streamingSpeed,
                isThrottled = analysis.isThrottled,
                throttleType = analysis.throttleType,
                confidence = analysis.confidence,
                details = analysis.details
            )
        } catch (e: Exception) {
            ThrottlingResult(0.0, 0.0, 0.0, 0.0, false, ThrottleType.UNKNOWN, 0, "❌ خطا: ${e.message}")
        }
    }

    private suspend fun testDownloadSpeed(url: String, maxBytes: Long, timeout: Int): Double = withContext(Dispatchers.IO) {
        try {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.connectTimeout = timeout
            connection.readTimeout = timeout
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "Mozilla/5.0")
            connection.connect()

            val inputStream = connection.inputStream
            val buffer = ByteArray(65536)
            var totalBytes = 0L
            var bytesRead: Int
            val startTime = System.currentTimeMillis()

            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                totalBytes += bytesRead
                if (totalBytes >= maxBytes) break
                if (System.currentTimeMillis() - startTime > timeout) break
            }

            inputStream.close()
            connection.disconnect()

            val duration = (System.currentTimeMillis() - startTime) / 1000.0
            if (duration > 0 && totalBytes > 0) (totalBytes * 8.0) / (duration * 1_000_000) else 0.0
        } catch (e: Exception) { 0.0 }
    }

    private suspend fun testStreamingSimulation(): Double = withContext(Dispatchers.IO) {
        try {
            val urls = listOf(
                "https://speed.hetzner.de/100MB.bin",
                "https://speed.hetzner.de/100MB.bin",
                "https://speed.hetzner.de/100MB.bin"
            )

            var totalBytes = 0L
            var totalTime = 0.0

            for (url in urls) {
                val connection = URL(url).openConnection() as HttpURLConnection
                connection.connectTimeout = 5000
                connection.readTimeout = 5000
                connection.setRequestProperty("User-Agent", "Mozilla/5.0")
                connection.connect()

                val inputStream = connection.inputStream
                val buffer = ByteArray(65536)
                var bytesRead: Int
                val startTime = System.currentTimeMillis()
                var chunkBytes = 0L

                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    chunkBytes += bytesRead
                    if (chunkBytes >= 200_000) break
                }

                val duration = (System.currentTimeMillis() - startTime) / 1000.0
                totalBytes += chunkBytes
                totalTime += duration

                inputStream.close()
                connection.disconnect()

                if (duration > 0) kotlinx.coroutines.delay(100)
            }

            if (totalTime > 0 && totalBytes > 0) (totalBytes * 8.0) / (totalTime * 1_000_000) else 0.0
        } catch (e: Exception) { 0.0 }
    }

    // ✅ ✅ ✅ برگرداندن data class به جای nested Pair
    private fun analyzeResults(
        small: Double, medium: Double, large: Double, streaming: Double
    ): ThrottleAnalysis {
        if (small == 0.0 || medium == 0.0 || large == 0.0) {
            return ThrottleAnalysis(false, ThrottleType.UNKNOWN, 0, "داده کافی نیست")
        }

        val details = StringBuilder()
        details.appendLine("📊 نتایج تست:")
        details.appendLine("• فایل کوچک (500KB): ${String.format("%.2f", small)} Mbps")
        details.appendLine("• فایل متوسط (5MB): ${String.format("%.2f", medium)} Mbps")
        details.appendLine("• فایل بزرگ (20MB): ${String.format("%.2f", large)} Mbps")
        details.appendLine("• Streaming: ${String.format("%.2f", streaming)} Mbps")
        details.appendLine()

        if (streaming > 0 && small > 0) {
            val streamingRatio = streaming / small
            if (streamingRatio < 0.5) {
                details.appendLine("⚠️ سرعت streaming ${String.format("%.0f", (1 - streamingRatio) * 100)}% کمتر است")
                details.appendLine("💡 احتمالاً ISP streaming را throttle می‌کند")
                return ThrottleAnalysis(true, ThrottleType.STREAMING, 85, details.toString())
            }
        }

        if (large > 0 && small > 0) {
            val largeRatio = large / small
            if (largeRatio < 0.6) {
                details.appendLine("⚠️ سرعت دانلود بزرگ ${String.format("%.0f", (1 - largeRatio) * 100)}% کمتر است")
                details.appendLine("💡 ISP ممکن است دانلودهای بزرگ را محدود کند")
                return ThrottleAnalysis(true, ThrottleType.LARGE_DOWNLOAD, 75, details.toString())
            }
        }

        if (medium > 0 && small > 0) {
            val mediumRatio = medium / small
            if (mediumRatio < 0.7) {
                details.appendLine("⚠️ سرعت فایل متوسط کمی کمتر است")
                return ThrottleAnalysis(true, ThrottleType.TIME_BASED, 60, details.toString())
            }
        }

        details.appendLine("✅ هیچ throttling قابل تشخیصی یافت نشد")
        return ThrottleAnalysis(false, ThrottleType.NONE, 90, details.toString())
    }
}
