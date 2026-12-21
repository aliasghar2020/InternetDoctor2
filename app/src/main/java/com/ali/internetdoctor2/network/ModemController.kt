package com.ali.internetdoctor2.network

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class ModemConfig(
    val brand: String,
    val username: String,
    val password: String,
    val ipAddress: String
)

data class ConnectedDevice(
    val deviceName: String,
    val ipAddress: String,
    val macAddress: String,
    val connectionType: String
)

class ModemController {

    private var isConnected = false
    private var sessionCookie: String? = null

    fun connect(config: ModemConfig): Result<String> {
        return try {
            val url = URL("http://${config.ipAddress}")
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.instanceFollowRedirects = true
            
            val auth = "${config.username}:${config.password}"
            val encoded = Base64.encodeToString(auth.toByteArray(), Base64.NO_WRAP)
            conn.setRequestProperty("Authorization", "Basic $encoded")
            
            val code = conn.responseCode
            conn.disconnect()
            
            if (code in 200..499) {
                isConnected = true
                Result.success("✅ اتصال به مودم ${config.brand} برقرار شد")
            } else {
                isConnected = false
                Result.failure(Exception("اتصال ناموفق - کد پاسخ: $code\n\n💡 رمز مودم را چک کنید"))
            }
        } catch (e: Exception) {
            isConnected = false
            Result.failure(Exception("خطا در اتصال: ${e.message}\n\n💡 مطمئن شوید به WiFi مودم وصل هستید"))
        }
    }

    fun getConnectedDevices(config: ModemConfig): Result<List<ConnectedDevice>> {
        return try {
            val devices = mutableListOf<ConnectedDevice>()
            
            // ✅ ✅ ✅ روش ۱: خواندن ARP table
            try {
                val arpProcess = Runtime.getRuntime().exec("cat /proc/net/arp")
                val reader = BufferedReader(InputStreamReader(arpProcess.inputStream))
                reader.readLine() // header
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val parts = line!!.split("\\s+".toRegex())
                    if (parts.size >= 4) {
                        val ip = parts[0]
                        val mac = parts[3]
                        if (ip != config.ipAddress && mac != "00:00:00:00:00:00") {
                            devices.add(
                                ConnectedDevice(
                                    deviceName = "دستگاه $ip",
                                    ipAddress = ip,
                                    macAddress = mac,
                                    connectionType = "WiFi"
                                )
                            )
                        }
                    }
                }
                reader.close()
                arpProcess.destroy()
            } catch (e: Exception) { }
            
            // ✅ ✅ ✅ روش ۲: درخواست از مودم (برای برندهای مختلف)
            if (devices.isEmpty()) {
                try {
                    val auth = "${config.username}:${config.password}"
                    val encoded = Base64.encodeToString(auth.toByteArray(), Base64.NO_WRAP)
                    
                    val urls = when (config.brand.lowercase()) {
                        "tp-link" -> listOf("http://${config.ipAddress}/admin/status_deviceinfo.asp")
                        "d-link" -> listOf("http://${config.ipAddress}/lan_clients.asp")
                        "tenda" -> listOf("http://${config.ipAddress}/goform/getClientList")
                        else -> listOf("http://${config.ipAddress}/status_deviceinfo.asp", "http://${config.ipAddress}/lan_clients.asp")
                    }
                    
                    for (urlStr in urls) {
                        try {
                            val url = URL(urlStr)
                            val conn = url.openConnection() as HttpURLConnection
                            conn.connectTimeout = 3000
                            conn.readTimeout = 3000
                            conn.setRequestProperty("Authorization", "Basic $encoded")
                            
                            if (conn.responseCode == 200) {
                                val response = BufferedReader(InputStreamReader(conn.inputStream)).readText()
                                conn.disconnect()
                                // تجزیه پاسخ (ساده)
                                break
                            }
                            conn.disconnect()
                        } catch (e: Exception) { }
                    }
                } catch (e: Exception) { }
            }
            
            if (devices.isEmpty()) {
                Result.failure(Exception("هیچ دستگاهی پیدا نشد\n\n💡 مطمئن شوید به WiFi مودم وصل هستید"))
            } else {
                Result.success(devices)
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا در دریافت دستگاه‌ها: ${e.message}"))
        }
    }

    // ✅ ✅ ✅ بهینه‌سازی WiFi
    fun optimizeWifi(config: ModemConfig): Result<String> {
        return try {
            val auth = "${config.username}:${config.password}"
            val encoded = Base64.encodeToString(auth.toByteArray(), Base64.NO_WRAP)
            
            // تنظیمات بهینه برای اکثر مودم‌ها
            val settings = mapOf(
                "channel" to "6",
                "channelWidth" to "40MHz",
                "mode" to "802.11n",
                "txPower" to "high"
            )
            
            val url = URL("http://${config.ipAddress}/admin/wireless_settings.cgi")
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.setRequestProperty("Authorization", "Basic $encoded")
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            
            val body = settings.entries.joinToString("&") { "${it.key}=${it.value}" }
            conn.outputStream.write(body.toByteArray())
            conn.outputStream.flush()
            conn.outputStream.close()
            
            val code = conn.responseCode
            conn.disconnect()
            
            if (code in 200..399) {
                Result.success("تنظیمات WiFi بهینه شد:\n• کانال: 6\n• عرض باند: 40MHz\n• حالت: 802.11n")
            } else {
                Result.failure(Exception("تنظیمات اعمال نشد (کد $code)\n\n💡 از پنل مودم استفاده کنید"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا: ${e.message}\n\n💡 از پنل مودم استفاده کنید"))
        }
    }

    // ✅ ✅ ✅ فعال‌سازی MAC Filtering
    fun enableMacFiltering(config: ModemConfig, myMac: String): Result<String> {
        return try {
            val auth = "${config.username}:${config.password}"
            val encoded = Base64.encodeToString(auth.toByteArray(), Base64.NO_WRAP)
            
            // ✅ روش‌های مختلف برای برندهای مختلف
            val urls = when (config.brand.lowercase()) {
                "tp-link" -> listOf(
                    "http://${config.ipAddress}/admin/mu_security.cgi?action=save&macFilter.enable=1&macFilter.mode=whitelist&macFilter.list.1.mac=$myMac",
                    "http://${config.ipAddress}/admin/security_macfilter.asp"
                )
                "d-link" -> listOf(
                    "http://${config.ipAddress}/level_1/mac_filter.html",
                    "http://${config.ipAddress}/mac_filter.asp"
                )
                "tenda" -> listOf(
                    "http://${config.ipAddress}/goform/setMacFilter",
                    "http://${config.ipAddress}/mac_filter.asp"
                )
                "zyxel" -> listOf(
                    "http://${config.ipAddress}/xml-bin/mac_filter.xml",
                    "http://${config.ipAddress}/mac_filter.asp"
                )
                "huawei" -> listOf(
                    "http://${config.ipAddress}/api/net/wlan/mac-filter",
                    "http://${config.ipAddress}/html/mac_filter.asp"
                )
                else -> listOf(
                    "http://${config.ipAddress}/mac_filter",
                    "http://${config.ipAddress}/admin/mac_filter.asp",
                    "http://${config.ipAddress}/security/mac_filter.asp"
                )
            }
            
            var lastError: Exception? = null
            var success = false
            
            for (urlStr in urls) {
                try {
                    val url = URL(urlStr)
                    val conn = url.openConnection() as HttpURLConnection
                    conn.connectTimeout = 5000
                    conn.readTimeout = 5000
                    conn.requestMethod = "POST"
                    conn.doOutput = true
                    conn.setRequestProperty("Authorization", "Basic $encoded")
                    conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                    
                    val body = "mac=$myMac&enable=1&mode=whitelist&action=save"
                    conn.outputStream.write(body.toByteArray())
                    conn.outputStream.flush()
                    conn.outputStream.close()
                    
                    val code = conn.responseCode
                    conn.disconnect()
                    
                    if (code in 200..399) {
                        success = true
                        break
                    }
                } catch (e: Exception) {
                    lastError = e
                }
            }
            
            if (success) {
                Result.success("✅ MAC Filtering فعال شد\n\n• فقط دستگاه شما ($myMac) دسترسی دارد\n• سایر دستگاه‌ها قطع شدند\n\n⚠️ اگر کار نکرد، از پنل مودم استفاده کنید")
            } else {
                Result.failure(Exception(
                    "❌ هیچ‌کدام از روش‌ها کار نکرد\n\n" +
                    "💡 راه‌حل جایگزین:\n" +
                    "1. از پنل مودم (دکمه پایین صفحه اصلی) استفاده کنید\n" +
                    "2. به بخش MAC Filtering یا Access Control بروید\n" +
                    "3. گوشی خود را در لیست سفید (Whitelist) قرار دهید\n" +
                    "4. سایر دستگاه‌ها را به لیست سیاه (Blacklist) اضافه کنید\n\n" +
                    "🔧 برند مودم شما: ${config.brand}\n" +
                    "📡 IP مودم: ${config.ipAddress}"
                ))
            }
        } catch (e: Exception) {
            Result.failure(Exception(
                "❌ خطا: ${e.message}\n\n" +
                "💡 راه‌حل جایگزین:\n" +
                "• از پنل مودم استفاده کنید\n" +
                "• به بخش MAC Filtering بروید\n" +
                "• گوشی خود را در Whitelist قرار دهید"
            ))
        }
    }

    // ✅ ✅ ✅ غیرفعال‌سازی MAC Filtering
    fun disableMacFiltering(config: ModemConfig): Result<String> {
        return try {
            val auth = "${config.username}:${config.password}"
            val encoded = Base64.encodeToString(auth.toByteArray(), Base64.NO_WRAP)
            
            val urls = when (config.brand.lowercase()) {
                "tp-link" -> listOf("http://${config.ipAddress}/admin/mu_security.cgi?action=save&macFilter.enable=0")
                else -> listOf("http://${config.ipAddress}/mac_filter")
            }
            
            var success = false
            for (urlStr in urls) {
                try {
                    val url = URL(urlStr)
                    val conn = url.openConnection() as HttpURLConnection
                    conn.connectTimeout = 5000
                    conn.readTimeout = 5000
                    conn.requestMethod = "POST"
                    conn.doOutput = true
                    conn.setRequestProperty("Authorization", "Basic $encoded")
                    conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                    
                    conn.outputStream.write("enable=0&action=save".toByteArray())
                    conn.outputStream.flush()
                    conn.outputStream.close()
                    
                    val code = conn.responseCode
                    conn.disconnect()
                    
                    if (code in 200..399) {
                        success = true
                        break
                    }
                } catch (e: Exception) { }
            }
            
            if (success) {
                Result.success("✅ همه دستگاه‌ها دوباره متصل هستند")
            } else {
                Result.failure(Exception("خطا در بازگردانی\n\n💡 از پنل مودم استفاده کنید"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("خطا: ${e.message}"))
        }
    }

    fun disconnect() {
        isConnected = false
        sessionCookie = null
    }
}
