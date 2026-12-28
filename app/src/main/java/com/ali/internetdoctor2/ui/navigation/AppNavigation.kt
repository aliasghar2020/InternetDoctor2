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
        // صفحه اصلی با Bottom Navigation
        composable("main", enterTransition = { fadeIn() }, exitTransition = { fadeOut() }) {
            MainTabScreen(viewModel = viewModel, navController = navController)
        }

        // نتایج آنالیز
        composable(
            "result",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            ResultScreen(viewModel = viewModel, navController = navController)
        }

        // تاریخچه
        composable(
            "history",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            HistoryScreen(viewModel = viewModel, navController = navController)
        }

        // نمودار
        composable(
            "chart",
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            ChartScreen(viewModel = viewModel, navController = navController)
        }

        // نقشه سرورها
        composable(
            "server_map",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            ServerMapScreen(viewModel = viewModel, navController = navController)
        }

        // لیست مودم‌ها
        composable(
            "modem_list",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            ModemListScreen(navController = navController)
        }

        // پنل مودم (WebView)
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

        // راهنمای برنامه
        composable(
            "guide",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            GuideScreen(navController = navController)
        }

        // تست‌های پیشرفته
        composable(
            "advanced",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            AdvancedScreen(viewModel = viewModel, navController = navController)
        }

        // حالت گیمر
        composable(
            "gamer",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            GamerScreen(navController = navController)
        }

        // بهینه‌ساز مودم
        composable(
            "modem_optimizer",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            ModemOptimizerScreen(navController = navController, viewModel = viewModel)
        }

        // کنترل دستگاه‌ها
        composable(
            "device_control",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            DeviceControlScreen(viewModel = viewModel, navController = navController)
        }

        // تنظیمات
        composable(
            "settings",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            SettingsScreen(navController = navController)
        }

        // مقایسه ISP
        composable(
            "isp_comparison",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            IspComparisonScreen(viewModel = viewModel, navController = navController)
        }

        // نقشه کیفیت
        composable(
            "quality_map",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            QualityMapScreen(viewModel = viewModel, navController = navController)
        }

        // تست امنیت
        composable(
            "security_test",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            SecurityTestScreen(navController = navController)
        }

        // نسخه Pro
        composable(
            "pro_features",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            ProFeaturesScreen(navController = navController)
        }

        // IP من
        composable(
            "ip_info",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            IpInfoScreen(navController = navController)
        }

        // تغییر DNS
        composable(
            "dns_changer",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            DnsChangerScreen(navController = navController)
        }

        // اسکن کانال WiFi
        composable(
            "wifi_scanner",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            WifiScannerScreen(viewModel = viewModel, navController = navController)
        }

        // راهنمای مودم
        composable(
            "modem_guide",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            ModemGuideScreen(navController = navController)
        }

        // شماره تماس ISP
        composable(
            "isp_contacts",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            IspContactsScreen(navController = navController)
        }

        // مقایسه قبل و بعد
        composable(
            "before_after",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            BeforeAfterTestScreen(viewModel = viewModel, navController = navController)
        }

        // تست Throttling
        composable(
            "throttling_test",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            ThrottlingTestScreen(navController = navController)
        }

        // Traceroute
        composable(
            "traceroute",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            TracerouteScreen(navController = navController)
        }

        // تست VoIP
        composable(
            "voip_test",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            VoipTestScreen(navController = navController)
        }

        // تست Streaming
        composable(
            "streaming_test",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            StreamingTestScreen(navController = navController)
        }

        // تست MITM
        composable(
            "mitm_test",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            MitmTestScreen(navController = navController)
        }

        // داشبورد آمار
        composable(
            "dashboard",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            DashboardScreen(viewModel = viewModel, navController = navController)
        }

        // دستاوردها
        composable(
            "achievements",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            AchievementsScreen(navController = navController)
        }

        // ✅ ✅ ✅ انتخاب سرور تست
        composable(
            "server_selection",
            enterTransition = { slideInHorizontally { it } },
            exitTransition = { slideOutHorizontally { -it } }
        ) {
            ServerSelectionScreen(viewModel = viewModel, navController = navController)
        }
    }
}
