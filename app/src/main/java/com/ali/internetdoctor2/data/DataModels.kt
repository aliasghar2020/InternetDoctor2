package com.ali.internetdoctor2.data

import kotlinx.serialization.Serializable

@Serializable
data class LineQuality(
    val pingMs: Long,
    val downloadSpeedMbps: Double,
    val uploadSpeedMbps: Double,
    val packetLossPercent: Double,
    val signalStrengthDbm: Int,
    val jitterMs: Long = 0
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

enum class TestServer(val displayName: String, val host: String, val country: String, val distanceKm: Int) {
    GOOGLE_DNS("Google DNS", "8.8.8.8", "آمریکا", 11000),
    CLOUDFLARE("Cloudflare", "1.1.1.1", "آمریکا", 11000),
    IRAN_SERVER("سرور ایران", "4.2.2.4", "ایران", 50),
    TELECOM_IR("مخابرات ایران", "192.168.1.1", "ایران", 100),
    CLOUDFLARE_EU("Cloudflare EU", "1.1.1.1", "اروپا", 4000)
}

@Serializable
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

data class ModemIp(
    val name: String,
    val ip: String
)
