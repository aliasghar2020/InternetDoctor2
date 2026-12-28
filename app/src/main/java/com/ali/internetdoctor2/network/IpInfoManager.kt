package com.ali.internetdoctor2.network

import android.content.Context
import com.ali.internetdoctor2.utils.NetworkRequestManager
import com.ali.internetdoctor2.utils.NetworkResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class IpInfo(
    val ip: String,
    val city: String,
    val region: String,
    val country: String,
    val org: String,
    val timezone: String,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
) {
    val publicIp: String get() = ip
    val isp: String get() = org
}

class IpInfoManager(private val context: Context) {
    
    private var cachedIpInfo: IpInfo? = null
    
    suspend fun getIpInfo(): IpInfo? = withContext(Dispatchers.IO) {
        try {
            val result = NetworkRequestManager.executeWithRateLimit(
                key = "ip_info_main",
                ttlMs = 10 * 60_000L,
                limiter = NetworkRequestManager.ipInfoLimiter,
                maxRetries = 2
            ) {
                fetchIpInfoFromNetwork()
            }
            
            when (result) {
                is NetworkResult.Success -> {
                    cachedIpInfo = result.data
                    result.data
                }
                is NetworkResult.Error -> cachedIpInfo
            }
        } catch (e: Exception) {
            cachedIpInfo
        }
    }
    
    private fun fetchIpInfoFromNetwork(): IpInfo {
        val url = URL("https://ipinfo.io/json")
        val connection = url.openConnection() as HttpURLConnection
        connection.connectTimeout = 10000
        connection.readTimeout = 10000
        connection.requestMethod = "GET"
        connection.setRequestProperty("User-Agent", "InternetDoctor/3.0")
        connection.connect()
        
        val response = connection.inputStream.bufferedReader().readText()
        connection.disconnect()
        
        val json = JSONObject(response)
        val loc = json.optString("loc", "").split(",")
        return IpInfo(
            ip = json.optString("ip", ""),
            city = json.optString("city", ""),
            region = json.optString("region", ""),
            country = json.optString("country", ""),
            org = json.optString("org", ""),
            timezone = json.optString("timezone", ""),
            latitude = loc.getOrNull(0)?.toDoubleOrNull() ?: 0.0,
            longitude = loc.getOrNull(1)?.toDoubleOrNull() ?: 0.0
        )
    }
    
    fun getCachedIpInfo(): IpInfo? = cachedIpInfo
    
    fun clearCache() {
        cachedIpInfo = null
    }
}
