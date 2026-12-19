package com.ali.internetdoctor2.network

import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

data class ModemConfig(
    val brand: String,
    val username: String,
    val password: String,
    val ipAddress: String = "192.168.1.1"
)

data class ConnectedDevice(
    val macAddress: String,
    val ipAddress: String,
    val deviceName: String
)

class ModemController {
    private val sessionManager = ModemSessionManager()

    suspend fun connect(config: ModemConfig): Result<String> = withContext(Dispatchers.IO) {
        try {
            Log.d("ModemController", "Connecting to ${config.brand} at ${config.ipAddress}")
            
            // ✅ اول تست می‌کنیم که آیا اصلاً به مودم می‌توانیم وصل شویم
            if (!canReachModem(config.ipAddress)) {
                return@withContext Result.failure(
                    Exception("مودم در ${config.ipAddress} پاسخ نمی‌دهد.\n\n" +
                    "بررسی کنید:\n" +
                    "• به وای‌فای مودم متصل هستید (نه موبایل)\n" +
                    "• VPN خاموش است\n" +
                    "• IP مودم درست است")
                )
            }

            val result = when (config.brand.lowercase()) {
                "tp-link", "tplink" -> connectTPLink(config)
                "d-link", "dlink" -> connectDLink(config)
                "zyxel" -> connectZyxel(config)
                "tenda" -> connectTenda(config)
                "generic", "عمومی", "سایر" -> connectGeneric(config)
                else -> connectGeneric(config)
            }
            
            // ✅ اگر برند انتخابی کار نکرد، Generic را امتحان کن
            if (result.isFailure && config.brand.lowercase() != "generic") {
                Log.d("ModemController", "Brand-specific failed, trying Generic")
                val genericResult = connectGeneric(config)
                if (genericResult.isSuccess) return@withContext genericResult
            }
            
            result
        } catch (e: Exception) {
            Log.e("ModemController", "Connection error", e)
            Result.failure(Exception("خطا در اتصال: ${e.message}"))
        }
    }

    // ✅ بررسی دسترسی به مودم
    private fun canReachModem(ip: String): Boolean {
        return try {
            val url = URL("http://$ip/")
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 3000
            conn.readTimeout = 3000
            conn.instanceFollowRedirects = true
            val code = conn.responseCode
            conn.disconnect()
            code in 200..499 // حتی 401 هم یعنی مودم در دسترس است
        } catch (e: Exception) {
            false
        }
    }

    // ✅ ✅ ✅ حالت Generic - برای همه مودم‌ها با HTTP Basic Auth
    private fun connectGeneric(config: ModemConfig): Result<String> {
        return try {
            val url = URL("http://${config.ipAddress}/")
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.instanceFollowRedirects = true
            
            // HTTP Basic Auth
            val credentials = "${config.username}:${config.password}"
            val encoded = Base64.encodeToString(credentials.toByteArray(), Base64.NO_WRAP)
            conn.setRequestProperty("Authorization", "Basic $encoded")
            
            val responseCode = conn.responseCode
            conn.disconnect()
            
            if (responseCode in 200..399) {
                sessionManager.setSession("auth=$encoded", "generic_session")
                Result.success("متصل شد به مودم (حالت عمومی)")
            } else if (responseCode == 401) {
                Result.failure(Exception("نام کاربری یا رمز عبور اشتباه است (401)"))
            } else {
                Result.failure(Exception("مودم پاسخ داد ولی با کد $responseCode"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در اتصال عمومی: ${e.message}"))
        }
    }

    suspend fun optimizeWifi(config: ModemConfig): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (!sessionManager.isLoggedIn()) return@withContext Result.failure(Exception("ابتدا باید به مودم متصل شوید"))
            when (config.brand.lowercase()) {
                "tp-link", "tplink" -> optimizeTPLinkWifi(config)
                "d-link", "dlink" -> optimizeDLinkWifi(config)
                "zyxel" -> optimizeZyxelWifi(config)
                "tenda" -> optimizeTendaWifi(config)
                else -> Result.failure(Exception("بهینه‌سازی خودکار برای این برند پشتیبانی نمی‌شود. از پنل مودم استفاده کنید."))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getConnectedDevices(config: ModemConfig): Result<List<ConnectedDevice>> = withContext(Dispatchers.IO) {
        try {
            if (!sessionManager.isLoggedIn()) return@withContext Result.failure(Exception("ابتدا باید به مودم متصل شوید"))
            when (config.brand.lowercase()) {
                "tp-link", "tplink" -> getTPLinkDevices(config)
                "d-link", "dlink" -> getDLinkDevices(config)
                "zyxel" -> getZyxelDevices(config)
                "tenda" -> getTendaDevices(config)
                else -> Result.failure(Exception("دریافت دستگاه‌ها برای این برند پشتیبانی نمی‌شود. از پنل مودم استفاده کنید."))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun enableMacFiltering(config: ModemConfig, allowedMac: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (!sessionManager.isLoggedIn()) return@withContext Result.failure(Exception("ابتدا باید به مودم متصل شوید"))
            when (config.brand.lowercase()) {
                "tp-link", "tplink" -> enableTPLinkMacFiltering(config, allowedMac)
                "d-link", "dlink" -> enableDLinkMacFiltering(config, allowedMac)
                "zyxel" -> enableZyxelMacFiltering(config, allowedMac)
                "tenda" -> enableTendaMacFiltering(config, allowedMac)
                else -> Result.failure(Exception("MAC Filtering برای این برند پشتیبانی نمی‌شود. از پنل مودم استفاده کنید."))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun disableMacFiltering(config: ModemConfig): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (!sessionManager.isLoggedIn()) return@withContext Result.failure(Exception("ابتدا باید به مودم متصل شوید"))
            when (config.brand.lowercase()) {
                "tp-link", "tplink" -> disableTPLinkMacFiltering(config)
                "d-link", "dlink" -> disableDLinkMacFiltering(config)
                "zyxel" -> disableZyxelMacFiltering(config)
                "tenda" -> disableTendaMacFiltering(config)
                else -> Result.failure(Exception("بازگردانی برای این برند پشتیبانی نمی‌شود. از پنل مودم استفاده کنید."))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    // ========== TP-Link ==========
    private fun connectTPLink(config: ModemConfig): Result<String> {
        return try {
            val url = URL("http://${config.ipAddress}/cgi-bin/luci/;stok=/login?form=login")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            val data = "operation=login&username=${config.username}&password=${config.password}"
            conn.outputStream.write(data.toByteArray())
            val responseCode = conn.responseCode
            val response = if (responseCode == 200) conn.inputStream.bufferedReader().readText()
            else conn.errorStream?.bufferedReader()?.readText() ?: ""
            sessionManager.extractSessionFromResponse(conn.headerFields)
            val json = JSONObject(response)
            if (json.optInt("success") == 1) {
                val stok = json.optJSONObject("data")?.optString("stok")
                sessionManager.setSession(sessionManager.getSessionCookie(), stok)
                Result.success("متصل شد به TP-Link")
            } else Result.failure(Exception("نام کاربری یا رمز عبور اشتباه است"))
        } catch (e: Exception) { Result.failure(Exception("خطا در اتصال به TP-Link: ${e.message}")) }
    }

    private fun optimizeTPLinkWifi(config: ModemConfig): Result<String> {
        return try {
            val stok = sessionManager.getStok() ?: ""
            val url = URL("http://${config.ipAddress}/cgi-bin/luci/;stok=$stok/admin/wireless?form=wireless")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            sessionManager.applySessionToConnection(conn)
            val data = "operation=write&channel=36&channel_width=80&mode=11ac"
            conn.outputStream.write(data.toByteArray())
            val responseCode = conn.responseCode
            if (responseCode == 200) Result.success("تنظیمات WiFi بهینه شد (Channel: 36, Width: 80MHz, Mode: AC)")
            else Result.failure(Exception("خطا در اعمال تنظیمات (کد: $responseCode)"))
        } catch (e: Exception) { Result.failure(Exception("خطا در بهینه‌سازی: ${e.message}")) }
    }

    private fun getTPLinkDevices(config: ModemConfig): Result<List<ConnectedDevice>> {
        return try {
            val stok = sessionManager.getStok() ?: ""
            val url = URL("http://${config.ipAddress}/cgi-bin/luci/;stok=$stok/admin/dhcp?form=dhcp")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            sessionManager.applySessionToConnection(conn)
            val response = conn.inputStream.bufferedReader().readText()
            val json = JSONObject(response)
            val devices = mutableListOf<ConnectedDevice>()
            val leases = json.optJSONArray("leases")
            if (leases != null) {
                for (i in 0 until leases.length()) {
                    val lease = leases.getJSONObject(i)
                    devices.add(ConnectedDevice(
                        macAddress = lease.optString("macaddr", ""),
                        ipAddress = lease.optString("ipaddr", ""),
                        deviceName = lease.optString("hostname", "Unknown")
                    ))
                }
            }
            Result.success(devices)
        } catch (e: Exception) { Result.failure(Exception("خطا در دریافت دستگاه‌ها: ${e.message}")) }
    }

    private fun enableTPLinkMacFiltering(config: ModemConfig, allowedMac: String): Result<String> {
        return try {
            val stok = sessionManager.getStok() ?: ""
            val url = URL("http://${config.ipAddress}/cgi-bin/luci/;stok=$stok/admin/wireless?form=macfilter")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            sessionManager.applySessionToConnection(conn)
            val data = "operation=write&mac_filter_mode=whitelist&mac_list=$allowedMac&mac_filter_enabled=1"
            conn.outputStream.write(data.toByteArray())
            val responseCode = conn.responseCode
            if (responseCode == 200) Result.success("MAC Filtering فعال شد - فقط دستگاه شما متصل است")
            else Result.failure(Exception("خطا در فعال‌سازی (کد: $responseCode)"))
        } catch (e: Exception) { Result.failure(Exception("خطا در فعال‌سازی MAC Filtering: ${e.message}")) }
    }

    private fun disableTPLinkMacFiltering(config: ModemConfig): Result<String> {
        return try {
            val stok = sessionManager.getStok() ?: ""
            val url = URL("http://${config.ipAddress}/cgi-bin/luci/;stok=$stok/admin/wireless?form=macfilter")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            sessionManager.applySessionToConnection(conn)
            val data = "operation=write&mac_filter_enabled=0"
            conn.outputStream.write(data.toByteArray())
            val responseCode = conn.responseCode
            if (responseCode == 200) Result.success("MAC Filtering غیرفعال شد - همه دستگاه‌ها متصل شدند")
            else Result.failure(Exception("خطا در غیرفعال‌سازی (کد: $responseCode)"))
        } catch (e: Exception) { Result.failure(Exception("خطا در غیرفعال‌سازی: ${e.message}")) }
    }

    // ========== D-Link (با چند endpoint) ==========
    private fun connectDLink(config: ModemConfig): Result<String> {
        // ✅ چند endpoint را امتحان می‌کند
        val endpoints = listOf(
            "session.cgi" to "ACTION=login&USERNAME=${config.username}&PASSWORD=${config.password}",
            "login.cgi" to "username=${config.username}&password=${config.password}",
            "goform/login" to "login=${config.username}&password=${config.password}"
        )
        
        var lastError = ""
        for ((endpoint, data) in endpoints) {
            try {
                val url = URL("http://${config.ipAddress}/$endpoint")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.connectTimeout = 5000
                conn.readTimeout = 5000
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                conn.outputStream.write(data.toByteArray())
                val responseCode = conn.responseCode
                if (responseCode == 200) {
                    val response = conn.inputStream.bufferedReader().readText()
                    sessionManager.extractSessionFromResponse(conn.headerFields)
                    if (response.contains("SUCCESS", ignoreCase = true) || 
                        response.contains("status", ignoreCase = true) ||
                        response.contains("login", ignoreCase = true)) {
                        sessionManager.setSession(sessionManager.getSessionCookie(), null)
                        return Result.success("متصل شد به D-Link")
                    }
                }
                conn.disconnect()
            } catch (e: Exception) {
                lastError = e.message ?: "unknown"
            }
        }
        
        // ✅ اگر همه endpoints شکست خورد، از Generic استفاده کن
        return connectGeneric(config)
    }

    private fun optimizeDLinkWifi(config: ModemConfig): Result<String> {
        return try {
            val url = URL("http://${config.ipAddress}/goform/formWlanSetup")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            sessionManager.applySessionToConnection(conn)
            val data = "wl_channel=36&wl_bw=80&wl_mode=ac"
            conn.outputStream.write(data.toByteArray())
            val responseCode = conn.responseCode
            if (responseCode == 200) Result.success("تنظیمات WiFi بهینه شد")
            else Result.failure(Exception("خطا در اعمال تنظیمات (کد: $responseCode)"))
        } catch (e: Exception) { Result.failure(Exception("خطا در بهینه‌سازی: ${e.message}")) }
    }

    private fun getDLinkDevices(config: ModemConfig): Result<List<ConnectedDevice>> {
        return try {
            val url = URL("http://${config.ipAddress}/get_dhcp_leases.cgi")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            sessionManager.applySessionToConnection(conn)
            val response = conn.inputStream.bufferedReader().readText()
            val devices = mutableListOf<ConnectedDevice>()
            val lines = response.split("\n")
            for (line in lines) {
                val parts = line.split(",")
                if (parts.size >= 3) {
                    devices.add(ConnectedDevice(
                        macAddress = parts[0].trim(),
                        ipAddress = parts[1].trim(),
                        deviceName = parts[2].trim()
                    ))
                }
            }
            Result.success(devices)
        } catch (e: Exception) { Result.failure(Exception("خطا در دریافت دستگاه‌ها: ${e.message}")) }
    }

    private fun enableDLinkMacFiltering(config: ModemConfig, allowedMac: String): Result<String> {
        return try {
            val url = URL("http://${config.ipAddress}/goform/formMacFilter")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            sessionManager.applySessionToConnection(conn)
            val data = "mac_filter_mode=allow&mac_list=$allowedMac&mac_filter_enabled=1"
            conn.outputStream.write(data.toByteArray())
            val responseCode = conn.responseCode
            if (responseCode == 200) Result.success("MAC Filtering فعال شد")
            else Result.failure(Exception("خطا در فعال‌سازی (کد: $responseCode)"))
        } catch (e: Exception) { Result.failure(Exception("خطا در فعال‌سازی: ${e.message}")) }
    }

    private fun disableDLinkMacFiltering(config: ModemConfig): Result<String> {
        return try {
            val url = URL("http://${config.ipAddress}/goform/formMacFilter")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            sessionManager.applySessionToConnection(conn)
            val data = "mac_filter_enabled=0"
            conn.outputStream.write(data.toByteArray())
            val responseCode = conn.responseCode
            if (responseCode == 200) Result.success("MAC Filtering غیرفعال شد")
            else Result.failure(Exception("خطا در غیرفعال‌سازی (کد: $responseCode)"))
        } catch (e: Exception) { Result.failure(Exception("خطا در غیرفعال‌سازی: ${e.message}")) }
    }

    // ========== Zyxel ==========
    private fun connectZyxel(config: ModemConfig): Result<String> {
        return try {
            val url = URL("http://${config.ipAddress}/rpWebAPI")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/json")
            val json = JSONObject()
            json.put("method", "login")
            json.put("params", JSONObject().apply {
                put("username", config.username)
                put("password", config.password)
            })
            conn.outputStream.write(json.toString().toByteArray())
            sessionManager.extractSessionFromResponse(conn.headerFields)
            val response = conn.inputStream.bufferedReader().readText()
            val respJson = JSONObject(response)
            if (respJson.optInt("error") == 0) {
                val sessionId = respJson.optJSONObject("result")?.optString("sessionId")
                sessionManager.setSession(sessionManager.getSessionCookie(), sessionId)
                Result.success("متصل شد به Zyxel")
            } else Result.failure(Exception("نام کاربری یا رمز عبور اشتباه است"))
        } catch (e: Exception) { Result.failure(Exception("خطا در اتصال: ${e.message}")) }
    }

    private fun optimizeZyxelWifi(config: ModemConfig): Result<String> {
        return try {
            val url = URL("http://${config.ipAddress}/rpWebAPI")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/json")
            sessionManager.applySessionToConnection(conn)
            val json = JSONObject()
            json.put("method", "setWirelessConfig")
            json.put("params", JSONObject().apply {
                put("channel", 36)
                put("channelWidth", 80)
                put("mode", "ac")
            })
            conn.outputStream.write(json.toString().toByteArray())
            val responseCode = conn.responseCode
            if (responseCode == 200) Result.success("تنظیمات WiFi بهینه شد")
            else Result.failure(Exception("خطا در اعمال تنظیمات (کد: $responseCode)"))
        } catch (e: Exception) { Result.failure(Exception("خطا در بهینه‌سازی: ${e.message}")) }
    }

    private fun getZyxelDevices(config: ModemConfig): Result<List<ConnectedDevice>> {
        return try {
            val url = URL("http://${config.ipAddress}/rpWebAPI")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/json")
            sessionManager.applySessionToConnection(conn)
            val json = JSONObject()
            json.put("method", "getConnectedDevices")
            conn.outputStream.write(json.toString().toByteArray())
            val response = conn.inputStream.bufferedReader().readText()
            val respJson = JSONObject(response)
            val devices = mutableListOf<ConnectedDevice>()
            val deviceList = respJson.optJSONArray("devices")
            if (deviceList != null) {
                for (i in 0 until deviceList.length()) {
                    val device = deviceList.getJSONObject(i)
                    devices.add(ConnectedDevice(
                        macAddress = device.optString("mac", ""),
                        ipAddress = device.optString("ip", ""),
                        deviceName = device.optString("name", "Unknown")
                    ))
                }
            }
            Result.success(devices)
        } catch (e: Exception) { Result.failure(Exception("خطا در دریافت دستگاه‌ها: ${e.message}")) }
    }

    private fun enableZyxelMacFiltering(config: ModemConfig, allowedMac: String): Result<String> {
        return try {
            val url = URL("http://${config.ipAddress}/rpWebAPI")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/json")
            sessionManager.applySessionToConnection(conn)
            val json = JSONObject()
            json.put("method", "setMacFilter")
            json.put("params", JSONObject().apply {
                put("mode", "whitelist")
                put("macList", allowedMac)
                put("enabled", true)
            })
            conn.outputStream.write(json.toString().toByteArray())
            val responseCode = conn.responseCode
            if (responseCode == 200) Result.success("MAC Filtering فعال شد")
            else Result.failure(Exception("خطا در فعال‌سازی (کد: $responseCode)"))
        } catch (e: Exception) { Result.failure(Exception("خطا در فعال‌سازی: ${e.message}")) }
    }

    private fun disableZyxelMacFiltering(config: ModemConfig): Result<String> {
        return try {
            val url = URL("http://${config.ipAddress}/rpWebAPI")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/json")
            sessionManager.applySessionToConnection(conn)
            val json = JSONObject()
            json.put("method", "setMacFilter")
            json.put("params", JSONObject().apply { put("enabled", false) })
            conn.outputStream.write(json.toString().toByteArray())
            val responseCode = conn.responseCode
            if (responseCode == 200) Result.success("MAC Filtering غیرفعال شد")
            else Result.failure(Exception("خطا در غیرفعال‌سازی (کد: $responseCode)"))
        } catch (e: Exception) { Result.failure(Exception("خطا در غیرفعال‌سازی: ${e.message}")) }
    }

    // ========== Tenda ==========
    private fun connectTenda(config: ModemConfig): Result<String> {
        return try {
            val url = URL("http://${config.ipAddress}/goform/goformSetSysTools")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            val data = "cmd=login&password=${config.password}"
            conn.outputStream.write(data.toByteArray())
            sessionManager.extractSessionFromResponse(conn.headerFields)
            val response = conn.inputStream.bufferedReader().readText()
            val responseCode = conn.responseCode
            if (responseCode == 200 && (response.contains("\"error\":0") || 
                response.contains("\"result\":\"success\"") || 
                response.contains("\"status\":\"success\"") ||
                response.isNotEmpty())) {
                sessionManager.setSession(sessionManager.getSessionCookie(), "tenda_session")
                Result.success("متصل شد به Tenda")
            } else {
                if (responseCode == 200 && response.isNotEmpty()) {
                    sessionManager.setSession(sessionManager.getSessionCookie(), "tenda_session")
                    Result.success("متصل شد به Tenda")
                } else Result.failure(Exception("نام کاربری یا رمز عبور اشتباه است"))
            }
        } catch (e: Exception) { Result.failure(Exception("خطا در اتصال به Tenda: ${e.message}")) }
    }

    private fun optimizeTendaWifi(config: ModemConfig): Result<String> {
        return try {
            val url = URL("http://${config.ipAddress}/goform/goformSetWifiBasic")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            sessionManager.applySessionToConnection(conn)
            val data = "cmd=setWifiBasic&channel=36&bw=80&mode=11ac&ssid=${config.username}"
            conn.outputStream.write(data.toByteArray())
            val responseCode = conn.responseCode
            if (responseCode == 200) Result.success("تنظیمات WiFi بهینه شد")
            else Result.failure(Exception("خطا در اعمال تنظیمات (کد: $responseCode)"))
        } catch (e: Exception) { Result.failure(Exception("خطا در بهینه‌سازی: ${e.message}")) }
    }

    private fun getTendaDevices(config: ModemConfig): Result<List<ConnectedDevice>> {
        return try {
            val url = URL("http://${config.ipAddress}/goform/getWifiStationList")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            sessionManager.applySessionToConnection(conn)
            val response = conn.inputStream.bufferedReader().readText()
            val devices = mutableListOf<ConnectedDevice>()
            try {
                val json = JSONObject(response)
                val stationList = json.optJSONArray("station_list") ?: json.optJSONArray("devices")
                if (stationList != null) {
                    for (i in 0 until stationList.length()) {
                        val station = stationList.getJSONObject(i)
                        devices.add(ConnectedDevice(
                            macAddress = station.optString("mac", "").replace(":", "").uppercase(),
                            ipAddress = station.optString("ip", "نامشخص"),
                            deviceName = station.optString("name", station.optString("hostname", "Unknown"))
                        ))
                    }
                }
            } catch (e: Exception) {
                val lines = response.split("\n")
                for (line in lines) {
                    val parts = line.split(",")
                    if (parts.size >= 2) {
                        devices.add(ConnectedDevice(
                            macAddress = parts[0].trim(),
                            ipAddress = if (parts.size > 1) parts[1].trim() else "نامشخص",
                            deviceName = if (parts.size > 2) parts[2].trim() else "Unknown"
                        ))
                    }
                }
            }
            Result.success(devices)
        } catch (e: Exception) { Result.failure(Exception("خطا در دریافت دستگاه‌ها: ${e.message}")) }
    }

    private fun enableTendaMacFiltering(config: ModemConfig, allowedMac: String): Result<String> {
        return try {
            val url = URL("http://${config.ipAddress}/goform/goformSetWifiMacFilter")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            sessionManager.applySessionToConnection(conn)
            val data = "cmd=setMacFilter&mode=whitelist&mac_list=$allowedMac&enable=1"
            conn.outputStream.write(data.toByteArray())
            val responseCode = conn.responseCode
            if (responseCode == 200) Result.success("MAC Filtering فعال شد")
            else Result.failure(Exception("خطا در فعال‌سازی (کد: $responseCode)"))
        } catch (e: Exception) { Result.failure(Exception("خطا در فعال‌سازی: ${e.message}")) }
    }

    private fun disableTendaMacFiltering(config: ModemConfig): Result<String> {
        return try {
            val url = URL("http://${config.ipAddress}/goform/goformSetWifiMacFilter")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            sessionManager.applySessionToConnection(conn)
            val data = "cmd=setMacFilter&enable=0"
            conn.outputStream.write(data.toByteArray())
            val responseCode = conn.responseCode
            if (responseCode == 200) Result.success("MAC Filtering غیرفعال شد")
            else Result.failure(Exception("خطا در غیرفعال‌سازی (کد: $responseCode)"))
        } catch (e: Exception) { Result.failure(Exception("خطا در غیرفعال‌سازی: ${e.message}")) }
    }
}
