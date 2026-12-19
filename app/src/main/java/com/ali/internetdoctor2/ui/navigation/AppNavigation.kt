// ✅ مسیر جدید: تست امنیت
composable("security_test",
    enterTransition = { slideInHorizontally { it } },
    exitTransition = { slideOutHorizontally { -it } }) {
    SecurityTestScreen(navController = navController)
}
// ✅ مسیر جدید: نسخه Pro
composable("pro_features",
    enterTransition = { slideInHorizontally { it } },
    exitTransition = { slideOutHorizontally { -it } }) {
    ProFeaturesScreen(navController = navController)
}
