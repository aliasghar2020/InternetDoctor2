package com.ali.internetdoctor2.utils

import android.content.Context
import android.content.SharedPreferences
import java.util.Locale

object LanguageManager {
    private const val PREFS_NAME = "app_prefs"
    private const val KEY_LANGUAGE = "language"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getLanguage(context: Context): String {
        return getPrefs(context).getString(KEY_LANGUAGE, "fa") ?: "fa"
    }

    fun setLanguage(context: Context, language: String) {
        getPrefs(context).edit().putString(KEY_LANGUAGE, language).apply()
        applyLanguage(context, language)
    }

    fun applyLanguage(context: Context, language: String) {
        val locale = Locale(language)
        Locale.setDefault(locale)
        val config = context.resources.configuration
        config.setLocale(locale)
        context.resources.updateConfiguration(config, context.resources.displayMetrics)
    }

    // ترجمه‌های ساده
    fun getString(context: Context, key: String): String {
        val lang = getLanguage(context)
        return when {
            lang == "en" -> getEnglishString(key)
            else -> getPersianString(key)
        }
    }

    private fun getPersianString(key: String): String {
        return when (key) {
            "app_name" -> "دکتر اینترنت ۲"
            "start_test" -> "شروع تشخیص خط و مودم"
            "analyzing" -> "در حال آنالیز..."
            "history" -> "تاریخچه"
            "chart" -> "نمودار"
            "servers" -> "سرورها"
            "guide" -> "راهنما"
            "advanced" -> "تست‌های پیشرفته"
            "modem_panel" -> "پنل مودم"
            "monitoring_on" -> "توقف مانیتورینگ پس‌زمینه"
            "monitoring_off" -> "شروع مانیتورینگ پس‌زمینه"
            "share_results" -> "اشتراک‌گذاری نتایج"
            "export_pdf" -> "خروجی PDF"
            "back" -> "بازگشت"
            "language" -> "Language / زبان"
            else -> key
        }
    }

    private fun getEnglishString(key: String): String {
        return when (key) {
            "app_name" -> "Internet Doctor 2"
            "start_test" -> "Start Network Diagnosis"
            "analyzing" -> "Analyzing..."
            "history" -> "History"
            "chart" -> "Chart"
            "servers" -> "Servers"
            "guide" -> "Guide"
            "advanced" -> "Advanced Tests"
            "modem_panel" -> "Modem Panel"
            "monitoring_on" -> "Stop Background Monitoring"
            "monitoring_off" -> "Start Background Monitoring"
            "share_results" -> "Share Results"
            "export_pdf" -> "Export PDF"
            "back" -> "Back"
            "language" -> "Language / زبان"
            else -> key
        }
    }
}
