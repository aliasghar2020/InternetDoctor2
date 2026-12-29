package com.ali.internetdoctor2.diagnosis

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.ali.internetdoctor2.data.DiagnosisResult
import com.ali.internetdoctor2.data.TestServer
import com.ali.internetdoctor2.utils.NetworkRequestManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL

class ProblemAnalyzer(private val context: Context) {
    
    suspend fun analyzeNetwork(server: TestServer): DiagnosisResult = withContext(Dispatchers.IO) {
        // ✅ بررسی rate limit
        val status = NetworkRequestManager.speedTestLimiter.getStatus()
        if (status.isLimited) {
            return@withContext DiagnosisResult(
                isHealthy = false,
                summary = "⚠️ تعداد تست‌ها زیاد است. ${status.windowResetMs / 1000} ثانیه صبر کنید",
                quality = null,
                timestamp = System.currentTimeMillis(),
                suggestedSettings = listOf("کمی صبر کنید و دوباره تست کنید")
            )
        }
        
        try {
            val isConnected = isInternetAvailable()
            if (!isConnected) {
                return@withContext DiagnosisResult(
                    isHealthy = false,
                    summary = "❌ اتصال اینترنت برقرار نیست",
                    quality = null,
                    timestamp = System.currentTimeMillis(),
                    suggestedSettings = listOf(
                        "WiFi یا داده موبایل را بررسی کنید",
                        "مودم را ریستارت کنید"
                    )
                )
            }
            
            val pingMs = testPing(server)
            val downloadSpeed = testDownloadSpeed(server)
            val packetLoss = testPacketLoss(server)
            
            val isHealthy = pingMs < 100 && downloadSpeed > 1.0 && packetLoss < 5.0
            
            val quality = com.ali.internetdoctor2.data.NetworkQuality(
                pingMs = pingMs,
                downloadSpeedMbps = downloadSpeed,
                uploadSpeedMbps = downloadSpeed * 0.3,
                packetLossPercent = packetLoss,
                jitterMs = (pingMs * 0.1).toLong(),
                signalStrengthDbm = getSignalStrength()
            )
            
            DiagnosisResult(
                isHealthy = isHealthy,
                summary = if (isHealthy) "✅ اینترنت سالم است" else "⚠️ مشکلاتی detected شد",
                quality = quality,
                timestamp = System.currentTimeMillis(),
                suggestedSettings = if (isHealthy) emptyList() else listOf("با ISP تماس بگیرید")
            )
        } catch (e: Exception) {
            DiagnosisResult(
                isHealthy = false,
                summary = "❌ خطا در آنالیز: ${e.message}",
                quality = null,
                timestamp = System.currentTimeMillis(),
                suggestedSettings = listOf("دوباره تلاش کنید")
            )
        }
    }
    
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
    
    private suspend fun testPing(server: TestServer): Long {
        return try {
            val startTime = System.currentTimeMillis()
            val address = InetAddress.getByName("google.com")
            val reachable = address.isReachable(3000)
            val endTime = System.currentTimeMillis()
            if (reachable) endTime - startTime else 999L
        } catch (e: Exception) {
            999L
        }
    }
    
    private suspend fun testDownloadSpeed(server: TestServer): Double {
        return try {
            val url = URL("https://speed.hetzner.de/100MB.bin")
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
                if (totalBytes >= 500_000) break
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
    
    private suspend fun testPacketLoss(server: TestServer): Double {
        return try {
            var success = 0
            val total = 5
            for (i in 1..total) {
                try {
                    val address = InetAddress.getByName("google.com")
                    if (address.isReachable(2000)) success++
                } catch (e: Exception) { }
            }
            ((total - success).toDouble() / total) * 100
        } catch (e: Exception) {
            100.0
        }
    }
    
    private fun getSignalStrength(): Int {
        return try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? android.net.wifi.WifiManager
            wifiManager?.connectionInfo?.rssi ?: 0
        } catch (e: Exception) {
            0
        }
    }
}
