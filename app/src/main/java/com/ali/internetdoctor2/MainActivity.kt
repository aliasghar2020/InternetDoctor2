package com.ali.internetdoctor2

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.ali.internetdoctor2.ui.navigation.AppNavigation
import com.ali.internetdoctor2.ui.screens.SplashScreen
import com.ali.internetdoctor2.utils.LanguageManager
import com.ali.internetdoctor2.utils.ThemeManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // ✅ استفاده از android.graphics.Color برای statusBarColor
        window.statusBarColor = android.graphics.Color.parseColor("#003d7a")
        
        val savedLang = LanguageManager.getLanguage(this)
        LanguageManager.applyLanguage(this, savedLang)

        requestRequiredPermissions()

        setContent {
            // ✅ خواندن تم از ThemeManager
            val themeMode = ThemeManager.loadTheme(this)
            val isDark = ThemeManager.isDarkMode(this)

            // ✅ تعریف رنگ‌های سفارشی با ComposeColor
            val colorScheme = if (isDark) {
                darkColorScheme(
                    primary = ComposeColor(0xFF0066CC.toInt()),
                    secondary = ComposeColor(0xFF00D4FF.toInt()),
                    tertiary = ComposeColor(0xFF7C4DFF.toInt()),
                    background = ComposeColor(0xFF121212.toInt()),
                    surface = ComposeColor(0xFF1E1E1E.toInt()),
                    surfaceVariant = ComposeColor(0xFF2C2C2C.toInt()),
                    onPrimary = ComposeColor.White,
                    onSecondary = ComposeColor.White,
                    onBackground = ComposeColor.White,
                    onSurface = ComposeColor.White,
                    onSurfaceVariant = ComposeColor(0xFFB0B0B0.toInt())
                )
            } else {
                lightColorScheme(
                    primary = ComposeColor(0xFF0066CC.toInt()),
                    secondary = ComposeColor(0xFF00D4FF.toInt()),
                    tertiary = ComposeColor(0xFF7C4DFF.toInt()),
                    background = ComposeColor(0xFFF5F5F5.toInt()),
                    surface = ComposeColor(0xFFFFFFFF.toInt()),
                    surfaceVariant = ComposeColor(0xFFE8E8F0.toInt()),
                    onPrimary = ComposeColor.White,
                    onSecondary = ComposeColor.White,
                    onBackground = ComposeColor(0xFF121212.toInt()),
                    onSurface = ComposeColor(0xFF121212.toInt()),
                    onSurfaceVariant = ComposeColor(0xFF555555.toInt())
                )
            }

            var showSplash by remember { mutableStateOf(true) }

            val vazirFontFamily = FontFamily(
                Font(R.font.vazirmatn_regular, FontWeight.Normal),
                Font(R.font.vazirmatn_regular, FontWeight.Light),
                Font(R.font.vazirmatn_regular, FontWeight.Medium),
                Font(R.font.vazirmatn_bold, FontWeight.Bold),
                Font(R.font.vazirmatn_bold, FontWeight.Black)
            )

            MaterialTheme(
                colorScheme = colorScheme,
                typography = MaterialTheme.typography
            ) {
                CompositionLocalProvider(
                    androidx.compose.material3.LocalTextStyle provides
                    androidx.compose.material3.LocalTextStyle.current.copy(
                        fontFamily = vazirFontFamily
                    )
                ) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        if (showSplash) {
                            SplashScreen(onSplashFinished = { showSplash = false })
                        } else {
                            AppNavigation()
                        }
                    }
                }
            }
        }
    }

    private fun requestRequiredPermissions() {
        val permissions = mutableListOf<String>()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            permissions.add(Manifest.permission.READ_PHONE_STATE)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                permissions.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (permissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, permissions.toTypedArray(), 100)
        }
    }
}
