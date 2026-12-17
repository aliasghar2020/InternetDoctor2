package com.ali.internetdoctor2.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ali.internetdoctor2.ui.screens.*
import com.ali.internetdoctor2.viewmodel.MainViewModel

@Composable
fun AppNavigation(viewModel: MainViewModel = viewModel()) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "main") {
        composable("main") {
            MainScreen(viewModel = viewModel, navController = navController)
        }
        composable("result") {
            ResultScreen(viewModel = viewModel, navController = navController)
        }
        composable("history") {
            HistoryScreen(viewModel = viewModel, navController = navController)
        }
        composable("chart") {
            ChartScreen(viewModel = viewModel, navController = navController)
        }
        composable("server_map") {
            ServerMapScreen(viewModel = viewModel, navController = navController)
        }
        composable("modem_list") {
            ModemListScreen(navController = navController)
        }
        composable("modem_panel/{url}") { backStackEntry ->
            // ✅ اصلاح: decode کردن URL دریافتی
            val encodedUrl = backStackEntry.arguments?.getString("url") ?: ""
            val decodedUrl = if (encodedUrl.isNotEmpty()) {
                Uri.decode(encodedUrl)
            } else {
                "http://192.168.1.1"
            }
            ModemWebViewScreen(gatewayUrl = decodedUrl)
        }
        composable("guide") {
            GuideScreen(navController = navController)
        }
    }
}
