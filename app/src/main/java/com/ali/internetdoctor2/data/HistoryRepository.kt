package com.ali.internetdoctor2.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class HistoryRepository(private val context: Context) {
    
    private val Context.dataStore by preferencesDataStore(name = "history_prefs")
    private val HISTORY_KEY = stringPreferencesKey("test_history")
    private val json = Json { ignoreUnknownKeys = true }
    
    val historyFlow: Flow<List<HistoryItem>> = context.dataStore.data.map { preferences ->
        val jsonString = preferences[HISTORY_KEY] ?: "[]"
        try {
            json.decodeFromString<List<HistoryItem>>(jsonString)
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun addItem(item: HistoryItem) {
        context.dataStore.edit { preferences ->
            val currentList = try {
                val jsonString = preferences[HISTORY_KEY] ?: "[]"
                json.decodeFromString<List<HistoryItem>>(jsonString)
            } catch (e: Exception) {
                emptyList()
            }
            val newList = (listOf(item) + currentList).take(20)
            preferences[HISTORY_KEY] = json.encodeToString(newList)
        }
    }
    
    suspend fun clearHistory() {
        context.dataStore.edit { preferences ->
            preferences[HISTORY_KEY] = "[]"
        }
    }
}
