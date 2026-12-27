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
fun SettingsTab(viewModel: MainViewModel, navController: NavController) {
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
                gradient = AppGradients.WarningGradient,
                modifier = Modifier.fillMaxWidth(),
                elevation = 12.dp
            ) {
                Text("⚙️ تنظیمات", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("برنامه را شخصی‌سازی کنید", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
            }
        }

        // ✅ بخش ظاهر
        Text("🎨 ظاهر", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        SettingCard(
            icon = Icons.Default.Palette,
            title = "تم برنامه",
            subtitle = "روشن / تاریک / سیستم",
            color = AppColors.Purple,
            onClick = { navController.navigate("settings") }
        )

        // ✅ بخش عمومی
        Text("🌐 عمومی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        SettingCard(
            icon = Icons.Default.Language,
            title = "زبان",
            subtitle = "فارسی / English",
            color = AppColors.Teal,
            onClick = { navController.navigate("settings") }
        )

        SettingCard(
            icon = Icons.Default.Notifications,
            title = "اعلان‌ها",
            subtitle = "مدیریت اعلان‌های برنامه",
            color = AppColors.Warning,
            onClick = { navController.navigate("settings") }
        )

        // ✅ بخش اطلاعات
        Text("ℹ️ اطلاعات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        SettingCard(
            icon = Icons.Default.Info,
            title = "درباره برنامه",
            subtitle = "نسخه 3.0.0",
            color = AppColors.Primary,
            onClick = { navController.navigate("settings") }
        )

        SettingCard(
            icon = Icons.Default.Share,
            title = "اشتراک‌گذاری",
            subtitle = "معرفی به دوستان",
            color = AppColors.Success,
            onClick = {
                val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(android.content.Intent.EXTRA_TEXT, "برنامه دکتر اینترنت را دانلود کنید: https://cafebazaar.ir/app/com.ali.internetdoctor2")
                }
                try {
                    navController.context.startActivity(android.content.Intent.createChooser(intent, "اشتراک‌گذاری"))
                } catch (e: Exception) { }
            }
        )

        SettingCard(
            icon = Icons.Default.Star,
            title = "امتیاز به برنامه",
            subtitle = "نظر خود را ثبت کنید",
            color = Color(0xFFFF9800),
            onClick = {
                try {
                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW)
                    intent.data = android.net.Uri.parse("https://cafebazaar.ir/app/com.ali.internetdoctor2")
                    navController.context.startActivity(intent)
                } catch (e: Exception) { }
            }
        )

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun SettingCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(72.dp),
        shape = AppShapes.CardShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = AppShapes.CardShape,
                color = color.copy(alpha = 0.15f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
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
