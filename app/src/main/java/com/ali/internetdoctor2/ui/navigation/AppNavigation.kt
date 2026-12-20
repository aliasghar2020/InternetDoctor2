package com.ali.internetdoctor2.ui.navigation

import android.net.Uri
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ali.internetdoctor2.ui.screens.*
import com.ali.internetdoctor2.viewmodel.MainViewModel

@Composable
fun AppNavigation(viewModel: MainViewModel = viewModel()) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "main") {
        composable("main", enterTransition = { fadeIn() }, exitTransition = { fadeOut() }) {
            MainScreen(viewModel = viewModel, navController = navController)
        }
        composable("result", enterTransition = { slideInHorizontally { it } }, exitTransition = { slideOutHorizontally { -it } }) {
            ResultScreen(viewModel = viewModel, navController = navController)
        }
        composable("history", enterTransition = { slideInHorizontally { it } }, exitTransition = { slideOutHorizontally { -it } }) {
            HistoryScreen(viewModel = viewModel, navController = navController)
        }
        composable("chart", enterTransition = { fadeIn() }, exitTransition = { fadeOut() }) {
            ChartScreen(viewModel = viewModel, navController = navController)
        }
        composable("server_map", enterTransition = { slideInHorizontally { it } }, exitTransition = { slideOutHorizontally { -it } }) {
            ServerMapScreen(viewModel = viewModel, navController = navController)
        }
        composable("modem_list", enterTransition = { slideInHorizontally { it } }, exitTransition = { slideOutHorizontally { -it } }) {
            ModemListScreen(navController = navController)
        }
        composable(
            route = "modem_panel/{url}",
            arguments = listOf(navArgument("url") {
                type = NavType.StringType
                defaultValue = "http%3A%2F%2F192.168.1.1"
            })
        ) { backStackEntry ->
            val encodedUrl = backStackEntry.arguments?.getString("url") ?: ""
            val decodedUrl = try {
                Uri.decode(encodedUrl)
            } catch (e: Exception) {
                "http://192.168.1.1"
            }
            ModemWebViewScreen(gatewayUrl = decodedUrl, navController = navController)
        }
        composable("guide", enterTransition = { slideInHorizontally { it } }, exitTransition = { slideOutHorizontally { -it } }) {
            GuideScreen(navController = navController)
        }
        composable("advanced", enterTransition = { slideInHorizontally { it } }, exitTransition = { slideOutHorizontally { -it } }) {
            AdvancedScreen(viewModel = viewModel, navController = navController)
        }
        composable("gamer", enterTransition = { slideInHorizontally { it } }, exitTransition = { slideOutHorizontally { -it } }) {
            GamerScreen(navController = navController)
        }
        composable("modem_optimizer", enterTransition = { slideInHorizontally { it } }, exitTransition = { slideOutHorizontally { -it } }) {
            ModemOptimizerScreen(navController = navController)
        }
        composable("device_control", enterTransition = { slideInHorizontally { it } }, exitTransition = { slideOutHorizontally { -it } }) {
            DeviceControlScreen(viewModel = viewModel, navController = navController)
        }
        composable("settings", enterTransition = { slideInHorizontally { it } }, exitTransition = { slideOutHorizontally { -it } }) {
            SettingsScreen(navController = navController)
        }
        composable("isp_comparison", enterTransition = { slideInHorizontally { it } }, exitTransition = { slideOutHorizontally { -it } }) {
            IspComparisonScreen(viewModel = viewModel, navController = navController)
        }
        composable("quality_map", enterTransition = { slideInHorizontally { it } }, exitTransition = { slideOutHorizontally { -it } }) {
            QualityMapScreen(viewModel = viewModel, navController = navController)
        }
        composable("security_test", enterTransition = { slideInHorizontally { it } }, exitTransition = { slideOutHorizontally { -it } }) {
            SecurityTestScreen(navController = navController)
        }
        composable("pro_features", enterTransition = { slideInHorizontally { it } }, exitTransition = { slideOutHorizontally { -it } }) {
            ProFeaturesScreen(navController = navController)
        }
        // ✅ ✅ ✅ مسیر جدید: IP من
        composable("ip_info", enterTransition = { slideInHorizontally { it } }, exitTransition = { slideOutHorizontally { -it } }) {
            IpInfoScreen(navController = navController)
        }
    }
}
