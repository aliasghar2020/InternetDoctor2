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
     * ✅ ✅ ✅ دریافت IP با پشتیبانی کامل IPv6 و IPv4
     */
    suspend fun getIpInfo(): IpInfo = withContext(Dispatchers.IO) {
        // ✅ سرورهای IPv6-compatible به ترتیب اولویت
        val urls = listOf(
            // IPv6 و IPv4
            "https://api64.ipify.org?format=json",
            "https://api.ipify.org?format=json",
            // IPv6-only
            "https://api6.ipify.org?format=json",
            // سرویس‌های کامل با اطلاعات ISP
            "https://ipinfo.io/json",
            "https://ipapi.co/json/",
            "https://api.my-ip.io/v2/ip.json",
            "https://ip-api.com/json/?fields=status,message,country,regionName,city,lat,lon,isp,org,query"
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
                Log.d("IpInfoManager", "Trying: $url")
                val conn = URL(url).openConnection() as HttpURLConnection
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                conn.setRequestProperty("User-Agent", "Mozilla/5.0")
                conn.setRequestProperty("Accept", "application/json")
                
                val response = conn.inputStream.bufferedReader().readText()
                conn.disconnect()

                Log.d("IpInfoManager", "Response: $response")

                when {
                    url.contains("ipify") -> {
                        val json = JSONObject(response)
                        ip = json.optString("ip", ip)
                        Log.d("IpInfoManager", "Got IP: $ip")
                    }
                    url.contains("ipinfo") -> {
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
                        Log.d("IpInfoManager", "ipinfo: ip=$ip, city=$city, country=$country")
                    }
                    url.contains("ipapi.co") -> {
                        val json = JSONObject(response)
                        ip = json.optString("ip", ip)
                        isp = json.optString("org", isp)
                        city = json.optString("city", city)
                        country = json.optString("country_name", country)
                        org = json.optString("org", org)
                        lat = json.optDouble("latitude", 0.0)
                        lng = json.optDouble("longitude", 0.0)
                    }
                    url.contains("my-ip") -> {
                        val json = JSONObject(response)
                        ip = json.optString("ip", ip)
                        val ipObj = json.optJSONObject("ip")
                        if (ipObj != null) {
                            ip = ipObj.optString("address", ip)
                            isp = ipObj.optString("isp", isp)
                            city = ipObj.optString("city", city)
                            country = ipObj.optString("country", country)
                        }
                    }
                    url.contains("ip-api.com") -> {
                        val json = JSONObject(response)
                        if (json.optString("status") == "success") {
                            ip = json.optString("query", ip)
                            isp = json.optString("isp", isp)
                            city = json.optString("city", city)
                            country = json.optString("country", country)
                            org = json.optString("org", org)
                            lat = json.optDouble("lat", 0.0)
                            lng = json.optDouble("lon", 0.0)
                        }
                    }
                }

                // ✅ اگر IP گرفتیم، ادامه بده برای گرفتن اطلاعات بیشتر
                if (ip != "نامشخص") {
                    // اگر اطلاعات ISP هنوز نامشخص است، سرویس بعدی را امتحان کن
                    if (isp != "نامشخص" && city != "نامشخص") {
                        break
                    }
                }
            } catch (e: Exception) {
                Log.d("IpInfoManager", "Failed: ${e.message}")
                continue
            }
        }

        // ✅ اگر هنوز اطلاعات ناقص است، از سرویس‌های تکمیلی استفاده کن
        if (isp == "نامشخص" || city == "نامشخص") {
            try {
                val conn = URL("https://ipinfo.io/$ip/json").openConnection() as HttpURLConnection
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                val response = conn.inputStream.bufferedReader().readText()
                conn.disconnect()
                val json = JSONObject(response)
                if (isp == "نامشخص") isp = json.optString("org", "نامشخص")
                if (city == "نامشخص") city = json.optString("city", "نامشخص")
                if (country == "نامشخص") country = json.optString("country", "نامشخص")
                val loc = json.optString("loc", "")
                if (loc.contains(",")) {
                    val parts = loc.split(",")
                    lat = parts[0].toDoubleOrNull() ?: 0.0
                    lng = parts[1].toDoubleOrNull() ?: 0.0
                }
            } catch (e: Exception) {
                Log.d("IpInfoManager", "Fallback failed: ${e.message}")
            }
        }

        // ✅ ذخیره در SharedPreferences
        saveIpInfo(ip, isp, city, country, org, lat, lng)

        Log.d("IpInfoManager", "Final: ip=$ip, isp=$isp, city=$city, country=$country")

        IpInfo(ip, isp, city, country, org, lat, lng)
    }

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
