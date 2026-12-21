package com.ali.internetdoctor2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.ali.internetdoctor2.ui.navigation.AppNavigation
import com.ali.internetdoctor2.ui.theme.InternetDoctorTheme
import com.ali.internetdoctor2.utils.ThemeManager
import com.ali.internetdoctor2.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            val viewModel: MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
            val themeMode by viewModel.themeMode.collectAsState()
            
            // ✅ ✅ ✅ تعیین darkTheme بر اساس ThemeMode
            val systemDark = isSystemInDarkTheme()
            val isDark = when (themeMode) {
                ThemeManager.ThemeMode.LIGHT -> false
                ThemeManager.ThemeMode.DARK -> true
                ThemeManager.ThemeMode.SYSTEM -> systemDark
            }
            
            InternetDoctorTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(viewModel = viewModel)
                }
            }
        }
    }
}
