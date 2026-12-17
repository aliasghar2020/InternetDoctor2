package com.ali.internetdoctor2.data

import kotlinx.serialization.Serializable

@Serializable
data class LineQuality(
    val pingMs: Long,
    val downloadSpeedMbps: Double,
    val packetLossPercent: Double,
    val signalStrengthDbm: Int
)

data class ModemSettings(
    val channel: Int,
    val channelWidth: String,
    val mimoMode: String,
    val wirelessMode: String
)

data class DiagnosisResult(
    val isHealthy: Boolean,
    val summary: String,
    val quality: LineQuality?,
    val suggestedSettings: ModemSettings?,
    val timestamp: Long = System.currentTimeMillis()
)

enum class ConnectionType {
    WIFI, MOBILE_DATA
}

enum class TestServer(val displayName: String, val host: String) {
    GOOGLE_DNS("Google DNS (8.8.8.8)", "8.8.8.8"),
    CLOUDFLARE("Cloudflare (1.1.1.1)", "1.1.1.1"),
    IRAN_SERVER("سرور ایران (4.2.2.4)", "4.2.2.4")
}

@Serializable
data class HistoryItem(
    val id: Long,
    val pingMs: Long,
    val downloadSpeed: Double,
    val packetLoss: Double,
    val signalDbm: Int,
    val isHealthy: Boolean,
    val timestamp: Long
)

data class ModemIp(
    val name: String,
    val ip: String
)
