package com.ali.internetdoctor2.data

data class DiagnosisResult(
    val isHealthy: Boolean,
    val summary: String,
    val quality: LineQuality?,
    val suggestedSettings: ModemSettings?,
    val timestamp: Long = System.currentTimeMillis()
)

data class LineQuality(
    val pingMs: Long,
    val downloadSpeedMbps: Double,
    val uploadSpeedMbps: Double,
    val packetLossPercent: Double,
    val signalStrengthDbm: Int,
    val jitterMs: Long
)

data class ModemSettings(
    val channel: Int,
    val channelWidth: String,
    val mimoMode: String,
    val wirelessMode: String
)

enum class ConnectionType { WIFI, MOBILE, ETHERNET, UNKNOWN }

enum class TestServer(val displayName: String, val host: String) {
    GOOGLE_DNS("Google DNS", "8.8.8.8"),
    CLOUDFLARE("Cloudflare", "1.1.1.1")
}

data class HistoryItem(
    val id: Long,
    val pingMs: Long,
    val downloadSpeed: Double,
    val uploadSpeed: Double,
    val packetLoss: Double,
    val signalDbm: Int,
    val jitterMs: Long,
    val isHealthy: Boolean,
    val timestamp: Long
)
