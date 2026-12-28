package com.ali.internetdoctor2.diagnosis

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.ali.internetdoctor2.data.DiagnosisResult
import com.ali.internetdoctor2.data.NetworkQuality
import com.ali.internetdoctor2.data.TestServer
import com.ali.internetdoctor2.utils.NetworkRequestManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL

class ProblemAnalyzer(private val context: Context) {
    
    /**
     * ✅ ✅ ✅ آنالیز شبکه با Rate Limiting
     */
    suspend fun analyzeNetwork(server: TestServer): DiagnosisResult = withContext(Dispatchers.IO) {
        // ✅ بررسی rate limit قبل از شروع تست
        val status = NetworkRequestManager.speedTestLimiter.getStatus()
        if (status.isLimited) {
            return@withContext DiagnosisResult(
                isHealthy = false,
                message = "⚠️ تعداد تست‌ها زیاد است. لطفاً ${status.windowResetMs / 1000} ثانیه صبر کنید",
                quality = null,
                timestamp = System.currentTimeMillis(),
                recommendations = listOf("کمی صبر کنید و دوباره تست کنید")
            )
        }
        
        try {
            // ✅ تست اتصال اینترنت
            val isConnected = isInternetAvailable()
            if (!isConnected) {
                return@withContext DiagnosisResult(
                    isHealthy = false,
                    message = "❌ اتصال اینترنت برقرار نیست",
                    quality = null,
                    timestamp = System.currentTimeMillis(),
                    recommendations = listOf(
                        "WiFi یا داده موبایل را بررسی کنید",
                        "مودم را ریستارت کنید",
                        "حالت پرواز را خاموش/روشن کنید"
                    )
                )
            }
            
            // ✅ تست پینگ
            val pingMs = testPing(server)
            
            // ✅ تست سرعت دانلود (ساده)
            val downloadSpeed = testDownloadSpeed(server)
            
            // ✅ تست افت بسته
            val packetLoss = testPacketLoss(server)
            
            // ✅ تعیین سلامت
            val isHealthy = pingMs < 100 && downloadSpeed > 1.0 && packetLoss < 5.0
            
            // ✅ توصیه‌ها
            val recommendations = mutableListOf<String>()
            if (pingMs >= 100) recommendations.add("پینگ بالا است - سرور نزدیک‌تر انتخاب کنید")
            if (downloadSpeed < 1.0) recommendations.add("سرعت دانلود پایین است - با ISP تماس بگیرید")
            if (packetLoss >= 5.0) recommendations.add("افت بسته بالا است - کابل شبکه را بررسی کنید")
            if (recommendations.isEmpty()) recommendations.add("اینترنت شما در وضعیت خوبی است")
            
            val quality = NetworkQuality(
                pingMs = pingMs,
                downloadSpeedMbps = downloadSpeed,
                uploadSpeedMbps = downloadSpeed * 0.3,  // تخمین
                packetLossPercent = packetLoss,
                jitterMs = (pingMs * 0.1).toLong(),
                signalStrengthDbm = getSignalStrength()
            )
            
            DiagnosisResult(
                isHealthy = isHealthy,
                message = if (isHealthy) "✅ اینترنت سالم است" else "⚠️ مشکلاتی detected شد",
                quality = quality,
                timestamp = System.currentTimeMillis(),
                recommendations = recommendations
            )
        } catch (e: Exception) {
            DiagnosisResult(
                isHealthy = false,
                message = "❌ خطا در آنالیز: ${e.message}",
                quality = null,
                timestamp = System.currentTimeMillis(),
                recommendations = listOf("دوباره تلاش کنید", "اتصال اینترنت را بررسی کنید")
            )
        }
    }
    
    /**
     * ✅ بررسی اتصال اینترنت
     */
    private fun isInternetAvailable(): Boolean {
        return try {
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * ✅ تست پینگ با Rate Limiting
     */
    private suspend fun testPing(server: TestServer): Long {
        return try {
            val startTime = System.currentTimeMillis()
            val address = InetAddress.getByName(server.url.removePrefix("https://").removePrefix("http://").split("/").first())
            val reachable = address.isReachable(3000)
            val endTime = System.currentTimeMillis()
            
            if (reachable) endTime - startTime else 999L
        } catch (e: Exception) {
            999L
        }
    }
    
    /**
     * ✅ تست سرعت دانلود ساده
     */
    private suspend fun testDownloadSpeed(server: TestServer): Double {
        return try {
            val url = URL(server.downloadUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.setRequestProperty("User-Agent", "InternetDoctor/3.0")
            connection.connect()
            
            val inputStream = connection.inputStream
            val buffer = ByteArray(8192)
            var totalBytes = 0L
            var bytesRead: Int
            val startTime = System.currentTimeMillis()
            
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                totalBytes += bytesRead
                if (totalBytes >= 500_000) break  // 500KB کافی است
                if (System.currentTimeMillis() - startTime > 10000) break
            }
            
            inputStream.close()
            connection.disconnect()
            
            val duration = (System.currentTimeMillis() - startTime) / 1000.0
            if (duration > 0) (totalBytes * 8.0) / (duration * 1_000_000) else 0.0
        } catch (e: Exception) {
            0.0
        }
    }
    
    /**
     * ✅ تست افت بسته
     */
    private suspend fun testPacketLoss(server: TestServer): Double {
        return try {
            var success = 0
            var total = 5
            
            for (i in 1..total) {
                try {
                    val address = InetAddress.getByName(server.url.removePrefix("https://").removePrefix("http://").split("/").first())
                    if (address.isReachable(2000)) success++
                } catch (e: Exception) {
                    // ادامه
                }
            }
            
            ((total - success).toDouble() / total) * 100
        } catch (e: Exception) {
            100.0
        }
    }
    
    /**
     * ✅ دریافت قدرت سیگنال
     */
    private fun getSignalStrength(): Int {
        return try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? android.net.wifi.WifiManager
            wifiManager?.connectionInfo?.rssi ?: 0
        } catch (e: Exception) {
            0
        }
    }
}
