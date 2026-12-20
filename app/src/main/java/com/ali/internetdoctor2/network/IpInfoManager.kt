package com.ali.internetdoctor2.network

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class IpInfo(
    val ip: String,
    val isp: String,
    val city: String,
    val country: String,
    val org: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long = System.currentTimeMillis()
)

class IpInfoManager(private val context: Context) {

    companion object {
        private const val PREFS_NAME = "ip_info_prefs"
        private const val KEY_LAST_IP = "last_ip"
        private const val KEY_LAST_ISP = "last_isp"
        private const val KEY_LAST_CITY = "last_city"
        private const val KEY_LAST_COUNTRY = "last_country"
        private const val KEY_LAST_ORG = "last_org"
        private const val KEY_LAST_LAT = "last_lat"
        private const val KEY_LAST_LNG = "last_lng"
        private const val KEY_LAST_TIMESTAMP = "last_timestamp"
    }

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * ✅ دریافت IP از چند سرور با fallback
     */
    suspend fun getIpInfo(): IpInfo = withContext(Dispatchers.IO) {
        val urls = listOf(
            "https://ipinfo.io/json",
            "https://api.ipify.org?format=json",
            "https://httpbin.org/ip",
            "https://api.my-ip.io/v2/ip.json"
        )

        var ip = "نامشخص"
        var isp = "نامشخص"
        var city = "نامشخص"
        var country = "نامشخص"
        var org = ""
        var lat = 0.0
        var lng = 0.0

        for (url in urls) {
            try {
                val conn = URL(url).openConnection() as HttpURLConnection
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                val response = conn.inputStream.bufferedReader().readText()
                conn.disconnect()

                if (url.contains("ipinfo")) {
                    val json = JSONObject(response)
                    ip = json.optString("ip", ip)
                    isp = json.optString("org", isp)
                    city = json.optString("city", city)
                    country = json.optString("country", country)
                    org = json.optString("org", org)
                    val loc = json.optString("loc", "")
                    if (loc.contains(",")) {
                        val parts = loc.split(",")
                        lat = parts[0].toDoubleOrNull() ?: 0.0
                        lng = parts[1].toDoubleOrNull() ?: 0.0
                    }
                } else if (url.contains("ipify") || url.contains("httpbin")) {
                    val json = JSONObject(response)
                    ip = json.optString("ip", json.optString("origin", ip))
                } else if (url.contains("my-ip")) {
                    val json = JSONObject(response)
                    ip = json.optString("ip", ip)
                }

                if (ip != "نامشخص") break
            } catch (e: Exception) {
                Log.d("IpInfoManager", "Failed to get IP from $url: ${e.message}")
                continue
            }
        }

        // ✅ ذخیره در SharedPreferences
        saveIpInfo(ip, isp, city, country, org, lat, lng)

        IpInfo(ip, isp, city, country, org, lat, lng)
    }

    /**
     * ✅ دریافت IP از cache (سریع)
     */
    fun getCachedIpInfo(): IpInfo? {
        val ip = prefs.getString(KEY_LAST_IP, null) ?: return null
        return IpInfo(
            ip = ip,
            isp = prefs.getString(KEY_LAST_ISP, "نامشخص") ?: "نامشخص",
            city = prefs.getString(KEY_LAST_CITY, "نامشخص") ?: "نامشخص",
            country = prefs.getString(KEY_LAST_COUNTRY, "نامشخص") ?: "نامشخص",
            org = prefs.getString(KEY_LAST_ORG, "") ?: "",
            latitude = prefs.getFloat(KEY_LAST_LAT, 0f).toDouble(),
            longitude = prefs.getFloat(KEY_LAST_LNG, 0f).toDouble(),
            timestamp = prefs.getLong(KEY_LAST_TIMESTAMP, 0)
        )
    }

    /**
     * ✅ بررسی تغییر IP
     */
    fun hasIpChanged(newIp: String): Boolean {
        val lastIp = prefs.getString(KEY_LAST_IP, null)
        return lastIp != null && lastIp != newIp
    }

    private fun saveIpInfo(ip: String, isp: String, city: String, country: String, org: String, lat: Double, lng: Double) {
        prefs.edit()
            .putString(KEY_LAST_IP, ip)
            .putString(KEY_LAST_ISP, isp)
            .putString(KEY_LAST_CITY, city)
            .putString(KEY_LAST_COUNTRY, country)
            .putString(KEY_LAST_ORG, org)
            .putFloat(KEY_LAST_LAT, lat.toFloat())
            .putFloat(KEY_LAST_LNG, lng.toFloat())
            .putLong(KEY_LAST_TIMESTAMP, System.currentTimeMillis())
            .apply()
    }

    fun clearCache() {
        prefs.edit().clear().apply()
    }
}
