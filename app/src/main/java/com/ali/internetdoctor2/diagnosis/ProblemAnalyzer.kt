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
        // بررسی rate limit
        val status = NetworkRequestManager.speedTestLimiter.getStatus()
        if (status.isLimited) {
            return@withContext DiagnosisResult(
                isHealthy = false,
                summary = "⚠️ تعداد تست زیاد است. ${status.windowResetMs / 1000} ثانیه صبر کنید",
                quality = null,
                timestamp = System.currentTimeMillis()
            )
        }
        
        try {
            if (!isInternetAvailable()) {
                return@withContext DiagnosisResult(
                    isHealthy = false,
                    summary = "❌ اتصال اینترنت برقرار نیست",
                    quality = null,
                    timestamp = System.currentTimeMillis()
                )
            }
            
            val pingMs = testPing()
            val downloadSpeed = testDownloadSpeed()
            val packetLoss = testPacketLoss()
            val isHealthy = pingMs < 100 && downloadSpeed > 1.0 && packetLoss < 5.0
            
            DiagnosisResult(
                isHealthy = isHealthy,
                summary = if (isHealthy) "✅ اینترنت سالم است" else "⚠️ مشکلاتی detected شد",
                quality = null,
                timestamp = System.currentTimeMillis()
            )
        } catch (e: Exception) {
            DiagnosisResult(
                isHealthy = false,
                summary = "❌ خطا: ${e.message}",
                quality = null,
                timestamp = System.currentTimeMillis()
            )
        }
    }
    
    private fun isInternetAvailable(): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (e: Exception) { false }
    }
    
    private suspend fun testPing(): Long {
        return try {
            val start = System.currentTimeMillis()
            val reachable = InetAddress.getByName("google.com").isReachable(3000)
            if (reachable) System.currentTimeMillis() - start else 999L
        } catch (e: Exception) { 999L }
    }
    
    private suspend fun testDownloadSpeed(): Double {
        return try {
            val url = URL("https://speed.hetzner.de/100MB.bin")
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            conn.connect()
            val input = conn.inputStream
            val buffer = ByteArray(8192)
            var total = 0L
            val start = System.currentTimeMillis()
            while (input.read(buffer) != -1) {
                total += buffer.size
                if (total >= 500_000 || System.currentTimeMillis() - start > 10000) break
            }
            input.close()
            conn.disconnect()
            val duration = (System.currentTimeMillis() - start) / 1000.0
            if (duration > 0) (total * 8.0) / (duration * 1_000_000) else 0.0
        } catch (e: Exception) { 0.0 }
    }
    
    private suspend fun testPacketLoss(): Double {
        return try {
            var success = 0
            repeat(5) {
                try {
                    if (InetAddress.getByName("google.com").isReachable(2000)) success++
                } catch (e: Exception) { }
            }
            ((5 - success).toDouble() / 5) * 100
        } catch (e: Exception) { 100.0 }
    }
}
