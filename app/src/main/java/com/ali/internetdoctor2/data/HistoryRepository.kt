package com.ali.internetdoctor2.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class HistoryRepository(private val context: Context) {

    companion object {
        private const val PREFS_NAME = "history_prefs"
        private const val KEY_HISTORY = "history_json"
        private const val MAX_ITEMS = 100
    }

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _historyFlow = MutableStateFlow<List<HistoryItem>>(emptyList())
    val historyFlow: Flow<List<HistoryItem>> = _historyFlow.asStateFlow()

    init {
        loadHistory()
    }

    private fun loadHistory() {
        try {
            val json = prefs.getString(KEY_HISTORY, "[]") ?: "[]"
            _historyFlow.value = parseHistory(json)
        } catch (e: Exception) {
            _historyFlow.value = emptyList()
        }
    }

    suspend fun addItem(item: HistoryItem) {
        try {
            val json = prefs.getString(KEY_HISTORY, "[]") ?: "[]"
            val array = JSONArray(json)
            array.put(itemToJson(item))
            if (array.length() > MAX_ITEMS) {
                array.remove(0)
            }
            prefs.edit().putString(KEY_HISTORY, array.toString()).apply()
            _historyFlow.value = parseHistory(array.toString())
        } catch (e: Exception) {
        }
    }

    suspend fun clearHistory() {
        try {
            prefs.edit().remove(KEY_HISTORY).apply()
            _historyFlow.value = emptyList()
        } catch (e: Exception) {
        }
    }

    private fun itemToJson(item: HistoryItem): JSONObject {
        return JSONObject().apply {
            put("id", item.id)
            put("ping", item.pingMs)
            put("dl", item.downloadSpeed)
            put("ul", item.uploadSpeed)
            put("loss", item.packetLoss)
            put("signal", item.signalDbm)
            put("jitter", item.jitterMs)
            put("healthy", item.isHealthy)
            put("ts", item.timestamp)
        }
    }

    private fun parseHistory(json: String): List<HistoryItem> {
        return try {
            val array = JSONArray(json)
            val list = mutableListOf<HistoryItem>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    HistoryItem(
                        id = obj.getLong("id"),
                        pingMs = obj.getLong("ping"),
                        downloadSpeed = obj.getDouble("dl"),
                        uploadSpeed = obj.getDouble("ul"),
                        packetLoss = obj.getDouble("loss"),
                        signalDbm = obj.optInt("signal", -127),
                        jitterMs = obj.getLong("jitter"),
                        isHealthy = obj.optBoolean("healthy", false),
                        timestamp = obj.getLong("ts")
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }
}
