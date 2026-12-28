package com.ali.internetdoctor2.network

import android.content.Context
import com.ali.internetdoctor2.utils.NetworkRequestManager
import com.ali.internetdoctor2.utils.NetworkResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress

data class ISPInfo(
    val name: String,
    val type: String,
    val asn: String
)

data class DNSLeakResult(
    val dnsServers: List<String>,
    val isLeaking: Boolean,
    val details: String
)

enum class NATType {
    OPEN, MODERATE, STRICT, UNKNOWN
}

class AdvancedNetworkInfo(private val context: Context) {
    
    /**
     * ✅ ✅ ✅ دریافت اطلاعات ISP با Rate Limiting
     */
    suspend fun getISPInfo(): ISPInfo = withContext(Dispatchers.IO) {
        try {
            val result = NetworkRequestManager.executeWithRateLimit(
                key = "isp_info",
                ttlMs = 15 * 60_000L,  // ۱۵ دقیقه کش
                limiter = NetworkRequestManager.ipInfoLimiter,
                maxRetries = 2
            ) {
                fetchISPInfo()
            }
            
            when (result) {
                is NetworkResult.Success -> result.data
                is NetworkResult.Error -> ISPInfo(
                    name = "نامشخص",
                    type = "نامشخص",
                    asn = "نامشخص"
                )
            }
        } catch (e: Exception) {
            ISPInfo(
                name = "خطا",
                type = "نامشخص",
                asn = "نامشخص"
            )
        }
    }
    
    private fun fetchISPInfo(): ISPInfo {
        return try {
            val url = java.net.URL("https://ipinfo.io/json")
            val connection = url.openConnection() as java.net.HttpURLConnection
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.setRequestProperty("User-Agent", "InternetDoctor/3.0")
            connection.connect()
            
            val response = connection.inputStream.bufferedReader().readText()
            connection.disconnect()
            
            val json = org.json.JSONObject(response)
            val org = json.optString("org", "نامشخص")
            
            ISPInfo(
                name = org,
                type = if (org.contains("AS")) "ISP" else "Other",
                asn = if (org.contains("AS")) org.substringBefore(" ") else "نامشخص"
            )
        } catch (e: Exception) {
            ISPInfo("نامشخص", "نامشخص", "نامشخص")
        }
    }
    
    /**
     * ✅ ✅ ✅ تست DNS Leak با Rate Limiting
     */
    suspend fun testDNSLeak(): DNSLeakResult = withContext(Dispatchers.IO) {
        try {
            val result = NetworkRequestManager.executeWithRateLimit(
                key = "dns_leak_test",
                ttlMs = 5 * 60_000L,  // ۵ دقیقه کش
                limiter = NetworkRequestManager.dnsLimiter,
                maxRetries = 2
            ) {
                performDNSLeakTest()
            }
            
            when (result) {
                is NetworkResult.Success -> result.data
                is NetworkResult.Error -> DNSLeakResult(
                    dnsServers = emptyList(),
                    isLeaking = false,
                    details = "خطا در تست: ${result.exception.message}"
                )
            }
        } catch (e: Exception) {
            DNSLeakResult(
                dnsServers = emptyList(),
                isLeaking = false,
                details = "خطا: ${e.message}"
            )
        }
    }
    
    private fun performDNSLeakTest(): DNSLeakResult {
        return try {
            val dnsServers = mutableListOf<String>()
            
            // تست با چند دامنه مختلف
            val testDomains = listOf(
                "dns.google.com",
                "cloudflare-dns.com",
                "opendns.com"
            )
            
            for (domain in testDomains) {
                try {
                    val addresses = InetAddress.getAllByName(domain)
                    addresses.forEach { addr ->
                        val ip = addr.hostAddress
                        if (ip != null && ip !in dnsServers) {
                            dnsServers.add(ip)
                        }
                    }
                } catch (e: Exception) {
                    // ادامه با دامنه بعدی
                }
            }
            
            DNSLeakResult(
                dnsServers = dnsServers,
                isLeaking = dnsServers.size > 3,
                details = "تعداد DNS سرورهای یافت شده: ${dnsServers.size}\n" +
                         "سرورها: ${dnsServers.joinToString(", ")}"
            )
        } catch (e: Exception) {
            DNSLeakResult(
                dnsServers = emptyList(),
                isLeaking = false,
                details = "خطا در تست DNS: ${e.message}"
            )
        }
    }
    
    /**
     * ✅ ✅ ✅ تست IPv6
     */
    suspend fun testIPv6(): Boolean = withContext(Dispatchers.IO) {
        try {
            val result = NetworkRequestManager.executeWithRateLimit(
                key = "ipv6_test",
                ttlMs = 5 * 60_000L,
                limiter = NetworkRequestManager.pingLimiter,
                maxRetries = 1
            ) {
                try {
                    val address = InetAddress.getByName("ipv6.google.com")
                    address.hostAddress?.contains(":") == true
                } catch (e: Exception) {
                    false
                }
            }
            
            when (result) {
                is NetworkResult.Success -> result.data
                is NetworkResult.Error -> false
            }
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * ✅ ✅ ✅ تشخیص نوع NAT
     */
    suspend fun detectNATType(): NATType = withContext(Dispatchers.IO) {
        try {
            val result = NetworkRequestManager.executeWithRateLimit(
                key = "nat_type_test",
                ttlMs = 10 * 60_000L,
                limiter = NetworkRequestManager.pingLimiter,
                maxRetries = 1
            ) {
                detectNAT()
            }
            
            when (result) {
                is NetworkResult.Success -> result.data
                is NetworkResult.Error -> NATType.UNKNOWN
            }
        } catch (e: Exception) {
            NATType.UNKNOWN
        }
    }
    
    private fun detectNAT(): NATType {
        return try {
            // تست ساده NAT با بررسی IP عمومی و خصوصی
            val publicIp = getPublicIp()
            val privateIp = getPrivateIp()
            
            when {
                publicIp == null -> NATType.UNKNOWN
                publicIp == privateIp -> NATType.OPEN
                publicIp.startsWith("10.") || publicIp.startsWith("192.168.") -> NATType.STRICT
                else -> NATType.MODERATE
            }
        } catch (e: Exception) {
            NATType.UNKNOWN
        }
    }
    
    private fun getPublicIp(): String? {
        return try {
            val url = java.net.URL("https://api.ipify.org")
            val connection = url.openConnection() as java.net.HttpURLConnection
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.connect()
            val ip = connection.inputStream.bufferedReader().readText().trim()
            connection.disconnect()
            ip
        } catch (e: Exception) {
            null
        }
    }
    
    private fun getPrivateIp(): String? {
        return try {
            val interfaces = java.net.NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val intf = interfaces.nextElement()
                val addresses = intf.inetAddresses
                while (addresses.hasMoreElements()) {
                    val addr = addresses.nextElement()
                    if (!addr.isLoopbackAddress && addr is java.net.Inet4Address) {
                        return addr.hostAddress
                    }
                }
            }
            null
        } catch (e: Exception) {
            null
        }
    }
}
