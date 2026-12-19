package com.ali.internetdoctor2.network

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class ModemCandidate(
    val ip: String,
    val isReachable: Boolean,
    val httpCode: Int = 0,
    val serverHeader: String = "",
    val detectedBrand: String = ""
)

object ModemIpScanner {

    private val commonIps = listOf(
        "192.168.1.1",
        "192.168.0.1",
        "192.168.8.1",
        "192.168.100.1",
        "192.168.1.254",
        "10.0.0.1",
        "192.168.2.1",
        "tendawifi.com"
    )

    suspend fun scanModemIps(): List<ModemCandidate> = withContext(Dispatchers.IO) {
        coroutineScope {
            commonIps.map { ip ->
                async {
                    try {
                        val url = URL("http://$ip/")
                        val conn = url.openConnection() as HttpURLConnection
                        conn.connectTimeout = 2500
                        conn.readTimeout = 2500
                        conn.instanceFollowRedirects = false
                        val code = conn.responseCode
                        val server = conn.getHeaderField("Server") ?: ""
                        conn.disconnect()
                        ModemCandidate(
                            ip = ip,
                            isReachable = true,
                            httpCode = code,
                            serverHeader = server,
                            detectedBrand = detectBrandFromHeaders(ip, server)
                        )
                    } catch (e: Exception) {
                        ModemCandidate(ip = ip, isReachable = false)
                    }
                }
            }.awaitAll().filter { it.isReachable }
        }
    }

    suspend fun findGatewayIp(): String? = withContext(Dispatchers.IO) {
        try {
            val process = Runtime.getRuntime().exec("ip route")
            val output = process.inputStream.bufferedReader().readText()
            process.waitFor()
            val regex = Regex("default via (\\d+\\.\\d+\\.\\d+\\.\\d+)")
            val match = regex.find(output)
            match?.groupValues?.get(1)
        } catch (e: Exception) {
            Log.e("ModemIpScanner", "Gateway detection failed", e)
            null
        }
    }

    private fun detectBrandFromHeaders(ip: String, server: String): String {
        val lower = server.lowercase()
        return when {
            lower.contains("tp-link") -> "TP-Link"
            lower.contains("d-link") || lower.contains("dlink") -> "D-Link"
            lower.contains("zyxel") -> "Zyxel"
            lower.contains("tenda") -> "Tenda"
            lower.contains("huawei") -> "Huawei"
            lower.contains("zte") -> "ZTE"
            lower.contains("lighttpd") && ip == "192.168.1.1" -> "TP-Link"
            else -> "نامشخص"
        }
    }

    suspend fun isIpReachable(ip: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val url = URL("http://$ip/")
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 3000
            conn.readTimeout = 3000
            conn.instanceFollowRedirects = true
            val code = conn.responseCode
            conn.disconnect()
            code in 200..499
        } catch (e: Exception) {
            false
        }
    }
}
