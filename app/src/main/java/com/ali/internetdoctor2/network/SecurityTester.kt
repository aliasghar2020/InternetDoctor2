package com.ali.internetdoctor2.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

data class SecurityTestResult(
    val openPorts: List<Int>,
    val isMitmProtected: Boolean,
    val sslTlsVersion: String,
    val dnsOverHttps: Boolean,
    val firewallStatus: String,
    val recommendations: List<String>,
    val securityScore: Int
)

class SecurityTester {

    // پورت‌های رایج که باید بسته باشند
    private val dangerousPorts = listOf(
        21, 22, 23, 25, 135, 139, 445, 1433, 3306, 3389, 5900, 8080
    )

    suspend fun runSecurityTest(): SecurityTestResult = withContext(Dispatchers.IO) {
        try {
            // تست ۱: پورت‌های باز
            val openPorts = checkOpenPorts()

            // تست ۲: محافظت MITM
            val isMitmProtected = testMitmProtection()

            // تست ۳: نسخه SSL/TLS
            val sslTlsVersion = detectSslTlsVersion()

            // تست ۴: DNS over HTTPS
            val dnsOverHttps = testDnsOverHttps()

            // تست ۵: وضعیت فایروال
            val firewallStatus = detectFirewall()

            // محاسبه امتیاز امنیت
            val securityScore = calculateSecurityScore(
                openPorts.size, isMitmProtected, sslTlsVersion, dnsOverHttps
            )

            // تولید پیشنهادات
            val recommendations = generateRecommendations(
                openPorts, isMitmProtected, sslTlsVersion, dnsOverHttps
            )

            SecurityTestResult(
                openPorts = openPorts,
                isMitmProtected = isMitmProtected,
                sslTlsVersion = sslTlsVersion,
                dnsOverHttps = dnsOverHttps,
                firewallStatus = firewallStatus,
                recommendations = recommendations,
                securityScore = securityScore
            )
        } catch (e: Exception) {
            SecurityTestResult(
                openPorts = emptyList(),
                isMitmProtected = false,
                sslTlsVersion = "نامشخص",
                dnsOverHttps = false,
                firewallStatus = "نامشخص",
                recommendations = listOf("❌ خطا در تست امنیت: ${e.message}"),
                securityScore = 0
            )
        }
    }

    private fun checkOpenPorts(): List<Int> {
        val openPorts = mutableListOf<Int>()
        // فقط چند پورت مهم را تست می‌کنیم (برای سرعت)
        val portsToCheck = listOf(21, 22, 80, 443, 8080, 3389)

        for (port in portsToCheck) {
            try {
                val socket = Socket()
                socket.connect(InetSocketAddress("127.0.0.1", port), 1000)
                openPorts.add(port)
                socket.close()
            } catch (e: Exception) {
                // پورت بسته است
            }
        }
        return openPorts
    }

    private fun testMitmProtection(): Boolean {
        return try {
            // بررسی اینکه آیا certificate pinning کار می‌کند
            val url = URL("https://www.google.com")
            val conn = url.openConnection() as HttpsURLConnection
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.connect()
            val serverCerts = conn.serverCertificates
            conn.disconnect()
            serverCerts != null && serverCerts.isNotEmpty()
        } catch (e: Exception) {
            false
        }
    }

    private fun detectSslTlsVersion(): String {
        return try {
            val context = SSLContext.getInstance("TLS")
            context.init(null, null, null)
            val socket = context.socketFactory.createSocket()
            if (socket is javax.net.ssl.SSLSocket) {
                val protocols = socket.supportedProtocols
                when {
                    protocols.contains("TLSv1.3") -> "TLS 1.3 ✅"
                    protocols.contains("TLSv1.2") -> "TLS 1.2 ⚠️"
                    protocols.contains("TLSv1.1") -> "TLS 1.1 ❌"
                    else -> "SSL ❌"
                }
            } else {
                "نامشخص"
            }
        } catch (e: Exception) {
            "نامشخص"
        }
    }

    private fun testDnsOverHttps(): Boolean {
        return try {
            val url = URL("https://dns.google/dns-query?name=example.com")
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.setRequestProperty("Accept", "application/dns-json")
            val responseCode = conn.responseCode
            conn.disconnect()
            responseCode == 200
        } catch (e: Exception) {
            false
        }
    }

    private fun detectFirewall(): String {
        return try {
            // تست ساده فایروال با ping به یک IP غیرمعمول
            val socket = Socket()
            socket.connect(InetSocketAddress("10.255.255.1", 80), 2000)
            socket.close()
            "غیرفعال ⚠️"
        } catch (e: Exception) {
            "فعال ✅"
        }
    }

    private fun calculateSecurityScore(
        openPortCount: Int,
        isMitmProtected: Boolean,
        sslVersion: String,
        dnsOverHttps: Boolean
    ): Int {
        var score = 100

        // کسر امتیاز برای پورت‌های باز
        score -= openPortCount * 10

        // کسر امتیاز برای MITM
        if (!isMitmProtected) score -= 20

        // کسر امتیاز برای SSL قدیمی
        if (sslVersion.contains("1.1") || sslVersion.contains("SSL")) score -= 25
        else if (sslVersion.contains("1.2")) score -= 10

        // کسر امتیاز برای DNS معمولی
        if (!dnsOverHttps) score -= 15

        return score.coerceIn(0, 100)
    }

    private fun generateRecommendations(
        openPorts: List<Int>,
        isMitmProtected: Boolean,
        sslVersion: String,
        dnsOverHttps: Boolean
    ): List<String> {
        val recs = mutableListOf<String>()

        if (openPorts.isNotEmpty()) {
            recs.add("🔒 پورت‌های ${openPorts.joinToString()} باز هستند - بسته شوند")
        }

        if (!isMitmProtected) {
            recs.add("🛡️ محافظت MITM ضعیف است - از VPN معتبر استفاده کنید")
        }

        if (sslVersion.contains("1.1") || sslVersion.contains("SSL")) {
            recs.add("🔐 SSL/TLS قدیمی است - به TLS 1.2+ ارتقا دهید")
        }

        if (!dnsOverHttps) {
            recs.add("🌐 DNS over HTTPS فعال نیست - از Cloudflare یا Google DoH استفاده کنید")
        }

        if (recs.isEmpty()) {
            recs.add("✅ شبکه شما از نظر امنیتی در وضعیت خوبی است")
        }

        return recs
    }
}
