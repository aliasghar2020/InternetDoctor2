package com.ali.internetdoctor2.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress

data class ServerPingResult(
    val server: SpeedTestServer,
    val pingMs: Long,
    val isReachable: Boolean
)

object ServerSelector {
    
    // ✅ ✅ ✅ اندازه‌گیری پینگ به یک سرور
    suspend fun pingServer(server: SpeedTestServer): ServerPingResult = withContext(Dispatchers.IO) {
        return@withContext try {
            val startTime = System.currentTimeMillis()
            val address = InetAddress.getByName(server.pingUrl.removePrefix("https://").removePrefix("http://").split("/").first())
            val reachable = address.isReachable(3000)
            val endTime = System.currentTimeMillis()
            
            val pingMs = if (reachable) endTime - startTime else Long.MAX_VALUE
            
            ServerPingResult(
                server = server,
                pingMs = pingMs,
                isReachable = reachable
            )
        } catch (e: Exception) {
            ServerPingResult(
                server = server,
                pingMs = Long.MAX_VALUE,
                isReachable = false
            )
        }
    }
    
    // ✅ ✅ ✅ پیدا کردن بهترین سرور بر اساس پینگ
    suspend fun findBestServer(servers: List<SpeedTestServer>): ServerPingResult? = withContext(Dispatchers.IO) {
        val results = servers.map { pingServer(it) }
        val reachable = results.filter { it.isReachable }
        
        if (reachable.isEmpty()) null
        else reachable.minByOrNull { it.pingMs }
    }
    
    // ✅ ✅ ✅ پیشنهاد سرور بر اساس موقعیت کاربر
    fun suggestServerForIran(): List<SpeedTestServer> {
        // ترتیب پیشنهاد برای کاربران ایرانی
        return listOf(
            SpeedTestServers.iranServers.firstOrNull { it.id == "tehran_irancell" },
            SpeedTestServers.iranServers.firstOrNull { it.id == "tehran_shatel" },
            SpeedTestServers.europeServers.firstOrNull { it.id == "istanbul_turkcell" },
            SpeedTestServers.europeServers.firstOrNull { it.id == "frankfurt_deutsche" },
            SpeedTestServers.globalServers.firstOrNull { it.id == "cloudflare_global" }
        ).filterNotNull()
    }
    
    // ✅ ✅ ✅ محاسبه فاصله تقریبی (کیلومتر)
    fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadius = 6371.0 // km
        
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        
        return earthRadius * c
    }
}
