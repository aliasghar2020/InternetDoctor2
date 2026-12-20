package com.ali.internetdoctor2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey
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
