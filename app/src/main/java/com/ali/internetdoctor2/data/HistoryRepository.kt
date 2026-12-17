package com.ali.internetdoctor2.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class HistoryRepository(private val context: Context) {

    private val Context.dataStore by preferencesDataStore(name = "history_prefs")
    private val HISTORY_KEY = stringPreferencesKey("test_history")

    val historyFlow: Flow<List<HistoryItem>> = context.dataStore.data.map { preferences ->
        parseHistory(preferences[HISTORY_KEY] ?: "[]")
    }

    private fun parseHistory(jsonString: String): List<HistoryItem> {
        return try {
            val array = JSONArray(jsonString)
            val list = mutableListOf<HistoryItem>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    HistoryItem(
                        id = obj.optLong("id"),
                        pingMs = obj.optLong("pingMs"),
                        downloadSpeed = obj.optDouble("downloadSpeed", 0.0),
                        uploadSpeed = obj.optDouble("uploadSpeed", 0.0),
                        packetLoss = obj.optDouble("packetLoss", 0.0),
                        signalDbm = obj.optInt("signalDbm"),
                        jitterMs = obj.optLong("jitterMs"),
                        isHealthy = obj.optBoolean("isHealthy"),
                        timestamp = obj.optLong("timestamp")
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun serializeHistory(list: List<HistoryItem>): String {
        val array = JSONArray()
        list.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("pingMs", item.pingMs)
            obj.put("downloadSpeed", item.downloadSpeed)
            obj.put("uploadSpeed", item.uploadSpeed)
            obj.put("packetLoss", item.packetLoss)
            obj.put("signalDbm", item.signalDbm)
            obj.put("jitterMs", item.jitterMs)
            obj.put("isHealthy", item.isHealthy)
            obj.put("timestamp", item.timestamp)
            array.put(obj)
        }
        return array.toString()
    }

    suspend fun addItem(item: HistoryItem) {
        context.dataStore.edit { preferences ->
            val currentList = parseHistory(preferences[HISTORY_KEY] ?: "[]")
            val newList = (listOf(item) + currentList).take(20)
            preferences[HISTORY_KEY] = serializeHistory(newList)
        }
    }

    suspend fun clearHistory() {
        context.dataStore.edit { preferences ->
            preferences[HISTORY_KEY] = "[]"
        }
    }
}
