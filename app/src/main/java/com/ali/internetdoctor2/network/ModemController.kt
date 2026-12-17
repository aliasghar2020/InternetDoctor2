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

    // ✅ اتصال به مودم
    suspend fun connect(config: ModemConfig): Result<String> = withContext(Dispatchers.IO) {
        try {
            when (config.brand) {
                "TP-Link" -> connectTPLink(config)
                "D-Link" -> connectDLink(config)
                "Zyxel" -> connectZyxel(config)
                else -> Result.failure(Exception("برند پشتیبانی نمی‌شود"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ✅ بهینه‌سازی WiFi
    suspend fun optimizeWifi(config: ModemConfig): Result<String> = withContext(Dispatchers.IO) {
        try {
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

    // ✅ دریافت لیست دستگاه‌های متصل
    suspend fun getConnectedDevices(config: ModemConfig): Result<List<ConnectedDevice>> = withContext(Dispatchers.IO) {
        try {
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

    // ✅ فعال‌سازی MAC Filtering
    suspend fun enableMacFiltering(config: ModemConfig, allowedMac: String): Result<String> = withContext(Dispatchers.IO) {
        try {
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

    // ✅ غیرفعال‌سازی MAC Filtering
    suspend fun disableMacFiltering(config: ModemConfig): Result<String> = withContext(Dispatchers.IO) {
        try {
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

            val response = conn.inputStream.bufferedReader().readText()
            val json = JSONObject(response)

            if (json.optInt("success") == 1) {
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
            val url = URL("http://${config.ipAddress}/cgi-bin/luci/;stok=/admin/wireless?form=wireless")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")

            val data = "operation=write&channel=36&channel_width=80&mode=11ac"
            conn.outputStream.write(data.toByteArray())

            conn.inputStream.bufferedReader().readText()
            Result.success("تنظیمات WiFi بهینه شد (Channel: 36, Width: 80MHz, Mode: AC)")
        } catch (e: Exception) {
            Result.failure(Exception("خطا در بهینه‌سازی: ${e.message}"))
        }
    }

    private fun getTPLinkDevices(config: ModemConfig): Result<List<ConnectedDevice>> {
        return try {
            val url = URL("http://${config.ipAddress}/cgi-bin/luci/;stok=/admin/dhcp?form=dhcp")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 5000
            conn.readTimeout = 5000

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
                            deviceName = lease.optString("hostname",
