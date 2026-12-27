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
fun ToolsTab(viewModel: MainViewModel, navController: NavController) {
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
                gradient = AppGradients.PurpleGradient,
                modifier = Modifier.fillMaxWidth(),
                elevation = 12.dp
            ) {
                Text("🔬 تست‌های پیشرفته", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("ابزارهای حرفه‌ای تحلیل شبکه", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
            }
        }

        // بخش ۱: تست‌های امنیتی
        Text("🛡️ امنیت", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        ToolCard(
            icon = Icons.Default.Speed,
            title = "تست Throttling",
            subtitle = "تشخیص محدودیت ISP",
            color = AppColors.Warning,
            onClick = { navController.navigate("throttling_test") }
        )

        ToolCard(
            icon = Icons.Default.Security,
            title = "تست MITM",
            subtitle = "بررسی حملات مرد میانی",
            color = AppColors.Error,
            onClick = { navController.navigate("mitm_test") }
        )

        // بخش ۲: تست‌های کیفیت
        Text("📡 کیفیت", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        ToolCard(
            icon = Icons.Default.Map,
            title = "Traceroute",
            subtitle = "مسیریابی تا سرور",
            color = AppColors.Teal,
            onClick = { navController.navigate("traceroute") }
        )

        ToolCard(
            icon = Icons.Default.Phone,
            title = "تست VoIP",
            subtitle = "کیفیت تماس اینترنتی",
            color = AppColors.Purple,
            onClick = { navController.navigate("voip_test") }
        )

        ToolCard(
            icon = Icons.Default.PlayCircle,
            title = "تست Streaming",
            subtitle = "کیفیت پخش ویدیو",
            color = AppColors.Pink,
            onClick = { navController.navigate("streaming_test") }
        )

        // بخش ۳: ابزارهای مودم
        Text("📡 مودم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        ToolCard(
            icon = Icons.Default.Language,
            title = "پنل مودم",
            subtitle = "دسترسی به تنظیمات",
            color = Color(0xFF673AB7),
            onClick = { navController.navigate("modem_list") }
        )

        ToolCard(
            icon = Icons.Default.Devices,
            title = "کنترل دستگاه‌ها",
            subtitle = "قطع اینترنت بقیه",
            color = Color(0xFFE91E63),
            onClick = { navController.navigate("device_control") }
        )

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun ToolCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(80.dp),
        shape = AppShapes.CardShape,
        color = color.copy(alpha = 0.08f),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = AppShapes.CardShape,
                color = color.copy(alpha = 0.2f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = color, modifier = Modifier.size(28.dp))
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(
                Icons.Default.ChevronRight,
                null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
