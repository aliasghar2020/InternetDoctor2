package com.ali.internetdoctor2.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class ThrottlingResult(
    val smallFileSpeed: Double,      // Mbps - فایل کوچک (< 1MB)
    val mediumFileSpeed: Double,     // Mbps - فایل متوسط (1-10MB)
    val largeFileSpeed: Double,      // Mbps - فایل بزرگ (> 10MB)
    val streamingSpeed: Double,      // Mbps - شبیه‌سازی streaming
    val isThrottled: Boolean,        // آیا throttling تشخیص داده شد؟
    val throttleType: ThrottleType,  // نوع throttling
    val confidence: Int,             // اطمینان (0-100)
    val details: String              // توضیحات
)

enum class ThrottleType {
    NONE,                    // بدون throttling
    STREAMING,               // فقط streaming throttle می‌شود
    LARGE_DOWNLOAD,          // دانلود بزرگ throttle می‌شود
    P2P,                     // P2P throttle می‌شود
    TIME_BASED,              // در ساعات شلوغ throttle می‌شود
    UNKNOWN                  // نامشخص
}

class ThrottlingTester {

    suspend fun testThrottling(): ThrottlingResult = withContext(Dispatchers.IO) {
        try {
            // ✅ تست ۱: فایل کوچک (باید سریع باشد)
            val smallSpeed = testDownloadSpeed(
                "https://speed.hetzner.de/100MB.bin",
                maxBytes = 500_000,  // 500KB
                timeout = 10000
            )

            // ✅ تست ۲: فایل متوسط
            val mediumSpeed = testDownloadSpeed(
                "https://speed.hetzner.de/100MB.bin",
                maxBytes = 5_000_000,  // 5MB
                timeout = 15000
            )

            // ✅ تست ۳: فایل بزرگ
            val largeSpeed = testDownloadSpeed(
                "https://speed.hetzner.de/100MB.bin",
                maxBytes = 20_000_000,  // 20MB
                timeout = 20000
            )

            // ✅ تست ۴: شبیه‌سازی streaming (چند اتصال کوچک)
            val streamingSpeed = testStreamingSimulation()

            // ✅ تشخیص throttling
            val (isThrottled, throttleType, confidence, details) = analyzeResults(
                smallSpeed, mediumSpeed, largeSpeed, streamingSpeed
            )

            ThrottlingResult(
                smallFileSpeed = smallSpeed,
                mediumFileSpeed = mediumSpeed,
                largeFileSpeed = largeSpeed,
                streamingSpeed = streamingSpeed,
                isThrottled = isThrottled,
                throttleType = throttleType,
                confidence = confidence,
                details = details
            )
        } catch (e: Exception) {
            ThrottlingResult(
                smallFileSpeed = 0.0,
                mediumFileSpeed = 0.0,
                largeFileSpeed = 0.0,
                streamingSpeed = 0.0,
                isThrottled = false,
                throttleType = ThrottleType.UNKNOWN,
                confidence = 0,
                details = "❌ خطا در تست: ${e.message}"
            )
        }
    }

    private suspend fun testDownloadSpeed(
        url: String,
        maxBytes: Long,
        timeout: Int
    ): Double = withContext(Dispatchers.IO) {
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
            if (duration > 0 && totalBytes > 0) {
                (totalBytes * 8.0) / (duration * 1_000_000)
            } else {
                0.0
            }
        } catch (e: Exception) {
            0.0
        }
    }

    private suspend fun testStreamingSimulation(): Double = withContext(Dispatchers.IO) {
        try {
            // شبیه‌سازی streaming با چند اتصال کوچک متوالی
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
                    if (chunkBytes >= 200_000) break  // 200KB هر chunk
                }

                val duration = (System.currentTimeMillis() - startTime) / 1000.0
                totalBytes += chunkBytes
                totalTime += duration

                inputStream.close()
                connection.disconnect()

                if (duration > 0) {
                    kotlinx.coroutines.delay(100)  // فاصله بین chunk ها
                }
            }

            if (totalTime > 0 && totalBytes > 0) {
                (totalBytes * 8.0) / (totalTime * 1_000_000)
            } else {
                0.0
            }
        } catch (e: Exception) {
            0.0
        }
    }

    private fun analyzeResults(
        small: Double,
        medium: Double,
        large: Double,
        streaming: Double
    ): Pair<Boolean, Pair<ThrottleType, Pair<Int, String>>> {
        if (small == 0.0 || medium == 0.0 || large == 0.0) {
            return false to (ThrottleType.UNKNOWN to (0 to "داده کافی نیست"))
        }

        val details = StringBuilder()
        details.appendLine("📊 نتایج تست:")
        details.appendLine("• فایل کوچک (500KB): ${String.format("%.2f", small)} Mbps")
        details.appendLine("• فایل متوسط (5MB): ${String.format("%.2f", medium)} Mbps")
        details.appendLine("• فایل بزرگ (20MB): ${String.format("%.2f", large)} Mbps")
        details.appendLine("• Streaming: ${String.format("%.2f", streaming)} Mbps")
        details.appendLine()

        // ✅ تشخیص Streaming Throttling
        if (streaming > 0 && small > 0) {
            val streamingRatio = streaming / small
            if (streamingRatio < 0.5) {
                details.appendLine("⚠️ سرعت streaming ${String.format("%.0f", (1 - streamingRatio) * 100)}% کمتر از دانلود عادی است")
                details.appendLine("💡 احتمالاً ISP شما streaming را throttle می‌کند")
                return true to (ThrottleType.STREAMING to (85 to details.toString()))
            }
        }

        // ✅ تشخیص Large Download Throttling
        if (large > 0 && small > 0) {
            val largeRatio = large / small
            if (largeRatio < 0.6) {
                details.appendLine("⚠️ سرعت دانلود بزرگ ${String.format("%.0f", (1 - largeRatio) * 100)}% کمتر از فایل کوچک است")
                details.appendLine("💡 ISP ممکن است دانلودهای بزرگ را محدود کند")
                return true to (ThrottleType.LARGE_DOWNLOAD to (75 to details.toString()))
            }
        }

        // ✅ تشخیص Medium Throttling
        if (medium > 0 && small > 0) {
            val mediumRatio = medium / small
            if (mediumRatio < 0.7) {
                details.appendLine("⚠️ سرعت فایل متوسط کمی کمتر است")
                return true to (ThrottleType.TIME_BASED to (60 to details.toString()))
            }
        }

        details.appendLine("✅ هیچ throttling قابل تشخیصی یافت نشد")
        return false to (ThrottleType.NONE to (90 to details.toString()))
    }
}
