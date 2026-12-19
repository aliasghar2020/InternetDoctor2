package com.ali.internetdoctor2.utils

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object ThemeManager {

    enum class ThemeMode {
        LIGHT, DARK, SYSTEM
    }

    private const val PREFS_NAME = "theme_prefs"
    private const val KEY_THEME = "theme_mode"

    private val _currentTheme = MutableStateFlow(ThemeMode.SYSTEM)
    val currentTheme: StateFlow<ThemeMode> = _currentTheme

    /**
     * بارگذاری تم ذخیره‌شده
     */
    fun loadTheme(context: Context): ThemeMode {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val themeName = prefs.getString(KEY_THEME, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name
        val theme = try {
            ThemeMode.valueOf(themeName)
        } catch (e: Exception) {
            ThemeMode.SYSTEM
        }
        _currentTheme.value = theme
        applyTheme(theme)
        return theme
    }

    /**
     * ذخیره و اعمال تم
     */
    fun setTheme(context: Context, theme: ThemeMode) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_THEME, theme.name).apply()
        _currentTheme.value = theme
        applyTheme(theme)
    }

    /**
     * اعمال تم به کل برنامه
     */
    private fun applyTheme(theme: ThemeMode) {
        val nightMode = when (theme) {
            ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
            ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(nightMode)
    }

    /**
     * گرفتن نام نمایشی تم
     */
    fun getThemeDisplayName(theme: ThemeMode): String {
        return when (theme) {
            ThemeMode.LIGHT -> "روشن ☀️"
            ThemeMode.DARK -> "تاریک 🌙"
            ThemeMode.SYSTEM -> "سیستم 📱"
        }
    }
}
