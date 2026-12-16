package com.ali.internetdoctor2.data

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
    val suggestedSettings: ModemSettings?
)

enum class ConnectionType {
    WIFI, MOBILE_DATA
}
