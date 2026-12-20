package com.ali.internetdoctor2.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkRequest
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class DnsServer(
    val name: String,
    val primary: String,
    val secondary: String,
    val description: String,
    val isPrivate: Boolean = false
)

object DnsManager {

    // ✅ لیست DNS های سریع و امن
    val dnsServers = listOf(
        DnsServer("Cloudflare", "1.1.1.1", "1.1.0.0", "سریع‌ترین DNS جهان", true),
        DnsServer("Google", "8.8.8.8", "8.8.4.4", "مطمئن‌ترین DNS", true),
        DnsServer("Quad9", "9.9.9.9", "149.112.112.112", "امنیت بالا", true),
        DnsServer("OpenDNS", "208.67.222.222", "208.67.220.220", "فیلترینگ محتوا"),
        DnsServer("Shecan", "178.22.122.100", "185.51.200.2", "دور زدن تحریم‌ها (ایران)", true),
        DnsServer("Radar Game", "10.202.10.10", "10.202.10.11", "بهینه برای بازی (ایران)", true),
        DnsServer("Electro", "78.157.42.100", "78.157.42.101", "دور زدن تحریم (ایران)", true),
        DnsServer("پیش‌فرض ISP", "", "", "DNS فعلی اپراتور شما")
    )

    /**
     * ✅ تغییر DNS گوشی با Private DNS (Android 9+)
     */
    suspend fun setPrivateDns(context: Context, hostname: String): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val resolver = context.contentResolver
                android.provider.Settings.Global.putString(
                    resolver,
                    "private_dns_mode",
                    "hostname"
                )
                android.provider.Settings.Global.putString(
                    resolver,
                    "private_dns_specifier",
                    hostname
                )
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    /**
     * ✅ خاموش کردن Private DNS
     */
    suspend fun disablePrivateDns(context: Context): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val resolver = context.contentResolver
                android.provider.Settings.Global.putString(
                    resolver,
                    "private_dns_mode",
                    "off"
                )
                android.provider.Settings.Global.putString(
                    resolver,
                    "private_dns_specifier",
                    ""
                )
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    /**
     * ✅ خواندن DNS فعلی
     */
    fun getCurrentDns(context: Context): List<String> {
        val dnsList = mutableListOf<String>()
        try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network: Network? = cm.activeNetwork
            if (network != null) {
                val lp: LinkProperties? = cm.getLinkProperties(network)
                lp?.dnsServers?.forEach { addr ->
                    addr.hostAddress?.let { dnsList.add(it) }
                }
            }
        } catch (e: Exception) { }
        return dnsList
    }

    /**
     * ✅ تبدیل DNS به hostname برای Private DNS
     */
    fun dnsToHostname(dns: DnsServer): String {
        return when (dns.name) {
            "Cloudflare" -> "1dot1dot1dot1.cloudflare-dns.com"
            "Google" -> "dns.google"
            "Quad9" -> "dns.quad9.net"
            "OpenDNS" -> "doh.opendns.com"
            "Shecan" -> "doh.shecan.ir"
            "Radar Game" -> "doh.radar.game"
            "Electro" -> "doh.electro.tm"
            else -> ""
        }
    }
}
