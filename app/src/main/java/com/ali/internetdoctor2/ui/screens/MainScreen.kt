// ========== کارت‌های جدید: امنیت و Pro ==========
AnimatedCard(index = 7) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        QuickActionCard(
            icon = Icons.Default.Shield,
            title = "تست امنیت",
            subtitle = "بررسی امنیت شبکه",
            gradient = AppGradients.ErrorGradient,
            modifier = Modifier.weight(1f),
            onClick = { navController.navigate("security_test") }
        )
        QuickActionCard(
            icon = Icons.Default.Star,
            title = "نسخه Pro",
            subtitle = "ویژگی‌های پیشرفته",
            gradient = AppGradients.WarningGradient,
            modifier = Modifier.weight(1f),
            onClick = { navController.navigate("pro_features") }
        )
    }
}
