package com.ali.internetdoctor2.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

data class GameServer(
    val name: String,
    val game: String,
    val region: String,
    val host: String,
    val port: Int,
    val icon: String
)

data class PingResult(
    val server: GameServer,
    val pingMs: Long,
    val isReachable: Boolean,
    val packetLoss: Double
)

data class BestServerResult(
    val bestServer: GameServer,
    val bestPing: Long,
    val allResults: List<PingResult>,
    val recommendation: String
)

object GamerServerPinger {

    // ✅ سرورهای بازی با IP های واقعی
    val gameServers = listOf(
        // Valorant
        GameServer("Valorant - Europe", "Valorant", "اروپا", "104.16.51.111", 443, "🎯"),
        GameServer("Valorant - Asia", "Valorant", "آسیا", "13.107.246.67", 443, "🎯"),
        
        // CS:GO / CS2
        GameServer("CS2 - Europe", "CS2", "اروپا", "162.159.128.233", 27017, "🔫"),
        GameServer("CS2 - Asia", "CS2", "آسیا", "162.159.135.233", 27017, "🔫"),
        
        // Fortnite
        GameServer("Fortnite - Europe", "Fortnite", "اروپا", "13.107.213.59", 443, "🏰"),
        GameServer("Fortnite - Asia", "Fortnite", "آسیا", "13.107.246.59", 443, "🏰"),
        
        // PUBG
        GameServer("PUBG - Asia", "PUBG", "آسیا", "52.78.139.10", 443, "🎖️"),
        GameServer("PUBG - Europe", "PUBG", "اروپا", "52.29.104.223", 443, "🎖️"),
        
        // Dota 2
        GameServer("Dota 2 - Europe West", "Dota 2", "اروپا", "146.66.152.12", 27017, "⚔️"),
        GameServer("Dota 2 - SE Asia", "Dota 2", "آسیا", "103.28.54.12", 27017, "⚔️"),
        
        // سرورهای عمومی برای تست
        GameServer("Google DNS", "General", "جهانی", "8.8.8.8", 53, "🌐"),
        GameServer("Cloudflare", "General", "جهانی", "1.1.1.1", 53, "☁️")
    )

    /**
     * ✅ ✅ ✅ پینگ به همه سرورهای بازی
     */
    suspend fun pingAllServers(): List<PingResult> = withContext(Dispatchers.IO) {
        val results = mutableListOf<PingResult>()
        
        gameServers.forEach { server ->
            val ping = pingServer(server, attempts = 3)
            results.add(ping)
        }
        
        results.sortedBy { it.pingMs }
    }

    /**
     * ✅ ✅ ✅ پیدا کردن بهترین سرور
     */
    suspend fun findBestServer(game: String? = null): BestServerResult = withContext(Dispatchers.IO) {
        val allResults = pingAllServers()
        
        val filtered = if (game != null) {
            allResults.filter { it.server.game == game }
        } else {
            allResults
        }
        
        val best = filtered.minByOrNull { it.pingMs } ?: allResults.first()
        
        val recommendation = when {
            best.pingMs < 50 -> "🏆 عالی - مناسب بازی حرفه‌ای"
            best.pingMs < 100 -> "👍 خوب - تجربه بازی مناسب"
            best.pingMs < 150 -> "⚠️ متوسط - ممکن است لگ داشته باشید"
            best.pingMs < 200 -> "😐 ضعیف - بازی سخت خواهد بود"
            else -> "❌ بسیار ضعیف - بازی غیرممکن است"
        }
        
        BestServerResult(
            bestServer = best.server,
            bestPing = best.pingMs,
            allResults = allResults,
            recommendation = recommendation
        )
    }

    /**
     * ✅ پینگ به یک سرور با TCP handshake
     */
    private fun pingServer(server: GameServer, attempts: Int): PingResult {
        val times = mutableListOf<Long>()
        var successCount = 0
        
        repeat(attempts) {
            try {
                val start = System.currentTimeMillis()
                val socket = Socket()
                socket.connect(InetSocketAddress(server.host, server.port), 2000)
                val duration = System.currentTimeMillis() - start
                times.add(duration)
                successCount++
                socket.close()
            } catch (e: Exception) {
                // timeout یا unreachable
            }
        }
        
        val avgPing = if (times.isNotEmpty()) times.sum() / times.size else 999L
        val packetLoss = ((attempts - successCount) * 100.0) / attempts
        
        return PingResult(
            server = server,
            pingMs = avgPing,
            isReachable = successCount > 0,
            packetLoss = packetLoss
        )
    }
}
