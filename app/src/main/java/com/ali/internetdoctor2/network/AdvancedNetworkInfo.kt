package com.ali.internetdoctor2.network

import android.content.Context
import android.net.ConnectivityManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.NetworkInterface
import java.net.Socket
import java.net.URL
import org.json.JSONObject

data class ISPInfo(
    val publicIp: String,
    val isp: String,
    val city: String,
    val country: String,
    val org: String
)

data class DNSLeakResult(
    val isLeaking: Boolean,
    val dnsServers: List<String>,
    val message: String
)

data class NATType(
    val type: String,
    val description: String
)

class AdvancedNetworkInfo(private val context: Context) {

    // ✅ دریافت اطلاعات ISP از ipinfo.io
    suspend fun getISPInfo(): ISPInfo = withContext(Dispatchers.IO) {
        try {
            val url = URL("https://ipinfo.io/json")
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val response = connection.inputStream.bufferedReader().readText()
            val json = JSONObject(response)

            ISPInfo(
                publicIp = json.optString("ip", "نامشخص"),
                isp = json.optString("org", "نامشخص"),
                city = json.optString("city", "نامشخص"),
                country = json.optString("country", "نامشخص"),
                org = json.optString("org", "نامشخص")
            )
        } catch (e: Exception) {
            ISPInfo("خطا", "خطا در دریافت اطلاعات", "", "", "")
        }
    }

    // ✅ تست DNS Leak
    suspend fun testDNSLeak(): DNSLeakResult = withContext(Dispatchers.IO) {
        try {
            val dnsServers = getDNServers()
            
            val isLeaking = dnsServers.isEmpty() || dnsServers.any { 
                it.contains("8.8.8.8") || it.contains("1.1.1.1") 
            }

            val message = if (dnsServers.isEmpty()) {
                "⚠️无法获取 DNS سرورها"
            } else if (isLeaking) {
                "✅ DNS سرورهای عمومی detected (Google/Cloudflare)"
            } else {
                "⚠️ DNS سرورهای خصوصی detected - احتمال leak"
            }

            DNSLeakResult(isLeaking, dnsServers, message)
        } catch (e: Exception) {
            DNSLeakResult(false, emptyList(), "خطا: ${e.message}")
        }
    }

    // ✅ تست IPv6
    suspend fun testIPv6(): Boolean = withContext(Dispatchers.IO) {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val networkInterface = interfaces.nextElement()
                val addresses = networkInterface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val address = addresses.nextElement()
                    if (address is java.net.Inet6Address && !address.isLoopbackAddress) {
                        return@withContext true
                    }
                }
            }
            false
        } catch (e: Exception) {
            false
        }
    }

    // ✅ تشخیص نوع NAT (ساده‌شده)
    suspend fun detectNATType(): NATType = withContext(Dispatchers.IO) {
        try {
            val stunServers = listOf(
                "stun.l.google.com:19302",
                "stun1.l.google.com:19302"
            )

            var reachablePorts = 0
            for (server in stunServers) {
                try {
                    val socket = Socket()
                    socket.connect(java.net.InetSocketAddress(server.split(":")[0], 19302), 3000)
                    socket.close()
                    reachablePorts++
                } catch (e: Exception) {
                    // اتصال ناموفق
                }
            }

            when {
                reachablePorts == stunServers.size -> NATType(
                    "Full Cone NAT",
                    "✅ بهترین نوع NAT - مناسب برای بازی و P2P"
                )
                reachablePorts > 0 -> NATType(
                    "Restricted Cone NAT",
                    "⚠️ NAT متوسط - ممکن است در برخی بازی‌ها مشکل داشته باشید"
                )
                else -> NATType(
                    "Symmetric NAT",
                    "❌ بدترین نوع NAT - مشکلات زیاد در بازی و P2P"
                )
            }
        } catch (e: Exception) {
            NATType("نامشخص", "خطا در تشخیص: ${e.message}")
        }
    }

    // ✅ اصلاح شده: دریافت DNS سرورها با API صحیح اندروید
    private fun getDNServers(): List<String> {
        val dnsServers = mutableListOf<String>()
        try {
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val activeNetwork = connectivityManager.activeNetwork ?: return dnsServers
            val networkCapabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return dnsServers
            
            // ✅ استفاده از متد getLinkProperties() به جای property
            val linkProperties = networkCapabilities.getLinkProperties()
            if (linkProperties != null) {
                val servers = linkProperties.dnsServers
                for (dns in servers) {
                    val address = dns.hostAddress
                    if (address != null) {
                        dnsServers.add(address)
                    }
                }
            }
        } catch (e: Exception) {
            // خطا
        }
        return dnsServers
    }
}
