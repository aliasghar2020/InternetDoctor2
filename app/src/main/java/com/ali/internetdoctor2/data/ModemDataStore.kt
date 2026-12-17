package com.ali.internetdoctor2.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "modem_settings")

class ModemDataStore(private val context: Context) {

    companion object {
        private val KEY_BRAND = stringPreferencesKey("modem_brand")
        private val KEY_USERNAME = stringPreferencesKey("modem_username")
        private val KEY_PASSWORD = stringPreferencesKey("modem_password")
        private val KEY_IP = stringPreferencesKey("modem_ip")
    }

    suspend fun saveModemConfig(brand: String, username: String, password: String, ip: String = "192.168.1.1") {
        context.dataStore.edit { prefs ->
            prefs[KEY_BRAND] = brand
            prefs[KEY_USERNAME] = username
            prefs[KEY_PASSWORD] = password
            prefs[KEY_IP] = ip
        }
    }

    fun getModemConfig(): Flow<ModemConfig?> {
        return context.dataStore.data.map { prefs ->
            val brand = prefs[KEY_BRAND]
            val username = prefs[KEY_USERNAME]
            val password = prefs[KEY_PASSWORD]
            val ip = prefs[KEY_IP] ?: "192.168.1.1"
            
            if (brand != null && username != null && password != null) {
                ModemConfig(brand, username, password, ip)
            } else {
                null
            }
        }
    }

    suspend fun clearModemConfig() {
        context.dataStore.edit { it.clear() }
    }
}

data class ModemConfig(
    val brand: String,
    val username: String,
    val password: String,
    val ipAddress: String = "192.168.1.1"
)
