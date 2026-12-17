package com.ali.internetdoctor2.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class ModemDetector {

    suspend fun detectBrand(ipAddress: String = "192.168.1.1"): String = withContext(Dispatchers.IO) {
        try {
            if (testEndpoint("http://$ipAddress/cgi-bin/luci")) {
                return@withContext "TP-Link"
            }
            if (testEndpoint("http://$ipAddress/session.cgi")) {
                return@withContext "D-Link"
            }
            if (testEndpoint("http://$ipAddress/rpWebAPI")) {
                return@withContext "Zyxel"
            }
            "Unknown"
        } catch (e: Exception) {
            "Unknown"
        }
    }

    private fun testEndpoint(urlString: String): Boolean {
        return try {
            val url = URL(urlString)
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 2000
            conn.readTimeout = 2000
            val responseCode = conn.responseCode
            conn.disconnect()
            responseCode in 200..399
        } catch (e: Exception) {
            false
        }
    }
}
