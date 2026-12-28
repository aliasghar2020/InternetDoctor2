package com.ali.internetdoctor2.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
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
        // ✅ استفاده از AlarmManager (روش قبلی که کار می‌کرد)
        scheduleAutoTest(context, intervalMinutes)
    }

    fun disableAutoTest(context: Context) {
        runBlocking {
            context.autoTestDataStore.edit { prefs ->
                prefs[KEY_ENABLED] = false
            }
        }
        cancelAutoTest(context)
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

    // ✅ ✅ ✅ زمان‌بندی با AlarmManager
    private fun scheduleAutoTest(context: Context, intervalMinutes: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AutoTestReceiver::class.java)
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            else
                PendingIntent.FLAG_UPDATE_CURRENT
        )

        val intervalMillis = intervalMinutes * 60 * 1000L

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                System.currentTimeMillis() + intervalMillis,
                pendingIntent
            )
        } else {
            alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                System.currentTimeMillis() + intervalMillis,
                intervalMillis,
                pendingIntent
            )
        }
    }

    // ✅ ✅ ✅ لغو زمان‌بندی
    private fun cancelAutoTest(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AutoTestReceiver::class.java)
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            else
                PendingIntent.FLAG_UPDATE_CURRENT
        )

        alarmManager.cancel(pendingIntent)
    }
}
