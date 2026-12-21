package com.ali.internetdoctor2.utils

import android.content.Context
import android.content.SharedPreferences

object ThemeManager {

    enum class ThemeMode {
        LIGHT, DARK, SYSTEM
    }

    private const val PREFS_NAME = "theme_prefs"
    private const val KEY_THEME = "theme_mode"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun loadTheme(context: Context): ThemeMode {
        val mode = getPrefs(context).getString(KEY_THEME, ThemeMode.SYSTEM.name)
        return try {
            ThemeMode.valueOf(mode ?: ThemeMode.SYSTEM.name)
        } catch (e: Exception) {
            ThemeMode.SYSTEM
        }
    }

    fun setTheme(context: Context, mode: ThemeMode) {
        getPrefs(context).edit().putString(KEY_THEME, mode.name).apply()
    }

    fun getLanguage(context: Context): String {
        return context.getSharedPreferences("lang_prefs", Context.MODE_PRIVATE)
            .getString("language", "fa") ?: "fa"
    }

    fun setLanguage(context: Context, lang: String) {
        context.getSharedPreferences("lang_prefs", Context.MODE_PRIVATE)
            .edit().putString("language", lang).apply()
    }
}
