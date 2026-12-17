package com.ali.internetdoctor2

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.ali.internetdoctor2.ui.navigation.AppNavigation
import com.ali.internetdoctor2.ui.screens.SplashScreen
import com.ali.internetdoctor2.utils.LanguageManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ رنگ نوار وضعیت آبی تیره
        window.statusBarColor = Color.parseColor("#003d7a")

        val savedLang = LanguageManager.getLanguage(this)
        LanguageManager.applyLanguage(this, savedLang)

        setContent {
            val isDark = isSystemInDarkTheme()
            val colorScheme = if (isDark) darkColorScheme() else lightColorScheme()
            var showSplash by remember { mutableStateOf(true) }

            // ✅ فونت Vazirmatn
            val vazirFontFamily = FontFamily(
                Font(R.font.vazirmatn_regular, FontWeight.Normal),
                Font(R.font.vazirmatn_regular, FontWeight.Light),
                Font(R.font.vazirmatn_regular, FontWeight.Medium),
                Font(R.font.vazirmatn_bold, FontWeight.Bold),
                Font(R.font.vazirmatn_bold, FontWeight.Black)
            )

            MaterialTheme(colorScheme = colorScheme) {
                // ✅ اعمال فونت به کل برنامه
                CompositionLocalProvider(
                    LocalTextStyle provides LocalTextStyle.current.copy(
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
}
