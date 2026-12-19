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

    // ✅ تبدیل دامنه به IP (برای tendawifi.com)
    private fun resolveHost(host: String): String {
        return when {
            host.contains("tendawifi") -> "192.168.1.1"
            host.contains("tplinkwifi") -> "192.168.1.1"
            host.contains("modem") -> "192.168.1.1"
            else -> host
        }
    }

    // ✅ حدس برند از روی host
    private fun guessBrandFromHost(host: String): String {
        return when {
            host.contains("tenda") -> "Tenda"
            host.contains("tplink") || host.contains("tp-link") -> "TP-Link"
            host.contains("zyxel") -> "Zyxel"
            host.contains("huawei") -> "Huawei"
            else -> ""
        }
    }

    suspend fun connect(config: ModemConfig): Result<String> = withContext(Dispatchers.IO) {
        try {
            val host = resolveHost(config.ipAddress)
            Log.d("ModemController", "Connecting to ${config.brand} at $host")

            if (!canReachModem(host)) {
                return@withContext Result.failure(
                    Exception("مودم در $host پاسخ نمی‌دهد.\n\n" +
                    "💡 راه‌حل‌ها:\n" +
                    "• IP را دستی وارد کنید: 192.168.1.1 یا 192.168.0.1\n" +
                    "• به وای‌فای مودم متصل شوید\n" +
                    "• VPN را خاموش کنید")
                )
            }

            // ✅ اگر برند خالی است، از host حدس بزن
            val effectiveBrand = if (config.brand.isBlank()) guessBrandFromHost(config.ipAddress) else config.brand

            val result = when (effectiveBrand.lowercase().trim()) {
                "tp-link", "tplink" -> connectTPLink(config.copy(ipAddress = host))
                "d-link", "dlink" -> connectDLink2730(config.copy(ipAddress = host))
                "zyxel" -> connectZyxel(config.copy(ipAddress = host))
                "tenda" -> connectTenda(config.copy(ipAddress = host))
                "huawei" -> connectHuawei(config.copy(ipAddress = host))
                else -> connectGeneric(config.copy(ipAddress = host))
            }

            if (result.isFailure) {
                val genericResult = connectGeneric(config.copy(ipAddress = host))
                if (genericResult.isSuccess) return@withContext genericResult
            }
            result
        } catch (e: Exception) {
            Result.failure(Exception("خطا در اتصال: ${e.message}"))
        }
    }

    private fun canReachModem(ip: String): Boolean {
        return try {
            val conn = URL("http://$ip/").openConnection() as HttpURLConnection
            conn.connectTimeout = 3000
            conn.readTimeout = 3000
            conn.instanceFollowRedirects = true
            val code = conn.responseCode
            conn.disconnect()
            code in 200..499
        } catch (e: Exception) {
            false
        }
    }

    private fun connectGeneric(config: ModemConfig): Result<String> {
        return try {
            val conn = URL("http://${config.ipAddress}/").openConnection() as HttpURLConnection
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.instanceFollowRedirects = true
            val credentials = "${config.username}:${config.password}"
            val encoded = Base64.encodeToString(credentials.toByteArray(), Base64.NO_WRAP)
            conn.setRequestProperty("Authorization", "Basic $encoded")
            val code = conn.responseCode
            conn.disconnect()
            if (code in 200..399) {
                sessionManager.setSession("auth=$encoded", "generic_session")
                Result.success("متصل شد به مودم (HTTP Basic Auth) ✅")
            } else if (code == 401) {
                Result.failure(Exception("رمز عبور اشتباه است (401)\n💡 رمز را از پشت مودم چک کنید"))
            } else {
                Result.failure(Exception("مودم با کد $code پاسخ داد"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در اتصال: ${e.message}"))
        }
    }

    private fun connectDLink2730(config: ModemConfig): Result<String> {
        val endpoints = listOf(
            Pair("session.cgi", "ACTION=login&USERNAME=${config.username}&PASSWORD=${config.password}"),
            Pair("login.cgi", "username=${config.username}&password=${config.password}"),
            Pair("goform/login", "login=${config.username}&password=${config.password}")
        )
        for ((endpoint, data) in endpoints) {
            try {
                val conn = URL("http://${config.ipAddress}/$endpoint").openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.connectTimeout = 4000
                conn.readTimeout = 4000
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                conn.outputStream.write(data.toByteArray())
                val code = conn.responseCode
                if (code == 200) {
                    sessionManager.extractSessionFromResponse(conn.headerFields)
                    sessionManager.setSession(sessionManager.getSessionCookie(), null)
                    return Result.success("متصل شد به D-Link ✅")
                }
                conn.disconnect()
            } catch (e: Exception) { }
        }
        return connectGeneric(config)
    }

    private fun connectHuawei(config: ModemConfig): Result<String> {
        return try {
            val conn = URL("http://${config.ipAddress}/api/user/login").openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            conn.outputStream.write("User=admin&Password=${config.password}&LoginType=0".toByteArray())
            sessionManager.extractSessionFromResponse(conn.headerFields)
            val code = conn.responseCode
            if (code == 200) {
                sessionManager.setSession(sessionManager.getSessionCookie(), "huawei")
                Result.success("متصل شد به Huawei")
            } else connectGeneric(config)
        } catch (e: Exception) { connectGeneric(config) }
    }

    suspend fun getConnectedDevices(config: ModemConfig): Result<List<ConnectedDevice>> = withContext(Dispatchers.IO) {
        try {
            if (!sessionManager.isLoggedIn()) return@withContext Result.failure(Exception("ابتدا متصل شوید"))
            val host = resolveHost(config.ipAddress)
            when (config.brand.lowercase().trim()) {
                "tp-link", "tplink" -> getTPLinkDevices(config.copy(ipAddress = host))
                "d-link", "dlink" -> getDLinkDevices(config.copy(ipAddress = host))
                "zyxel" -> getZyxelDevices(config.copy(ipAddress = host))
                "tenda" -> getTendaDevices(config.copy(ipAddress = host))
                else -> getDLinkDevices(config.copy(ipAddress = host))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun enableMacFiltering(config: ModemConfig, allowedMac: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (!sessionManager.isLoggedIn()) return@withContext Result.failure(Exception("ابتدا متصل شوید"))
            val host = resolveHost(config.ipAddress)
            when (config.brand.lowercase().trim()) {
                "tp-link", "tplink" -> enableTPLinkMacFiltering(config.copy(ipAddress = host), allowedMac)
                "d-link", "dlink" -> enableDLinkMacFiltering(config.copy(ipAddress = host), allowedMac)
                "zyxel" -> enableZyxelMacFiltering(config.copy(ipAddress = host), allowedMac)
                "tenda" -> enableTendaMacFiltering(config.copy(ipAddress = host), allowedMac)
                else -> enableDLinkMacFiltering(config.copy(ipAddress = host), allowedMac)
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun disableMacFiltering(config: ModemConfig): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (!sessionManager.isLoggedIn()) return@withContext Result.failure(Exception("ابتدا متصل شوید"))
            val host = resolveHost(config.ipAddress)
            when (config.brand.lowercase().trim()) {
                "tp-link", "tplink" -> disableTPLinkMacFiltering(config.copy(ipAddress = host))
                "d-link", "dlink" -> disableDLinkMacFiltering(config.copy(ipAddress = host))
                "zyxel" -> disableZyxelMacFiltering(config.copy(ipAddress = host))
                "tenda" -> disableTendaMacFiltering(config.copy(ipAddress = host))
                else -> disableDLinkMacFiltering(config.copy(ipAddress = host))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun optimizeWifi(config: ModemConfig): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (!sessionManager.isLoggedIn()) return@withContext Result.failure(Exception("ابتدا متصل شوید"))
            val host = resolveHost(config.ipAddress)
            when (config.brand.lowercase().trim()) {
                "tp-link", "tplink" -> optimizeTPLinkWifi(config.copy(ipAddress = host))
                "d-link", "dlink" -> optimizeDLinkWifi(config.copy(ipAddress = host))
                else -> Result.failure(Exception("بهینه‌سازی خودکار برای این برند پشتیبانی نمی‌شود.\n💡 از پنل مودم استفاده کنید."))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    // ========== TP-Link ==========
    private fun connectTPLink(config: ModemConfig): Result<String> {
        return try {
            val conn = URL("http://${config.ipAddress}/cgi-bin/luci/;stok=/login?form=login").openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            conn.outputStream.write("operation=login&username=${config.username}&password=${config.password}".toByteArray())
            val code = conn.responseCode
            val response = if (code == 200) conn.inputStream.bufferedReader().readText() else ""
            sessionManager.extractSessionFromResponse(conn.headerFields)
            val json = JSONObject(response)
            if (json.optInt("success") == 1) {
                sessionManager.setSession(sessionManager.getSessionCookie(), json.optJSONObject("data")?.optString("stok"))
                Result.success("متصل شد به TP-Link")
            } else Result.failure(Exception("رمز اشتباه است"))
        } catch (e: Exception) { Result.failure(Exception("خطا: ${e.message}")) }
    }

    private fun optimizeTPLinkWifi(config: ModemConfig): Result<String> {
        return try {
            val stok = sessionManager.getStok() ?: ""
            val conn = URL("http://${config.ipAddress}/cgi-bin/luci/;stok=$stok/admin/wireless?form=wireless").openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            sessionManager.applySessionToConnection(conn)
            conn.outputStream.write("operation=write&channel=36&channel_width=80&mode=11ac".toByteArray())
            if (conn.responseCode == 200) Result.success("تنظیمات WiFi بهینه شد")
            else Result.failure(Exception("خطا"))
        } catch (e: Exception) { Result.failure(Exception("خطا: ${e.message}")) }
    }

    private fun getTPLinkDevices(config: ModemConfig): Result<List<ConnectedDevice>> {
        return try {
            val stok = sessionManager.getStok() ?: ""
            val conn = URL("http://${config.ipAddress}/cgi-bin/luci/;stok=$stok/admin/dhcp?form=dhcp").openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            sessionManager.applySessionToConnection(conn)
            val json = JSONObject(conn.inputStream.bufferedReader().readText())
            val devices = mutableListOf<ConnectedDevice>()
            val leases = json.optJSONArray("leases")
            if (leases != null) for (i in 0 until leases.length()) {
                val l = leases.getJSONObject(i)
                devices.add(ConnectedDevice(l.optString("macaddr", ""), l.optString("ipaddr", ""), l.optString("hostname", "Unknown")))
            }
            Result.success(devices)
        } catch (e: Exception) { Result.failure(Exception("خطا: ${e.message}")) }
    }

    private fun enableTPLinkMacFiltering(config: ModemConfig, mac: String): Result<String> {
        return try {
            val stok = sessionManager.getStok() ?: ""
            val conn = URL("http://${config.ipAddress}/cgi-bin/luci/;stok=$stok/admin/wireless?form=macfilter").openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            sessionManager.applySessionToConnection(conn)
            conn.outputStream.write("operation=write&mac_filter_mode=whitelist&mac_list=$mac&mac_filter_enabled=1".toByteArray())
            if (conn.responseCode == 200) Result.success("MAC Filtering فعال شد")
            else Result.failure(Exception("خطا"))
        } catch (e: Exception) { Result.failure(Exception("خطا: ${e.message}")) }
    }

    private fun disableTPLinkMacFiltering(config: ModemConfig): Result<String> {
        return try {
            val stok = sessionManager.getStok() ?: ""
            val conn = URL("http://${config.ipAddress}/cgi-bin/luci/;stok=$stok/admin/wireless?form=macfilter").openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            sessionManager.applySessionToConnection(conn)
            conn.outputStream.write("operation=write&mac_filter_enabled=0".toByteArray())
            if (conn.responseCode == 200) Result.success("MAC Filtering غیرفعال شد")
            else Result.failure(Exception("خطا"))
        } catch (e: Exception) { Result.failure(Exception("خطا: ${e.message}")) }
    }

    // ========== D-Link ==========
    private fun optimizeDLinkWifi(config: ModemConfig): Result<String> {
        return try {
            val conn = URL("http://${config.ipAddress}/goform/formWlanSetup").openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            sessionManager.applySessionToConnection(conn)
            conn.outputStream.write("wl_channel=36&wl_bw=80&wl_mode=ac".toByteArray())
            if (conn.responseCode == 200) Result.success("تنظیمات WiFi بهینه شد")
            else Result.failure(Exception("خطا"))
        } catch (e: Exception) { Result.failure(Exception("خطا: ${e.message}")) }
    }

    private fun getDLinkDevices(config: ModemConfig): Result<List<ConnectedDevice>> {
        val endpoints = listOf("get_dhcp_leases.cgi", "goform/getDHCPLeases", "statusDevice.html")
        for (endpoint in endpoints) {
            try {
                val conn = URL("http://${config.ipAddress}/$endpoint").openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.connectTimeout = 4000
                conn.readTimeout = 4000
                sessionManager.applySessionToConnection(conn)
                val response = conn.inputStream.bufferedReader().readText()
                conn.disconnect()
                val devices = parseDeviceList(response)
                if (devices.isNotEmpty()) return Result.success(devices)
            } catch (e: Exception) { }
        }
        return Result.failure(Exception("خطا در دریافت دستگاه‌ها - از پنل مودم استفاده کنید"))
    }

    // ✅ پارسر هوشمند لیست دستگاه‌ها
    private fun parseDeviceList(response: String): List<ConnectedDevice> {
        val devices = mutableListOf<ConnectedDevice>()
        val macRegex = Regex("([0-9A-Fa-f]{2}[:-]){5}[0-9A-Fa-f]{2}")
        val ipRegex = Regex("\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}")
        
        val lines = response.split("\n", "<tr>", "<br>")
        for (line in lines) {
            val macs = macRegex.findAll(line).map { it.value }.toList()
            val ips = ipRegex.findAll(line).map { it.value }.toList()
            if (macs.isNotEmpty() && ips.isNotEmpty()) {
                val validIp = ips.firstOrNull { it.startsWith("192.168.") || it.startsWith("10.") }
                if (validIp != null) {
                    devices.add(ConnectedDevice(macs[0].uppercase(), validIp, "دستگاه ${devices.size + 1}"))
                }
            }
        }
        return devices.distinctBy { it.macAddress }
    }

    private fun enableDLinkMacFiltering(config: ModemConfig, mac: String): Result<String> {
        val endpoints = listOf(
            Pair("goform/formMacFilter", "mac_filter_mode=allow&mac_list=$mac&mac_filter_enabled=1"),
            Pair("goform/setMacFilter", "mode=whitelist&mac=$mac&enable=1")
        )
        for ((endpoint, data) in endpoints) {
            try {
                val conn = URL("http://${config.ipAddress}/$endpoint").openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.connectTimeout = 5000
                conn.readTimeout = 5000
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                sessionManager.applySessionToConnection(conn)
                conn.outputStream.write(data.toByteArray())
                if (conn.responseCode == 200) return Result.success("MAC Filtering فعال شد")
                conn.disconnect()
            } catch (e: Exception) { }
        }
        return Result.failure(Exception("خطا در فعال‌سازی - از پنل مودم استفاده کنید"))
    }

    private fun disableDLinkMacFiltering(config: ModemConfig): Result<String> {
        val endpoints = listOf(
            Pair("goform/formMacFilter", "mac_filter_enabled=0"),
            Pair("goform/setMacFilter", "enable=0")
        )
        for ((endpoint, data) in endpoints) {
            try {
                val conn = URL("http://${config.ipAddress}/$endpoint").openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.connectTimeout = 5000
                conn.readTimeout = 5000
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                sessionManager.applySessionToConnection(conn)
                conn.outputStream.write(data.toByteArray())
                if (conn.responseCode == 200) return Result.success("MAC Filtering غیرفعال شد")
                conn.disconnect()
            } catch (e: Exception) { }
        }
        return Result.failure(Exception("خطا در غیرفعال‌سازی - از پنل مودم استفاده کنید"))
    }

    // ========== Zyxel ==========
    private fun connectZyxel(config: ModemConfig): Result<String> {
        return try {
            val conn = URL("http://${config.ipAddress}/rpWebAPI").openConnection() as HttpURLConnection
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
            val respJson = JSONObject(conn.inputStream.bufferedReader().readText())
            if (respJson.optInt("error") == 0) {
                sessionManager.setSession(sessionManager.getSessionCookie(), respJson.optJSONObject("result")?.optString("sessionId"))
                Result.success("متصل شد به Zyxel")
            } else Result.failure(Exception("رمز اشتباه است"))
        } catch (e: Exception) { Result.failure(Exception("خطا: ${e.message}")) }
    }

    private fun getZyxelDevices(config: ModemConfig): Result<List<ConnectedDevice>> {
        return try {
            val conn = URL("http://${config.ipAddress}/rpWebAPI").openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/json")
            sessionManager.applySessionToConnection(conn)
            conn.outputStream.write(JSONObject().put("method", "getConnectedDevices").toString().toByteArray())
            val respJson = JSONObject(conn.inputStream.bufferedReader().readText())
            val devices = mutableListOf<ConnectedDevice>()
            val list = respJson.optJSONArray("devices")
            if (list != null) for (i in 0 until list.length()) {
                val d = list.getJSONObject(i)
                devices.add(ConnectedDevice(d.optString("mac", ""), d.optString("ip", ""), d.optString("name", "Unknown")))
            }
            Result.success(devices)
        } catch (e: Exception) { Result.failure(Exception("خطا: ${e.message}")) }
    }

    private fun enableZyxelMacFiltering(config: ModemConfig, mac: String): Result<String> {
        return try {
            val conn = URL("http://${config.ipAddress}/rpWebAPI").openConnection() as HttpURLConnection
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
                put("macList", mac)
                put("enabled", true)
            })
            conn.outputStream.write(json.toString().toByteArray())
            if (conn.responseCode == 200) Result.success("MAC Filtering فعال شد")
            else Result.failure(Exception("خطا"))
        } catch (e: Exception) { Result.failure(Exception("خطا: ${e.message}")) }
    }

    private fun disableZyxelMacFiltering(config: ModemConfig): Result<String> {
        return try {
            val conn = URL("http://${config.ipAddress}/rpWebAPI").openConnection() as HttpURLConnection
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
            if (conn.responseCode == 200) Result.success("MAC Filtering غیرفعال شد")
            else Result.failure(Exception("خطا"))
        } catch (e: Exception) { Result.failure(Exception("خطا: ${e.message}")) }
    }

    // ========== Tenda ==========
    private fun connectTenda(config: ModemConfig): Result<String> {
        return try {
            val conn = URL("http://${config.ipAddress}/goform/goformSetSysTools").openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            conn.outputStream.write("cmd=login&password=${config.password}".toByteArray())
            sessionManager.extractSessionFromResponse(conn.headerFields)
            if (conn.responseCode == 200) {
                sessionManager.setSession(sessionManager.getSessionCookie(), "tenda_session")
                Result.success("متصل شد به Tenda")
            } else Result.failure(Exception("رمز اشتباه است"))
        } catch (e: Exception) { Result.failure(Exception("خطا: ${e.message}")) }
    }

    private fun getTendaDevices(config: ModemConfig): Result<List<ConnectedDevice>> {
        return try {
            val conn = URL("http://${config.ipAddress}/goform/getWifiStationList").openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            sessionManager.applySessionToConnection(conn)
            val response = conn.inputStream.bufferedReader().readText()
            Result.success(parseDeviceList(response))
        } catch (e: Exception) { Result.failure(Exception("خطا: ${e.message}")) }
    }

    private fun enableTendaMacFiltering(config: ModemConfig, mac: String): Result<String> {
        return try {
            val conn = URL("http://${config.ipAddress}/goform/goformSetWifiMacFilter").openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            sessionManager.applySessionToConnection(conn)
            conn.outputStream.write("cmd=setMacFilter&mode=whitelist&mac_list=$mac&enable=1".toByteArray())
            if (conn.responseCode == 200) Result.success("MAC Filtering فعال شد")
            else Result.failure(Exception("خطا"))
        } catch (e: Exception) { Result.failure(Exception("خطا: ${e.message}")) }
    }

    private fun disableTendaMacFiltering(config: ModemConfig): Result<String> {
        return try {
            val conn = URL("http://${config.ipAddress}/goform/goformSetWifiMacFilter").openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            sessionManager.applySessionToConnection(conn)
            conn.outputStream.write("cmd=setMacFilter&enable=0".toByteArray())
            if (conn.responseCode == 200) Result.success("MAC Filtering غیرفعال شد")
            else Result.failure(Exception("خطا"))
        } catch (e: Exception) { Result.failure(Exception("خطا: ${e.message}")) }
    }
}
