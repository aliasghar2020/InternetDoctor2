package com.ali.internetdoctor2.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HistoryRepository(context: Context) {

    private val dao = HistoryDatabase.getDatabase(context).historyDao()

    val historyFlow: Flow<List<HistoryItem>> = dao.getAllHistory().map { entities ->
        entities.map { entity ->
            HistoryItem(
                id = entity.id,
                pingMs = entity.pingMs,
                downloadSpeed = entity.downloadSpeed,
                uploadSpeed = entity.uploadSpeed,
                packetLoss = entity.packetLoss,
                signalDbm = entity.signalDbm,
                jitterMs = entity.jitterMs,
                isHealthy = entity.isHealthy,
                timestamp = entity.timestamp
            )
        }
    }

    suspend fun addItem(item: HistoryItem) {
        dao.insert(
            HistoryEntity(
                id = item.id,
                pingMs = item.pingMs,
                downloadSpeed = item.downloadSpeed,
                uploadSpeed = item.uploadSpeed,
                packetLoss = item.packetLoss,
                signalDbm = item.signalDbm,
                jitterMs = item.jitterMs,
                isHealthy = item.isHealthy,
                timestamp = item.timestamp
            )
        )
    }

    suspend fun clearHistory() {
        dao.deleteAll()
    }

    fun getHistoryBetween(startTime: Long, endTime: Long): Flow<List<HistoryItem>> {
        return dao.getHistoryBetween(startTime, endTime).map { entities ->
            entities.map { entity ->
                HistoryItem(
                    id = entity.id,
                    pingMs = entity.pingMs,
                    downloadSpeed = entity.downloadSpeed,
                    uploadSpeed = entity.uploadSpeed,
                    packetLoss = entity.packetLoss,
                    signalDbm = entity.signalDbm,
                    jitterMs = entity.jitterMs,
                    isHealthy = entity.isHealthy,
                    timestamp = entity.timestamp
                )
            }
        }
    }
}
