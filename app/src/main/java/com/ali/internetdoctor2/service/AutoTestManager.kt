package com.ali.internetdoctor2.service

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.autoTestDataStore by preferencesDataStore(name = "auto_test_prefs")

object AutoTestManager {

    private val KEY_ENABLED = booleanPreferencesKey("auto_test_enabled")
    private val KEY_INTERVAL = intPreferencesKey("auto_test_interval")

    fun enableAutoTest(context: Context, intervalMinutes: Int = 30) {
        runBlocking {
            context.autoTestDataStore.edit { prefs ->
                prefs[KEY_ENABLED] = true
                prefs[KEY_INTERVAL] = intervalMinutes
            }
        }
        // ✅ ✅ ✅ استفاده از WorkManager به جای AlarmManager
        AutoTestWorker.startAutoTest(context, intervalMinutes)
    }

    fun disableAutoTest(context: Context) {
        runBlocking {
            context.autoTestDataStore.edit { prefs ->
                prefs[KEY_ENABLED] = false
            }
        }
        // ✅ ✅ ✅ توقف WorkManager
        AutoTestWorker.stopAutoTest(context)
    }

    fun isAutoTestEnabled(context: Context): Boolean {
        return runBlocking {
            context.autoTestDataStore.data
                .map { prefs -> prefs[KEY_ENABLED] ?: false }
                .first()
        }
    }

    fun getIntervalMinutes(context: Context): Int {
        return runBlocking {
            context.autoTestDataStore.data
                .map { prefs -> prefs[KEY_INTERVAL] ?: 30 }
                .first()
        }
    }
}
