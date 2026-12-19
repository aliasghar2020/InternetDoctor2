package com.ali.internetdoctor2.utils

import android.content.Context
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

    fun loadTheme(context: Context): ThemeMode {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val themeName = prefs.getString(KEY_THEME, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name
        val theme = try {
            ThemeMode.valueOf(themeName)
        } catch (e: Exception) {
            ThemeMode.SYSTEM
        }
        _currentTheme.value = theme
        return theme
    }

    fun setTheme(context: Context, theme: ThemeMode) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_THEME, theme.name).apply()
        _currentTheme.value = theme
    }

    fun getThemeDisplayName(theme: ThemeMode): String {
        return when (theme) {
            ThemeMode.LIGHT -> "روشن ☀️"
            ThemeMode.DARK -> "تاریک 🌙"
            ThemeMode.SYSTEM -> "سیستم 📱"
        }
    }

    /**
     * ✅ جدید: محاسبه اینکه آیا تم تاریک فعال است یا نه
     */
    fun isDarkMode(context: Context): Boolean {
        val theme = _currentTheme.value
        return when (theme) {
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
            ThemeMode.SYSTEM -> {
                // تشخیص تم سیستم
                val nightModeFlags = context.resources.configuration.uiMode and 
                    android.content.res.Configuration.UI_MODE_NIGHT_MASK
                nightModeFlags == android.content.res.Configuration.UI_MODE_NIGHT_YES
            }
        }
    }
}
