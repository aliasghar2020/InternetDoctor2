package com.ali.internetdoctor2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.ali.internetdoctor2.ui.navigation.AppNavigation
import com.ali.internetdoctor2.ui.theme.InternetDoctorTheme
import com.ali.internetdoctor2.utils.ThemeManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // ✅ ✅ ✅ اعمال تم ذخیره‌شده
        val savedTheme = ThemeManager.loadTheme(this)
        ThemeManager.applyTheme(savedTheme)
        
        setContent {
            InternetDoctorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}
