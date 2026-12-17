package com.ali.internetdoctor2.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

data class GameServer(
    val name: String,
    val host: String,
    val port: Int,
    val region: String
)

data class GamerTestResult(
    val gameResults: List<GamePingResult>,
    val gamingScore: Int,
    val bestDns: String,
    val bestDnsPing: Long,
    val natType: NATType,
    val recommendations: List<String>
)

data class GamePingResult(
    val gameName: String,
    val ping: Long,
    val status: String
)

data class NATType(
    val type: String,
    val description: String
)

class GamerNetworkInfo {

    private val gameServers = listOf(
        GameServer("PUBG Mobile", "52.66.132.23", 80, "Middle East"),
        GameServer("Call of Duty Mobile", "13.107.246.45", 443, "Global"),
        GameServer("Fortnite", "13.224.16.88", 443, "Europe"),
        GameServer("Free Fire", "104.16.85.20", 443, "Middle East"),
        GameServer("Clash Royale", "104.16.51.111", 443, "Global"),
        GameServer("Brawl Stars", "104.16.51.111", 443, "Global"),
        GameServer("Among Us", "104.16.132.229", 443, "Global"),
        GameServer("Minecraft", "51.195.89.58", 25565, "Europe")
    )

    private val dnsServers = listOf(
        "1.1.1.1" to "Cloudflare",
        "8.8.8.8" to "Google",
        "208.67.222.222" to "OpenDNS",
        "9.9.9.9" to "Quad9",
        "185.228.168.9" to "Shecan (Iran)"
    )

    suspend fun runGamerTest(): GamerTestResult = withContext(Dispatchers.IO) {
        val gameResults = gameServers.map { server ->
            val ping = measurePing(server.host, server.port)
            val status = when {
                ping < 50 -> "excellent"
                ping < 100 -> "good"
                ping < 150 -> "fair"
                else -> "poor"
            }
            GamePingResult(server.name, ping, status)
        }

        val avgPing = gameResults.map { it.ping }.average()
        val gamingScore = calculateGamingScore(avgPing, gameResults)

        var bestDns = "1.1.1.1"
        var bestDnsPing = 999L
        for ((dns, name) in dnsServers) {
            val ping = measurePing(dns, 53)
            if (ping < bestDnsPing) {
                bestDnsPing = ping
                bestDns = "$name ($dns)"
            }
        }

        val natType = detectNATType()
        val recommendations = generateRecommendations(avgPing, natType, gameResults)

        GamerTestResult(gameResults, gamingScore, bestDns, bestDnsPing, natType, recommendations)
    }

    private fun measurePing(host: String, port: Int): Long {
        val times = mutableListOf<Long>()
        repeat(3) {
            try {
                val start = System.currentTimeMillis()
                val socket = Socket()
                socket.connect(InetSocketAddress(host, port), 2000)
                times.add(System.currentTimeMillis() - start)
                socket.close()
            } catch (e: Exception) {
                // timeout
            }
        }
        return if (times.isNotEmpty()) times.sum() / times.size else 999L
    }

    private fun calculateGamingScore(avgPing: Double, results: List<GamePingResult>): Int {
        val pingScore = when {
            avgPing < 50 -> 100
            avgPing < 100 -> 80
            avgPing < 150 -> 60
            avgPing < 200 -> 40
            else -> 20
        }

        val excellentCount = results.count { it.status == "excellent" }
        val goodCount = results.count { it.status == "good" }
        val consistencyScore = ((excellentCount * 100 + goodCount * 75) / results.size)

        return (pingScore * 0.6 + consistencyScore * 0.4).toInt()
    }

    private fun detectNATType(): NATType {
        return try {
            val stunServers = listOf("stun.l.google.com:19302", "stun1.l.google.com:19302")
            var reachable = 0
            for (server in stunServers) {
                try {
                    val socket = Socket()
                    socket.connect(InetSocketAddress(server.split(":")[0], 19302), 3000)
                    socket.close()
                    reachable++
                } catch (e: Exception) {
                    // fail
                }
            }
            when {
                reachable == stunServers.size -> NATType("Full Cone NAT", "✅ بهترین نوع NAT - مناسب برای بازی و P2P")
                reachable > 0 -> NATType("Restricted Cone NAT", "⚠️ NAT متوسط - ممکن است در برخی بازی‌ها مشکل داشته باشید")
                else -> NATType("Symmetric NAT", "❌ بدترین نوع NAT - مشکلات زیاد در بازی و P2P")
            }
        } catch (e: Exception) {
            NATType("نامشخص", "خطا در تشخیص")
        }
    }

    private fun generateRecommendations(
        avgPing: Double,
        natType: NATType,
        results: List<GamePingResult>
    ): List<String> {
        val recs = mutableListOf<String>()

        if (avgPing > 100) {
            recs.add("🔌 از کابل Ethernet به جای WiFi استفاده کنید")
            recs.add("📶 به سرورهای نزدیک‌تر متصل شوید")
        }

        if (natType.type.contains("Symmetric")) {
            recs.add("🌐 UPnP را در مودم فعال کنید")
            recs.add("🔧 Port Forwarding برای بازی‌ها تنظیم کنید")
        }

        val poorGames = results.filter { it.status == "poor" }
        if (poorGames.isNotEmpty()) {
            recs.add("⚠️ بازی‌های ${poorGames.joinToString { it.gameName }} پینگ بالا دارند")
        }

        recs.add("💡 DNS سرور را به ${if (avgPing > 80) "Shecan یا Cloudflare" else "Cloudflare"} تغییر دهید")
        recs.add("🚫 هنگام بازی، دانلود و استریم را متوقف کنید")

        return recs
    }
}
