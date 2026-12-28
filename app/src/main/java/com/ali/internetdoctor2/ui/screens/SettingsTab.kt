package com.ali.internetdoctor2.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.utils.ThemeManager
import com.ali.internetdoctor2.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsTab(viewModel: MainViewModel, navController: NavController) {
    val context = LocalContext.current
    val themeMode by viewModel.themeMode.collectAsState()
    val language by viewModel.language.collectAsState()

    // ✅ ✅ ✅ State برای ModalBottomSheet و Dialog
    var showThemeSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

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
            subtitle = getThemeLabel(themeMode),
            color = AppColors.Purple,
            onClick = { showThemeSheet = true }  // ✅ باز کردن BottomSheet
        )

        // ✅ بخش عمومی
        Text("🌐 عمومی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        SettingCard(
            icon = Icons.Default.Language,
            title = "زبان",
            subtitle = if (language == "fa") "فارسی" else "English",
            color = AppColors.Teal,
            onClick = { showLanguageSheet = true }  // ✅ باز کردن BottomSheet
        )

        SettingCard(
            icon = Icons.Default.Notifications,
            title = "اعلان‌ها",
            subtitle = "مدیریت اعلان‌های برنامه",
            color = AppColors.Warning,
            onClick = {
                // ✅ ✅ ✅ باز کردن تنظیمات نوتیفیکیشن گوشی
                try {
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                } catch (e: Exception) {
                    try {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.parse("package:${context.packageName}")
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    } catch (e2: Exception) { }
                }
            }
        )

        SettingCard(
            icon = Icons.Default.Bolt,
            title = "تست خودکار",
            subtitle = "تست دوره‌ای سرعت اینترنت",
            color = AppColors.Success,
            onClick = { navController.navigate("settings") }  // ✅ صفحه تنظیمات کامل
        )

        // ✅ بخش اطلاعات
        Text("ℹ️ اطلاعات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        SettingCard(
            icon = Icons.Default.Info,
            title = "درباره برنامه",
            subtitle = "نسخه 3.0.0",
            color = AppColors.Primary,
            onClick = { showAboutDialog = true }  // ✅ باز کردن Dialog
        )

        SettingCard(
            icon = Icons.Default.Share,
            title = "اشتراک‌گذاری",
            subtitle = "معرفی به دوستان",
            color = Color(0xFF4CAF50),
            onClick = {
                // ✅ ✅ ✅ اشتراک‌گذاری صحیح
                try {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "🌐 دکتر اینترنت - بهترین ابزار تست سرعت و بهینه‌سازی اینترنت\n" +
                            "دانلود از کافه‌بازار:\n" +
                            "https://cafebazaar.ir/app/com.ali.internetdoctor2"
                        )
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری با:"))
                } catch (e: Exception) { }
            }
        )

        SettingCard(
            icon = Icons.Default.Star,
            title = "امتیاز به برنامه",
            subtitle = "نظر خود را ثبت کنید",
            color = Color(0xFFFF9800),
            onClick = {
                // ✅ ✅ ✅ باز کردن کافه‌بازار
                try {
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        data = Uri.parse("https://cafebazaar.ir/app/com.ali.internetdoctor2")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                } catch (e: Exception) {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            data = Uri.parse("bazaar://details?id=com.ali.internetdoctor2")
                            setPackage("ir.cafebazaar.pardakht")
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    } catch (e2: Exception) { }
                }
            }
        )

        SettingCard(
            icon = Icons.Default.HelpOutline,
            title = "راهنمای برنامه",
            subtitle = "آموزش استفاده از قابلیت‌ها",
            color = AppColors.Pink,
            onClick = { navController.navigate("guide") }  // ✅ صفحه راهنما
        )

        Spacer(Modifier.height(8.dp))
    }

    // ✅ ✅ ✅ BottomSheet تغییر تم
    if (showThemeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showThemeSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "🎨 انتخاب تم",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(16.dp))
                
                ThemeOptionRow(
                    icon = Icons.Default.LightMode,
                    title = "تم روشن",
                    subtitle = "استفاده از رنگ‌های روشن",
                    selected = themeMode == ThemeManager.ThemeMode.LIGHT,
                    onClick = {
                        viewModel.setTheme(ThemeManager.ThemeMode.LIGHT)
                        showThemeSheet = false
                    }
                )
                Spacer(Modifier.height(8.dp))
                ThemeOptionRow(
                    icon = Icons.Default.DarkMode,
                    title = "تم تاریک",
                    subtitle = "مناسب شب - کاهش خستگی چشم",
                    selected = themeMode == ThemeManager.ThemeMode.DARK,
                    onClick = {
                        viewModel.setTheme(ThemeManager.ThemeMode.DARK)
                        showThemeSheet = false
                    }
                )
                Spacer(Modifier.height(8.dp))
                ThemeOptionRow(
                    icon = Icons.Default.AutoAwesome,
                    title = "تم سیستم",
                    subtitle = "مطابق تنظیمات گوشی",
                    selected = themeMode == ThemeManager.ThemeMode.SYSTEM,
                    onClick = {
                        viewModel.setTheme(ThemeManager.ThemeMode.SYSTEM)
                        showThemeSheet = false
                    }
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // ✅ ✅ ✅ BottomSheet تغییر زبان
    if (showLanguageSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLanguageSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "🌐 انتخاب زبان",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(16.dp))
                
                ThemeOptionRow(
                    icon = Icons.Default.Language,
                    title = "فارسی",
                    subtitle = "زبان اصلی برنامه",
                    selected = language == "fa",
                    onClick = {
                        viewModel.changeLanguage("fa")
                        showLanguageSheet = false
                    }
                )
                Spacer(Modifier.height(8.dp))
                ThemeOptionRow(
                    icon = Icons.Default.Language,
                    title = "English",
                    subtitle = "International language",
                    selected = language == "en",
                    onClick = {
                        viewModel.changeLanguage("en")
                        showLanguageSheet = false
                    }
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // ✅ ✅ ✅ Dialog درباره برنامه
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            icon = {
                Icon(
                    Icons.Default.Info,
                    null,
                    tint = AppColors.Primary,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = { Text("دکتر اینترنت", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("🌐 دکتر اینترنت", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("نسخه: 3.0.0")
                    Text("سازنده: Ali")
                    Text("تعداد قابلیت‌ها: ۲۵+")
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "برنامه‌ای کامل برای تست سرعت، تحلیل شبکه، بهینه‌سازی مودم و امنیت اینترنت.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    Text("📧 پشتیبانی: ali.internetdoctor@gmail.com", fontSize = 12.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAboutDialog = false },
                    shape = AppShapes.ButtonShape
                ) { Text("باشه") }
            }
        )
    }
}

// ✅ ✅ ✅ ردیف انتخاب تم/زبان
@Composable
fun ThemeOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.CardShape,
        color = if (selected) AppColors.Primary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                null,
                tint = if (selected) AppColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) AppColors.Primary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selected) {
                Icon(
                    Icons.Default.CheckCircle,
                    null,
                    tint = AppColors.Success,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

private fun getThemeLabel(mode: ThemeManager.ThemeMode): String {
    return when (mode) {
        ThemeManager.ThemeMode.LIGHT -> "روشن ☀️"
        ThemeManager.ThemeMode.DARK -> "تاریک 🌙"
        ThemeManager.ThemeMode.SYSTEM -> "سیستم 🔄"
    }
}
