package com.ali.internetdoctor2.service

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

object AutoTestManager {

    private const val PREFS_NAME = "auto_test_prefs"
    private const val KEY_ENABLED = "auto_test_enabled"
    private const val KEY_INTERVAL = "auto_test_interval_minutes"

    /**
     * فعال‌سازی تست خودکار
     */
    fun enableAutoTest(context: Context, intervalMinutes: Int = 30) {
        savePreference(context, KEY_ENABLED, true)
        savePreference(context, KEY_INTERVAL, intervalMinutes)
        scheduleWork(context, intervalMinutes)
    }

    /**
     * غیرفعال‌سازی تست خودکار
     */
    fun disableAutoTest(context: Context) {
        savePreference(context, KEY_ENABLED, false)
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork(SpeedTestWorker.WORK_NAME)
    }

    /**
     * بررسی وضعیت فعال بودن
     */
    fun isAutoTestEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_ENABLED, false)
    }

    /**
     * گرفتن فاصله زمانی
     */
    fun getIntervalMinutes(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_INTERVAL, 30)
    }

    /**
     * زمان‌بندی کار
     */
    private fun scheduleWork(context: Context, intervalMinutes: Int) {
        val workManager = WorkManager.getInstance(context)

        // لغو کار قبلی
        workManager.cancelUniqueWork(SpeedTestWorker.WORK_NAME)

        // ساخت درخواست کار
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val workRequest = PeriodicWorkRequestBuilder<SpeedTestWorker>(
            intervalMinutes.toLong(), TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .setBackoffCriteria(
                BackoffPolicy.LINEAR,
                10, TimeUnit.MINUTES
            )
            .build()

        // زمان‌بندی
        workManager.enqueueUniquePeriodicWork(
            SpeedTestWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.REPLACE,
            workRequest
        )
    }

    private fun savePreference(context: Context, key: String, value: Any) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        with(prefs.edit()) {
            when (value) {
                is Boolean -> putBoolean(key, value)
                is Int -> putInt(key, value)
                is String -> putString(key, value)
            }
            apply()
        }
    }
}
