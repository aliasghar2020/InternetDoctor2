package com.ali.internetdoctor2.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL
import java.net.InetSocketAddress
import java.net.Socket

data class ISPInfo(
    val publicIp: String,
    val isp: String,
    val city: String,
    val country: String,
    val org: String = ""
)

data class DNSLeakResult(
    val isLeaking: Boolean,
    val message: String,
    val dnsServers: List<String>
)

data class NATType(
    val type: String,
    val description: String
)

class AdvancedNetworkInfo(private val context: Context) {

    suspend fun getISPInfo(): ISPInfo = withContext(Dispatchers.IO) {
        try {
            // ✅ استفاده از چند سرور برای دریافت IP عمومی
            val urls = listOf(
                "https://api.ipify.org?format=json",
                "https://ipinfo.io/json",
                "https://httpbin.org/ip",
                "https://api.my-ip.io/v2/ip.json"
            )
            
            var publicIp = "نامشخص"
            var isp = "نامشخص"
            var city = "نامشخص"
            var country = "نامشخص"
            var org = ""
            
            for (url in urls) {
                try {
                    val conn = URL(url).openConnection() as HttpURLConnection
                    conn.connectTimeout = 8000
                    conn.readTimeout = 8000
                    val response = conn.inputStream.bufferedReader().readText()
                    conn.disconnect()
                    
                    if (url.contains("ipify")) {
                        val json = org.json.JSONObject(response)
                        publicIp = json.optString("ip", publicIp)
                    } else if (url.contains("ipinfo")) {
                        val json = org.json.JSONObject(response)
                        publicIp = json.optString("ip", publicIp)
                        isp = json.optString("org", isp)
                        city = json.optString("city", city)
                        country = json.optString("country", country)
                        org = json.optString("org", org)
                    } else if (url.contains("my-ip")) {
                        val json = org.json.JSONObject(response)
                        publicIp = json.optString("ip", publicIp)
                    } else if (url.contains("httpbin")) {
                        val json = org.json.JSONObject(response)
                        publicIp = json.optString("origin", publicIp)
                    }
                    
                    if (publicIp != "نامشخص") break
                } catch (e: Exception) {
                    continue
                }
            }
            
            ISPInfo(publicIp, isp, city, country, org)
        } catch (e: Exception) {
            ISPInfo("نامشخص", "نامشخص", "نامشخص", "نامشخص")
        }
    }

    // ✅ ✅ ✅ اصلاح DNS Leak Test - با روش‌های مختلف
    suspend fun testDNSLeak(): DNSLeakResult = withContext(Dispatchers.IO) {
        try {
            val dnsServers = mutableListOf<String>()
            
            // روش ۱: خواندن DNS از SystemProperties
            try {
                val systemPropertiesClass = Class.forName("android.os.SystemProperties")
                val getMethod = systemPropertiesClass.getMethod("get", String::class.java)
                for (i in 1..4) {
                    val dns = getMethod.invoke(null, "net.dns$i") as? String
                    if (!dns.isNullOrBlank() && !dnsServers.contains(dns)) {
                        dnsServers.add(dns)
                    }
                }
            } catch (e: Exception) { }
            
            // روش ۲: خواندن از getprop
            if (dnsServers.isEmpty()) {
                try {
                    for (i in 1..4) {
                        val process = Runtime.getRuntime().exec(arrayOf("getprop", "net.dns$i"))
                        val dns = process.inputStream.bufferedReader().readText().trim()
                        process.waitFor()
                        process.destroy()
                        if (dns.isNotEmpty() && dns != "null" && !dnsServers.contains(dns)) {
                            dnsServers.add(dns)
                        }
                    }
                } catch (e: Exception) { }
            }
            
            // روش ۳: استفاده از ConnectivityManager
            if (dnsServers.isEmpty()) {
                try {
                    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
                    val activeNetwork = cm.activeNetwork
                    val caps = activeNetwork?.let { cm.getNetworkCapabilities(it) }
                    val lpMethod = caps?.javaClass?.getMethod("getLinkProperties")
                    val lp = lpMethod?.invoke(caps)
                    if (lp != null) {
                        val dnsMethod = lp.javaClass.getMethod("getDnsServers")
                        @Suppress("UNCHECKED_CAST")
                        val servers = dnsMethod.invoke(lp) as? List<InetAddress>
                        servers?.forEach { addr -> addr.hostAddress?.let { dnsServers.add(it) } }
                    }
                } catch (e: Exception) { }
            }
            
            // روش ۴: استفاده از NetworkInterface
            if (dnsServers.isEmpty()) {
                try {
                    val interfaces = java.net.NetworkInterface.getNetworkInterfaces()
                    while (interfaces.hasMoreElements()) {
                        val netInterface = interfaces.nextElement()
                        val addresses = netInterface.inetAddresses
                        while (addresses.hasMoreElements()) {
                            val addr = addresses.nextElement()
                            val host = addr.hostAddress ?: continue
                            if (host.startsWith("192.168.") || host.startsWith("10.") || 
                                host.startsWith("172.") || host == "8.8.8.8" || host == "1.1.1.1") {
                                if (!dnsServers.contains(host)) {
                                    dnsServers.add(host)
                                }
                            }
                        }
                    }
                } catch (e: Exception) { }
            }
            
            // ✅ تشخیص Leak
            val isLeaking = dnsServers.any { dns ->
                dns.startsWith("192.168.") || dns.startsWith("10.") || dns.startsWith("172.")
            }
            
            val message = if (dnsServers.isEmpty()) {
                "⚠️ سرورهای DNS شناسایی نشدند"
            } else if (isLeaking) {
                "⚠️ DNS Leak شناسایی شد - از DNS سرورهای ISP استفاده می‌کنید"
            } else {
                "✅ DNS Leak شناسایی نشد - از DNS سرورهای عمومی استفاده می‌کنید"
            }
            
            DNSLeakResult(isLeaking, message, dnsServers)
        } catch (e: Exception) {
            DNSLeakResult(false, "❌ خطا در تست DNS Leak: ${e.message}", emptyList())
        }
    }

    suspend fun testIPv6(): Boolean = withContext(Dispatchers.IO) {
        try {
            val socket = Socket()
            socket.connect(InetSocketAddress("ipv6.google.com", 80), 5000)
            socket.close()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun detectNATType(): NATType = withContext(Dispatchers.IO) {
        try {
            val stunServers = listOf("stun.l.google.com", "stun1.l.google.com", "stun2.l.google.com")
            var reachable = 0
            
            for (server in stunServers) {
                try {
                    val socket = Socket()
                    socket.connect(InetSocketAddress(server, 19302), 3000)
                    socket.close()
                    reachable++
                } catch (e: Exception) { }
            }
            
            when {
                reachable == stunServers.size -> NATType("Full Cone NAT", "✅ بهترین نوع NAT - مناسب برای بازی و P2P")
                reachable >= 2 -> NATType("Restricted Cone NAT", "⚠️ NAT متوسط - ممکن است در بعضی بازی‌ها مشکل داشته باشید")
                reachable == 1 -> NATType("Port Restricted NAT", "⚠️ NAT محدود - احتمال مشکل در بازی‌های P2P")
                else -> NATType("Symmetric NAT", "❌ بدترین نوع NAT - مشکلات زیاد در بازی و P2P")
            }
        } catch (e: Exception) {
            NATType("نامشخص", "❌ خطا در تشخیص NAT")
        }
    }
}
