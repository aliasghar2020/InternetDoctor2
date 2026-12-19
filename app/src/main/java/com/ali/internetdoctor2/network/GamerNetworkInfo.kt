package com.ali.internetdoctor2.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

data class GameServer(
    val name: String,
    val host: String,
    val port: Int,
    val region: String,
    val game: String
)

data class GamerTestResult(
    val gameResults: List<GamePingResult>,
    val gamingScore: Int,
    val bestDns: String,
    val bestDnsPing: Long,
    val natType: NATType,
    val recommendations: List<String>,
    val averageJitter: Long,
    val averagePacketLoss: Double,
    val bestServer: String,
    val worstServer: String
)

data class GamePingResult(
    val gameName: String,
    val ping: Long,
    val jitter: Long,
    val packetLoss: Double,
    val status: String,
    val serverName: String,
    val serverRegion: String
)

class GamerNetworkInfo {

    private val gameServers = listOf(
        GameServer("PUBG Mobile - Asia", "13.210.20.33", 17500, "Asia", "PUBG Mobile"),
        GameServer("PUBG Mobile - Europe", "52.58.127.100", 17500, "Europe", "PUBG Mobile"),
        GameServer("PUBG Mobile - Middle East", "13.113.132.100", 17500, "Middle East", "PUBG Mobile"),
        GameServer("COD Mobile - Global", "13.107.246.10", 3074, "Global", "Call of Duty Mobile"),
        GameServer("COD Mobile - Asia", "40.118.130.100", 3074, "Asia", "Call of Duty Mobile"),
        GameServer("Fortnite - EU", "13.224.166.100", 7777, "Europe", "Fortnite"),
        GameServer("Fortnite - NA", "13.225.174.100", 7777, "North America", "Fortnite"),
        GameServer("Free Fire - Asia", "103.253.145.10", 7001, "Asia", "Free Fire"),
        GameServer("Free Fire - Global", "104.16.51.111", 7001, "Global", "Free Fire"),
        GameServer("Clash Royale - Global", "104.16.51.111", 9339, "Global", "Clash Royale"),
        GameServer("Brawl Stars - Global", "104.16.51.111", 9339, "Global", "Brawl Stars"),
        GameServer("Among Us - Global", "104.16.51.111", 22023, "Global", "Among Us"),
        GameServer("Minecraft - Global", "51.195.148.155", 25565, "Global", "Minecraft"),
        GameServer("Google DNS", "8.8.8.8", 53, "Global", "General"),
        GameServer("Cloudflare DNS", "1.1.1.1", 53, "Global", "General")
    )

    private val dnsServers = listOf(
        "1.1.1.1" to "Cloudflare",
        "8.8.8.8" to "Google",
        "208.67.222.222" to "OpenDNS",
        "9.9.9.9" to "Quad9",
        "185.228.168.9" to "Shecan (Iran)",
        "185.51.200.2" to "Electro (Iran)",
        "78.157.42.100" to "Radar Game (Iran)"
    )

    suspend fun runGamerTest(): GamerTestResult = withContext(Dispatchers.IO) {
        val gameResults = gameServers.map { server ->
            val pingTimes = mutableListOf<Long>()
            val attempts = 5
            var successCount = 0

            repeat(attempts) {
                try {
                    val start = System.currentTimeMillis()
                    val socket = Socket()
                    socket.connect(InetSocketAddress(server.host, server.port), 3000)
                    pingTimes.add(System.currentTimeMillis() - start)
                    socket.close()
                    successCount++
                } catch (e: Exception) { }
            }

            val avgPing = if (pingTimes.isNotEmpty()) pingTimes.sum() / pingTimes.size else 999L
            val packetLoss = ((attempts - successCount) * 100.0) / attempts

            val jitter = if (pingTimes.size > 1) {
                val diffs = pingTimes.zipWithNext { a, b -> kotlin.math.abs(a - b) }
                diffs.sum() / diffs.size
            } else 0L

            val status = when {
                avgPing < 50 && packetLoss < 1 -> "excellent"
                avgPing < 100 && packetLoss < 3 -> "good"
                avgPing < 150 && packetLoss < 5 -> "fair"
                else -> "poor"
            }

            GamePingResult(
                gameName = server.game,
                ping = avgPing,
                jitter = jitter,
                packetLoss = packetLoss,
                status = status,
                serverName = server.name,
                serverRegion = server.region
            )
        }

        val validResults = gameResults.filter { it.ping < 999 }
        val avgPing = if (validResults.isNotEmpty()) validResults.map { it.ping }.average() else 999.0
        val avgJitter = if (validResults.isNotEmpty()) validResults.map { it.jitter }.average().toLong() else 0L
        val avgPacketLoss = if (validResults.isNotEmpty()) validResults.map { it.packetLoss }.average() else 100.0

        val gamingScore = calculateGamingScore(avgPing, avgJitter, avgPacketLoss, gameResults)

        val bestServer = validResults.minByOrNull { it.ping }?.serverName ?: "نامشخص"
        val worstServer = validResults.maxByOrNull { it.ping }?.serverName ?: "نامشخص"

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
        val recommendations = generateRecommendations(avgPing, avgJitter, avgPacketLoss, natType, gameResults)

        GamerTestResult(
            gameResults = gameResults,
            gamingScore = gamingScore,
            bestDns = bestDns,
            bestDnsPing = bestDnsPing,
            natType = natType,
            recommendations = recommendations,
            averageJitter = avgJitter,
            averagePacketLoss = avgPacketLoss,
            bestServer = bestServer,
            worstServer = worstServer
        )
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
            } catch (e: Exception) { }
        }
        return if (times.isNotEmpty()) times.sum() / times.size else 999L
    }

    private fun calculateGamingScore(
        avgPing: Double,
        avgJitter: Long,
        avgPacketLoss: Double,
        results: List<GamePingResult>
    ): Int {
        val validResults = results.filter { it.ping < 999 }
        if (validResults.isEmpty()) return 20

        val pingScore = when {
            avgPing < 50 -> 100
            avgPing < 100 -> 80
            avgPing < 150 -> 60
            avgPing < 200 -> 40
            else -> 20
        }

        val jitterScore = when {
            avgJitter < 10 -> 100
            avgJitter < 30 -> 80
            avgJitter < 50 -> 60
            avgJitter < 100 -> 40
            else -> 20
        }

        val packetLossScore = when {
            avgPacketLoss < 1 -> 100
            avgPacketLoss < 3 -> 80
            avgPacketLoss < 5 -> 60
            avgPacketLoss < 10 -> 40
            else -> 20
        }

        return ((pingScore * 0.4) + (jitterScore * 0.3) + (packetLossScore * 0.3)).toInt()
    }

    private fun detectNATType(): NATType {
        return try {
            val stunServers = listOf("stun.l.google.com", "stun1.l.google.com")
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
                reachable > 0 -> NATType("Restricted Cone NAT", "⚠️ NAT متوسط")
                else -> NATType("Symmetric NAT", "❌ بدترین نوع NAT")
            }
        } catch (e: Exception) {
            NATType("نامشخص", "خطا در تشخیص")
        }
    }

    private fun generateRecommendations(
        avgPing: Double,
        avgJitter: Long,
        avgPacketLoss: Double,
        natType: NATType,
        results: List<GamePingResult>
    ): List<String> {
        val recs = mutableListOf<String>()

        if (avgPing > 100) {
            recs.add("🔌 از کابل Ethernet به جای WiFi استفاده کنید")
            recs.add("📶 به سرورهای نزدیک‌تر متصل شوید")
        }

        if (avgJitter > 30) {
            recs.add("⚡ Jitter بالا است - احتمال لگ در بازی دارید")
            recs.add("🌐 DNS سرور را به Cloudflare یا Radar Game تغییر دهید")
        }

        if (avgPacketLoss > 5) {
            recs.add("📉 Packet Loss بالا است - احتمال disconnect شدن دارید")
            recs.add("🔧 تنظیمات QoS مودم را بررسی کنید")
        }

        if (natType.type.contains("Symmetric")) {
            recs.add("🌐 UPnP را در مودم فعال کنید")
            recs.add("🔧 Port Forwarding برای بازی‌ها تنظیم کنید")
        }

        val poorGames = results.filter { it.status == "poor" && it.ping < 999 }
        if (poorGames.isNotEmpty()) {
            recs.add("⚠️ بازی‌های ${poorGames.joinToString { it.gameName }} پینگ بالا دارند")
        }

        recs.add("💡 DNS سرور را به ${if (avgPing > 80) "Radar Game یا Shecan" else "Cloudflare"} تغییر دهید")
        recs.add("🚫 هنگام بازی، دانلود و استریم را متوقف کنید")
        recs.add("🎮 حالت Gaming مودم را فعال کنید (اگر موجود است)")

        return recs
    }
}
