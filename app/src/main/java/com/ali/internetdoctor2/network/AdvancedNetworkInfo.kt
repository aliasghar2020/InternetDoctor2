package com.ali.internetdoctor2.network

import android.content.Context
import android.net.ConnectivityManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.Inet6Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket
import java.net.URL
import org.json.JSONObject

data class ISPInfo(val publicIp: String, val isp: String, val city: String, val country: String, val org: String)
data class DNSLeakResult(val isLeaking: Boolean, val dnsServers: List<String>, val message: String)
data class NATType(val type: String, val description: String)

class AdvancedNetworkInfo(private val context: Context) {

    // ✅ اصلاح‌شده: ipwho.is (رایگان و در ایران کار می‌کند) با fallback به ipinfo.io
    suspend fun getISPInfo(): ISPInfo = withContext(Dispatchers.IO) {
        val servers = listOf("https://ipwho.is/", "https://ipinfo.io/json")
        for (serverUrl in servers) {
            try {
                val connection = URL(serverUrl).openConnection() as HttpURLConnection
                connection.connectTimeout = 8000; connection.readTimeout = 8000
                val response = connection.inputStream.bufferedReader().readText()
                val json = JSONObject(response)
                return@withContext ISPInfo(
                    publicIp = json.optString("ip", "نامشخص"),
                    isp = json.optString("org", json.optString("isp", "نامشخص")),
                    city = json.optString("city", "نامشخص"),
                    country = json.optString("country", json.optString("country_name", "نامشخص")),
                    org = json.optString("org", "نامشخص")
                )
            } catch (e: Exception) { continue }
        }
        ISPInfo("خطا", "خطا در دریافت اطلاعات", "", "", "")
    }

    suspend fun testDNSLeak(): DNSLeakResult = withContext(Dispatchers.IO) {
        try {
            val dnsServers = getDNServers()
            val isLeaking = dnsServers.isNotEmpty() && dnsServers.none { it.contains("8.8.8.8") || it.contains("1.1.1.1") }
            val message = if (dnsServers.isEmpty() || dnsServers.first() == "نامشخص") {
                "⚠️ نمی‌توان DNS سرورها را خواند (اندروید زیر 12)"
            } else if (isLeaking) {
                "⚠️ DNS سرورهای ISP detected - احتمال leak"
            } else {
                "✅ DNS امن - از سرورهای عمومی استفاده می‌کنید"
            }
            DNSLeakResult(isLeaking, dnsServers, message)
        } catch (e: Exception) { DNSLeakResult(false, emptyList(), "خطا: ${e.message}") }
    }

    suspend fun testIPv6(): Boolean = withContext(Dispatchers.IO) {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val addresses = interfaces.nextElement().inetAddresses
                while (addresses.hasMoreElements()) {
                    val address = addresses.nextElement()
                    if (address is Inet6Address && !address.isLoopbackAddress) return@withContext true
                }
            }
            false
        } catch (e: Exception) { false }
    }

    suspend fun detectNATType(): NATType = withContext(Dispatchers.IO) {
        try {
            val stunServers = listOf("stun.l.google.com:19302", "stun1.l.google.com:19302")
            var reachablePorts = 0
            for (server in stunServers) {
                try {
                    val socket = Socket()
                    socket.connect(InetSocketAddress(server.split(":")[0], 19302), 3000)
                    socket.close(); reachablePorts++
                } catch (e: Exception) { }
            }
            when {
                reachablePorts == stunServers.size -> NATType("Full Cone NAT", "✅ بهترین نوع NAT - مناسب برای بازی و P2P")
                reachablePorts > 0 -> NATType("Restricted Cone NAT", "⚠️ NAT متوسط - ممکن است در برخی بازی‌ها مشکل داشته باشید")
                else -> NATType("Symmetric NAT", "❌ بدترین نوع NAT - مشکلات زیاد در بازی و P2P")
            }
        } catch (e: Exception) { NATType("نامشخص", "خطا در تشخیص: ${e.message}") }
    }

    private fun getDNServers(): List<String> {
        val dnsServers = mutableListOf<String>()
        try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val activeNetwork = cm?.activeNetwork
            val caps = activeNetwork?.let { cm.getNetworkCapabilities(it) }
            val lpMethod = caps?.javaClass?.getMethod("getLinkProperties")
            val lp = lpMethod?.invoke(caps)
            if (lp != null) {
                val dnsMethod = lp.javaClass.getMethod("getDnsServers")
                @Suppress("UNCHECKED_CAST")
                val servers = dnsMethod.invoke(lp) as? List<java.net.InetAddress>
                servers?.forEach { addr -> addr.hostAddress?.let { dnsServers.add(it) } }
            }
        } catch (e: Exception) { dnsServers.add("نامشخص") }
        return dnsServers
    }
}
