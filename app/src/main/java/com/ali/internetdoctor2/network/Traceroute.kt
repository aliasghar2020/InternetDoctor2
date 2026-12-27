package com.ali.internetdoctor2.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress

data class TracerouteHop(
    val hopNumber: Int,
    val ipAddress: String,
    val hostName: String,
    val rtt1: Long,  // Round Trip Time 1
    val rtt2: Long,  // Round Trip Time 2
    val rtt3: Long,  // Round Trip Time 3
    val avgRtt: Long,
    val isTimeout: Boolean
)

data class TracerouteResult(
    val destination: String,
    val hops: List<TracerouteHop>,
    val totalHops: Int,
    val finalReachable: Boolean,
    val totalRtt: Long,
    val details: String
)

class Traceroute {

    suspend fun trace(destination: String, maxHops: Int = 30): TracerouteResult = withContext(Dispatchers.IO) {
        try {
            val destAddress = InetAddress.getByName(destination)
            val hops = mutableListOf<TracerouteHop>()
            var finalReachable = false

            for (ttl in 1..maxHops) {
                val hop = traceHop(destAddress, ttl)
                hops.add(hop)

                if (!hop.isTimeout && hop.ipAddress == destAddress.hostAddress) {
                    finalReachable = true
                    break
                }

                // اگر ۳ hop متوالی timeout بود، متوقف شو
                if (hops.size >= 3 && hops.takeLast(3).all { it.isTimeout }) {
                    break
                }
            }

            val totalRtt = hops.filter { !it.isTimeout }.sumOf { it.avgRtt }
            val details = buildDetails(hops, destination, finalReachable)

            TracerouteResult(
                destination = destination,
                hops = hops,
                totalHops = hops.size,
                finalReachable = finalReachable,
                totalRtt = totalRtt,
                details = details
            )
        } catch (e: Exception) {
            TracerouteResult(
                destination = destination,
                hops = emptyList(),
                totalHops = 0,
                finalReachable = false,
                totalRtt = 0,
                details = "❌ خطا: ${e.message}"
            )
        }
    }

    private fun traceHop(destAddress: InetAddress, ttl: Int): TracerouteHop {
        val rtt1 = measureRtt(destAddress, ttl)
        val rtt2 = measureRtt(destAddress, ttl)
        val rtt3 = measureRtt(destAddress, ttl)

        val avgRtt = if (rtt1 > 0 && rtt2 > 0 && rtt3 > 0) {
            (rtt1 + rtt2 + rtt3) / 3
        } else if (rtt1 > 0 && rtt2 > 0) {
            (rtt1 + rtt2) / 2
        } else if (rtt1 > 0) {
            rtt1
        } else {
            0
        }

        val isTimeout = avgRtt == 0L
        val ipAddress = if (isTimeout) "*" else destAddress.hostAddress ?: "*"
        val hostName = try {
            if (!isTimeout) InetAddress.getByName(ipAddress).hostName ?: "*" else "*"
        } catch (e: Exception) {
            "*"
        }

        return TracerouteHop(
            hopNumber = ttl,
            ipAddress = ipAddress,
            hostName = hostName,
            rtt1 = rtt1,
            rtt2 = rtt2,
            rtt3 = rtt3,
            avgRtt = avgRtt,
            isTimeout = isTimeout
        )
    }

    private fun measureRtt(destAddress: InetAddress, ttl: Int): Long {
        return try {
            val startTime = System.currentTimeMillis()
            val reachable = destAddress.isReachable(3000)
            val endTime = System.currentTimeMillis()

            if (reachable) {
                endTime - startTime
            } else {
                0
            }
        } catch (e: Exception) {
            0
        }
    }

    private fun buildDetails(hops: List<TracerouteHop>, destination: String, finalReachable: Boolean): String {
        val sb = StringBuilder()
        sb.appendLine("🗺️ Traceroute به $destination")
        sb.appendLine()
        sb.appendLine("تعداد Hop: ${hops.size}")
        sb.appendLine("دسترسی نهایی: ${if (finalReachable) "✅ بله" else "❌ خیر"}")
        sb.appendLine()

        hops.forEach { hop ->
            val status = if (hop.isTimeout) "⏱️" else "✅"
            sb.appendLine("$status Hop ${hop.hopNumber}: ${hop.ipAddress} (${hop.avgRtt}ms)")
        }

        return sb.toString()
    }
}
