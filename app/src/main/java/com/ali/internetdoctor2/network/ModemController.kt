package com.ali.internetdoctor2.network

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
            val result = when (config.brand) {
                "TP-Link" -> connectTPLink(config)
                "D-Link" -> connectDLink(config)
                "Zyxel" -> connectZyxel(config)
                else -> Result.failure(Exception("برند پشتیبانی نمی‌شود"))
            }
            
            if (result.isSuccess) {
                sessionManager.clearSession()
            }
            result
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun optimizeWifi(config: ModemConfig): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (!sessionManager.isLoggedIn()) {
                return@withContext Result.failure(Exception("ابتدا باید به مودم متصل شوید"))
            }
            
            when (config.brand) {
                "TP-Link" -> optimizeTPLinkWifi(config)
                "D-Link" -> optimizeDLinkWifi(config)
                "Zyxel" -> optimizeZyxelWifi(config)
                else -> Result.failure(Exception("برند پشتیبانی نمی‌شود"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getConnectedDevices(config: ModemConfig): Result<List<ConnectedDevice>> = withContext(Dispatchers.IO) {
        try {
            if (!sessionManager.isLoggedIn()) {
                return@withContext Result.failure(Exception("ابتدا باید به مودم متصل شوید"))
            }
            
            when (config.brand) {
                "TP-Link" -> getTPLinkDevices(config)
                "D-Link" -> getDLinkDevices(config)
                "Zyxel" -> getZyxelDevices(config)
                else -> Result.failure(Exception("برند پشتیبانی نمی‌شود"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun enableMacFiltering(config: ModemConfig, allowedMac: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (!sessionManager.isLoggedIn()) {
                return@withContext Result.failure(Exception("ابتدا باید به مودم متصل شوید"))
            }
            
            when (config.brand) {
                "TP-Link" -> enableTPLinkMacFiltering(config, allowedMac)
                "D-Link" -> enableDLinkMacFiltering(config, allowedMac)
                "Zyxel" -> enableZyxelMacFiltering(config, allowedMac)
                else -> Result.failure(Exception("برند پشتیبانی نمی‌شود"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun disableMacFiltering(config: ModemConfig): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (!sessionManager.isLoggedIn()) {
                return@withContext Result.failure(Exception("ابتدا باید به مودم متصل شوید"))
            }
            
            when (config.brand) {
                "TP-Link" -> disableTPLinkMacFiltering(config)
                "D-Link" -> disableDLinkMacFiltering(config)
                "Zyxel" -> disableZyxelMacFiltering(config)
                else -> Result.failure(Exception("برند پشتیبانی نمی‌شود"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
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
            val response = if (responseCode == 200) {
                conn.inputStream.bufferedReader().readText()
            } else {
                conn.errorStream?.bufferedReader()?.readText() ?: "Response code: $responseCode"
            }

            sessionManager.extractSessionFromResponse(conn.headerFields)

            val json = JSONObject(response)
            if (json.optInt("success") == 1) {
                val stok = json.optJSONObject("data")?.optString("stok")
                sessionManager.setSession(sessionManager.getSessionCookie(), stok)
                Result.success("متصل شد به TP-Link")
            } else {
                Result.failure(Exception("نام کاربری یا رمز عبور اشتباه است"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در اتصال: ${e.message}"))
        }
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
            if (responseCode == 200) {
                Result.success("تنظیمات WiFi بهینه شد (Channel: 36, Width: 80MHz, Mode: AC)")
            } else {
                Result.failure(Exception("خطا در اعمال تنظیمات (کد: $responseCode)"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در بهینه‌سازی: ${e.message}"))
        }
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
                    devices.add(
                        ConnectedDevice(
                            macAddress = lease.optString("macaddr", ""),
                            ipAddress = lease.optString("ipaddr", ""),
                            deviceName = lease.optString("hostname", "Unknown")
                        )
                    )
                }
            }

            Result.success(devices)
        } catch (e: Exception) {
            Result.failure(Exception("خطا در دریافت دستگاه‌ها: ${e.message}"))
        }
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
            if (responseCode == 200) {
                Result.success("MAC Filtering فعال شد - فقط دستگاه شما متصل است")
            } else {
                Result.failure(Exception("خطا در فعال‌سازی (کد: $responseCode)"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در فعال‌سازی MAC Filtering: ${e.message}"))
        }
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
            if (responseCode == 200) {
                Result.success("MAC Filtering غیرفعال شد - همه دستگاه‌ها متصل شدند")
            } else {
                Result.failure(Exception("خطا در غیرفعال‌سازی (کد: $responseCode)"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در غیرفعال‌سازی: ${e.message}"))
        }
    }

    // ========== D-Link ==========

    private fun connectDLink(config: ModemConfig): Result<String> {
        return try {
            val url = URL("http://${config.ipAddress}/session.cgi")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")

            val data = "ACTION=login&USERNAME=${config.username}&PASSWORD=${config.password}"
            conn.outputStream.write(data.toByteArray())

            sessionManager.extractSessionFromResponse(conn.headerFields)

            val response = conn.inputStream.bufferedReader().readText()
            if (response.contains("SUCCESS")) {
                sessionManager.setSession(sessionManager.getSessionCookie(), null)
                Result.success("متصل شد به D-Link")
            } else {
                Result.failure(Exception("نام کاربری یا رمز عبور اشتباه است"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در اتصال: ${e.message}"))
        }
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
            if (responseCode == 200) {
                Result.success("تنظیمات WiFi بهینه شد (Channel: 36, Width: 80MHz, Mode: AC)")
            } else {
                Result.failure(Exception("خطا در اعمال تنظیمات (کد: $responseCode)"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در بهینه‌سازی: ${e.message}"))
        }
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
                    devices.add(
                        ConnectedDevice(
                            macAddress = parts[0].trim(),
                            ipAddress = parts[1].trim(),
                            deviceName = parts[2].trim()
                        )
                    )
                }
            }

            Result.success(devices)
        } catch (e: Exception) {
            Result.failure(Exception("خطا در دریافت دستگاه‌ها: ${e.message}"))
        }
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
            if (responseCode == 200) {
                Result.success("MAC Filtering فعال شد - فقط دستگاه شما متصل است")
            } else {
                Result.failure(Exception("خطا در فعال‌سازی (کد: $responseCode)"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در فعال‌سازی: ${e.message}"))
        }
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
            if (responseCode == 200) {
                Result.success("MAC Filtering غیرفعال شد - همه دستگاه‌ها متصل شدند")
            } else {
                Result.failure(Exception("خطا در غیرفعال‌سازی (کد: $responseCode)"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در غیرفعال‌سازی: ${e.message}"))
        }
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
            } else {
                Result.failure(Exception("نام کاربری یا رمز عبور اشتباه است"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در اتصال: ${e.message}"))
        }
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
            if (responseCode == 200) {
                Result.success("تنظیمات WiFi بهینه شد (Channel: 36, Width: 80MHz, Mode: AC)")
            } else {
                Result.failure(Exception("خطا در اعمال تنظیمات (کد: $responseCode)"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در بهینه‌سازی: ${e.message}"))
        }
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
                    devices.add(
                        ConnectedDevice(
                            macAddress = device.optString("mac", ""),
                            ipAddress = device.optString("ip", ""),
                            deviceName = device.optString("name", "Unknown")
                        )
                    )
                }
            }

            Result.success(devices)
        } catch (e: Exception) {
            Result.failure(Exception("خطا در دریافت دستگاه‌ها: ${e.message}"))
        }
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
            if (responseCode == 200) {
                Result.success("MAC Filtering فعال شد - فقط دستگاه شما متصل است")
            } else {
                Result.failure(Exception("خطا در فعال‌سازی (کد: $responseCode)"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در فعال‌سازی: ${e.message}"))
        }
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
            json.put("params", JSONObject().apply {
                put("enabled", false)
            })

            conn.outputStream.write(json.toString().toByteArray())

            val responseCode = conn.responseCode
            if (responseCode == 200) {
                Result.success("MAC Filtering غیرفعال شد - همه دستگاه‌ها متصل شدند")
            } else {
                Result.failure(Exception("خطا در غیرفعال‌سازی (کد: $responseCode)"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در غیرفعال‌سازی: ${e.message}"))
        }
    }
}
