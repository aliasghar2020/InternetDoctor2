package com.ali.internetdoctor2.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

data class GamerTestResult(
    val game: String,
    val server: String,
    val pingMs: Long,
    val packetLoss: Double,
    val jitter: Long,
    val isPlayable: Boolean
)

class GamerNetworkInfo {

    private val gameServers = mapOf(
        "Valorant" to listOf("104.16.51.111:443", "13.107.246.67:443"),
        "CS:GO" to listOf("162.159.128.233:27017", "162.159.135.233:27017"),
        "Fortnite" to listOf("13.107.213.59:443", "13.107.246.59:443"),
        "PUBG" to listOf("52.78.139.10:443", "52.29.104.223:443"),
        "Dota 2" to listOf("146.66.152.12:27017", "103.28.54.12:27017")
    )

    suspend fun runGamerTest(): GamerTestResult = withContext(Dispatchers.IO) {
        var bestGame = "Valorant"
        var bestPing = 999L
        var bestServer = ""
        var bestPacketLoss = 0.0
        var bestJitter = 0L

        for ((game, servers) in gameServers) {
            for (server in servers) {
                val parts = server.split(":")
                val host = parts[0]
                val port = parts[1].toInt()
                
                val ping = pingServer(host, port)
                if (ping > 0 && ping < bestPing) {
                    bestPing = ping
                    bestGame = game
                    bestServer = server
                }
            }
        }

        GamerTestResult(
            game = bestGame,
            server = bestServer,
            pingMs = bestPing,
            packetLoss = bestPacketLoss,
            jitter = bestJitter,
            isPlayable = bestPing < 100
        )
    }

    private fun pingServer(host: String, port: Int): Long {
        return try {
            val start = System.currentTimeMillis()
            val socket = Socket()
            socket.connect(InetSocketAddress(host, port), 2000)
            val dur = System.currentTimeMillis() - start
            socket.close()
            dur
        } catch (e: Exception) {
            -1
        }
    }
}
