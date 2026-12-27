package com.ali.internetdoctor2.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import javax.net.ssl.HttpsURLConnection

data class MitmResult(
    val isSecure: Boolean,
    val certificateValid: Boolean,
    val certificateIssuer: String,
    val certificateExpiry: String,
    val tlsVersion: String,
    val isVulnerable: Boolean,
    val vulnerabilities: List<String>,
    val details: String
)

class MitmTester {

    suspend fun testMitm(): MitmResult = withContext(Dispatchers.IO) {
        try {
            val url = URL("https://www.google.com")
            val connection = url.openConnection() as HttpsURLConnection
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.connect()

            val serverCerts = connection.serverCertificates
            val cert = serverCerts.firstOrNull() as? java.security.cert.X509Certificate

            val issuer = cert?.issuerDN?.name ?: "نامشخص"
            val expiry = cert?.notAfter?.toString() ?: "نامشخص"
            val tlsVersion = connection.cipherSuite ?: "نامشخص"

            // ✅ بررسی اعتبار گواهی
            val certValid = try {
                cert?.checkValidity()
                true
            } catch (e: Exception) {
                false
            }

            // ✅ بررسی آسیب‌پذیری‌ها
            val vulnerabilities = mutableListOf<String>()

            if (tlsVersion.contains("SSL") || tlsVersion.contains("TLSv1.0") || tlsVersion.contains("TLSv1.1")) {
                vulnerabilities.add("استفاده از TLS نسخه قدیمی")
            }

            if (!certValid) {
                vulnerabilities.add("گواهی SSL نامعتبر است")
            }

            val isVulnerable = vulnerabilities.isNotEmpty()

            val details = buildDetails(certValid, issuer, expiry, tlsVersion, isVulnerable, vulnerabilities)

            connection.disconnect()

            MitmResult(
                isSecure = true,
                certificateValid = certValid,
                certificateIssuer = issuer,
                certificateExpiry = expiry,
                tlsVersion = tlsVersion,
                isVulnerable = isVulnerable,
                vulnerabilities = vulnerabilities,
                details = details
            )
        } catch (e: Exception) {
            MitmResult(
                isSecure = false,
                certificateValid = false,
                certificateIssuer = "نامشخص",
                certificateExpiry = "نامشخص",
                tlsVersion = "نامشخص",
                isVulnerable = true,
                vulnerabilities = listOf("خطا در اتصال: ${e.message}"),
                details = "❌ خطا در تست MITM: ${e.message}"
            )
        }
    }

    private fun buildDetails(
        certValid: Boolean,
        issuer: String,
        expiry: String,
        tlsVersion: String,
        isVulnerable: Boolean,
        vulnerabilities: List<String>
    ): String {
        val sb = StringBuilder()
        sb.appendLine("🔒 تست امنیت MITM")
        sb.appendLine()
        sb.appendLine("✅ اتصال امن: بله (HTTPS)")
        sb.appendLine("📜 گواهی SSL: ${if (certValid) "معتبر" else "نامعتبر"}")
        sb.appendLine("🏢 صادرکننده: $issuer")
        sb.appendLine("📅 انقضا: $expiry")
        sb.appendLine("🔐 نسخه TLS: $tlsVersion")
        sb.appendLine()

        if (isVulnerable) {
            sb.appendLine("⚠️ آسیب‌پذیری‌های یافت شده:")
            vulnerabilities.forEach { v ->
                sb.appendLine("  • $v")
            }
        } else {
            sb.appendLine("✅ هیچ آسیب‌پذیری یافت نشد")
        }

        return sb.toString()
    }
}
