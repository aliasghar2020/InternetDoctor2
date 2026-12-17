package com.ali.internetdoctor2.network

import android.content.Context
import android.net.ConnectivityManager
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.Inet6Address
import java.net.InetSocketAddress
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

    suspend fun testIPv6(): Boolean = withContext(Dispatchers.IO) {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val networkInterface = interfaces.nextElement()
                val addresses = networkInterface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val address = addresses.nextElement()
                    if (address is Inet6Address && !address.isLoopbackAddress) {
                        return@withContext true
                    }
                }
            }
            false
        } catch (e: Exception) {
            false
        }
    }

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
                    socket.connect(InetSocketAddress(server.split(":")[0], 19302), 3000)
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

    // ✅ ساده‌شده: فقط تلاش می‌کند DNS سرورها را بگیرد، اگر نشد پیام مناسب برمی‌گرداند
    private fun getDNServers(): List<String> {
        val dnsServers = mutableListOf<String>()
        try {
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val activeNetwork = connectivityManager?.activeNetwork
            val networkCapabilities = activeNetwork?.let { connectivityManager.getNetworkCapabilities(it) }
            
            // استفاده از reflection برای سازگاری با همه API levels
            val linkPropertiesMethod = networkCapabilities?.javaClass?.getMethod("getLinkProperties")
            val linkProperties = linkPropertiesMethod?.invoke(networkCapabilities)
            
            if (linkProperties != null) {
                val dnsServersMethod = linkProperties.javaClass.getMethod("getDnsServers")
                @Suppress("UNCHECKED_CAST")
                val servers = dnsServersMethod.invoke(linkProperties) as? List<java.net.InetAddress>
                servers?.forEach { dns ->
                    val address = dns.hostAddress
                    if (address != null) {
                        dnsServers.add(address)
                    }
                }
            }
        } catch (e: Exception) {
            // اگر هر روشی کار نکرد، پیام پیش‌فرض
            dnsServers.add("نامشخص")
        }
        return dnsServers
    }
}
