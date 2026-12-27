package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsTab(viewModel: MainViewModel, navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // هدر
        AnimatedCard(index = 0) {
            GradientCard(
                gradient = AppGradients.TealGradient,
                modifier = Modifier.fillMaxWidth(),
                elevation = 12.dp
            ) {
                Text("📊 آمار و دستاوردها", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("عملکرد اینترنت شما در یک نگاه", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
            }
        }

        // ✅ کارت داشبورد
        StatActionCard(
            icon = Icons.Default.Insights,
            title = "داشبورد آمار",
            subtitle = "نمودار ۷ روز گذشته",
            color = Color(0xFF3F51B5),
            onClick = { navController.navigate("dashboard") }
        )

        // ✅ کارت دستاوردها
        StatActionCard(
            icon = Icons.Default.EmojiEvents,
            title = "دستاوردها",
            subtitle = "۱۵ جایزه برای کسب کردن",
            color = Color(0xFFFF9800),
            onClick = { navController.navigate("achievements") }
        )

        // ✅ کارت تاریخچه
        StatActionCard(
            icon = Icons.Default.History,
            title = "تاریخچه تست‌ها",
            subtitle = "همه تست‌های انجام شده",
            color = Color(0xFF795548),
            onClick = { navController.navigate("history") }
        )

        // ✅ کارت نمودار
        StatActionCard(
            icon = Icons.Default.ShowChart,
            title = "نمودار پیشرفت",
            subtitle = "روند تغییرات سرعت",
            color = Color(0xFF607D8B),
            onClick = { navController.navigate("chart") }
        )

        // ✅ کارت مقایسه
        StatActionCard(
            icon = Icons.Default.CompareArrows,
            title = "مقایسه قبل و بعد",
            subtitle = "تأثیر بهینه‌سازی",
            color = Color(0xFF4CAF50),
            onClick = { navController.navigate("before_after") }
        )

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun StatActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(90.dp),
        shape = AppShapes.CardShape,
        color = color.copy(alpha = 0.1f),
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = AppShapes.CardShape,
                color = color
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = Color.White, modifier = Modifier.size(32.dp))
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(
                Icons.Default.ChevronRight,
                null,
                tint = color,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
