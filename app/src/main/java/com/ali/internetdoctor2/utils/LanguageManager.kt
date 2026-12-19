package com.ali.internetdoctor2.utils

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import java.util.Locale

object LanguageManager {

    private const val PREFS_NAME = "language_prefs"
    private const val KEY_LANGUAGE = "app_language"
    const val LANG_FA = "fa"
    const val LANG_EN = "en"

    fun getLanguage(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LANGUAGE, LANG_FA) ?: LANG_FA
    }

    fun setLanguage(context: Context, lang: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE, lang).apply()
        applyLanguage(context, lang)
        // ✅ force recreate برای اعمال فوری
        (context as? Activity)?.recreate()
    }

    fun applyLanguage(context: Context, lang: String) {
        val locale = Locale(lang)
        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            config.setLayoutDirection(locale)
        }

        context.resources.updateConfiguration(config, context.resources.displayMetrics)
    }

    fun isEnglish(context: Context): Boolean {
        return getLanguage(context) == LANG_EN
    }

    /**
     * ✅ برگرداندن رشته ترجمه‌شده بر اساس زبان فعلی
     */
    fun tr(context: Context, fa: String, en: String): String {
        return if (isEnglish(context)) en else fa
    }
}
