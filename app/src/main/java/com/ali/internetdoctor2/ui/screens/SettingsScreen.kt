package com.ali.internetdoctor2.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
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
import com.ali.internetdoctor2.service.AutoTestManager
import com.ali.internetdoctor2.service.IpMonitorService
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.utils.ThemeManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    val context = LocalContext.current
    val activity = context as? Activity

    var isAutoTestEnabled by remember { mutableStateOf(AutoTestManager.isAutoTestEnabled(context)) }
    var autoTestInterval by remember { mutableStateOf(AutoTestManager.getIntervalMinutes(context)) }
    var currentTheme by remember { mutableStateOf(ThemeManager.loadTheme(context)) }
    var showIntervalDialog by remember { mutableStateOf(false) }
    // ✅ جدید: سوئیچ مانیتورینگ IP
    var isIpMonitoringEnabled by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Settings, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("تنظیمات", fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // هدر
            AnimatedCard(index = 0) {
                GradientCard(
                    gradient = AppGradients.BlueGradient,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "⚙️ تنظیمات برنامه",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "برنامه را مطابق سلیقه خود تنظیم کنید",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                }
            }

            // بخش تم
            AnimatedCard(index = 1) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(
                                icon = Icons.Default.DarkMode,
                                backgroundColor = AppColors.Purple,
                                iconColor = AppColors.Purple,
                                size = 40.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "🎨 ظاهر برنامه",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(16.dp))

                        ThemeOption(
                            icon = Icons.Default.LightMode,
                            title = "تم روشن",
                            subtitle = "استفاده از رنگ‌های روشن",
                            selected = currentTheme == ThemeManager.ThemeMode.LIGHT,
                            onClick = {
                                currentTheme = ThemeManager.ThemeMode.LIGHT
                                ThemeManager.setTheme(context, currentTheme)
                                activity?.recreate()
                            }
                        )

                        Spacer(Modifier.height(8.dp))

                        ThemeOption(
                            icon = Icons.Default.DarkMode,
                            title = "تم تاریک",
                            subtitle = "استفاده از رنگ‌های تیره (مناسب شب)",
                            selected = currentTheme == ThemeManager.ThemeMode.DARK,
                            onClick = {
                                currentTheme = ThemeManager.ThemeMode.DARK
                                ThemeManager.setTheme(context, currentTheme)
                                activity?.recreate()
                            }
                        )

                        Spacer(Modifier.height(8.dp))

                        ThemeOption(
                            icon = Icons.Default.AutoAwesome,
                            title = "تم سیستم",
                            subtitle = "مطابق تنظیمات گوشی",
                            selected = currentTheme == ThemeManager.ThemeMode.SYSTEM,
                            onClick = {
                                currentTheme = ThemeManager.ThemeMode.SYSTEM
                                ThemeManager.setTheme(context, currentTheme)
                                activity?.recreate()
                            }
                        )
                    }
                }
            }

            // بخش تست خودکار
            AnimatedCard(index = 2) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(
                                icon = Icons.Default.Schedule,
                                backgroundColor = AppColors.Success,
                                iconColor = AppColors.Success,
                                size = 40.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "⏰ تست خودکار",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "تست سرعت به صورت دوره‌ای",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = isAutoTestEnabled,
                                onCheckedChange = { enabled ->
                                    isAutoTestEnabled = enabled
                                    if (enabled) {
                                        AutoTestManager.enableAutoTest(context, autoTestInterval)
                                    } else {
                                        AutoTestManager.disableAutoTest(context)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = AppColors.Success,
                                    checkedTrackColor = AppColors.Success.copy(alpha = 0.3f)
                                )
                            )
                        }

                        if (isAutoTestEnabled) {
                            Spacer(Modifier.height(16.dp))
                            OutlinedButton(
                                onClick = { showIntervalDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = AppShapes.ButtonShape
                            ) {
                                Icon(Icons.Default.Schedule, null, tint = AppColors.Primary)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "فاصله زمانی: هر $autoTestInterval دقیقه",
                                    color = AppColors.Primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // ✅ بخش مانیتورینگ IP (جدید)
            AnimatedCard(index = 3) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(
                                icon = Icons.Default.Public,
                                backgroundColor = AppColors.Teal,
                                iconColor = AppColors.Teal,
                                size = 40.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "🌐 مانیتورینگ تغییر IP",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "اعلان هنگام تغییر IP عمومی",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = isIpMonitoringEnabled,
                                onCheckedChange = { enabled ->
                                    isIpMonitoringEnabled = enabled
                                    if (enabled) {
                                        IpMonitorService.start(context)
                                    } else {
                                        IpMonitorService.stop(context)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = AppColors.Teal,
                                    checkedTrackColor = AppColors.Teal.copy(alpha = 0.3f)
                                )
                            )
                        }
                    }
                }
            }

            // بخش هشدار افت کیفیت
            AnimatedCard(index = 4) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(
                                icon = Icons.Default.Notifications,
                                backgroundColor = AppColors.Warning,
                                iconColor = AppColors.Warning,
                                size = 40.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "🔔 هشدار افت کیفیت",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "اعلان وقتی اینترنت ضعیف شود",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "💡 با فعال‌سازی تست خودکار، در صورت افت کیفیت اینترنت، اعلان دریافت خواهید کرد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // بخش درباره
            AnimatedCard(index = 5) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(
                                icon = Icons.Default.Info,
                                backgroundColor = AppColors.Teal,
                                iconColor = AppColors.Teal,
                                size = 40.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "ℹ️ درباره برنامه",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        InfoRow("نام", "Internet Doctor 2")
                        InfoRow("نسخه", "3.0.0")
                        InfoRow("سازنده", "Ali")
                        InfoRow("زبان", "فارسی / English")
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }

    // دیالوگ انتخاب فاصله زمانی
    if (showIntervalDialog) {
        val intervals = listOf(15, 30, 60, 120, 180)
        AlertDialog(
            onDismissRequest = { showIntervalDialog = false },
            icon = {
                Icon(
                    Icons.Default.Schedule,
                    null,
                    tint = AppColors.Primary,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = { Text("فاصله زمانی تست", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("هر چند دقیقه یکبار تست انجام شود؟")
                    Spacer(Modifier.height(12.dp))
                    intervals.forEach { minutes ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = autoTestInterval == minutes,
                                onClick = {
                                    autoTestInterval = minutes
                                    AutoTestManager.enableAutoTest(context, minutes)
                                    showIntervalDialog = false
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = AppColors.Primary
                                )
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                when (minutes) {
                                    15 -> "هر ۱۵ دقیقه"
                                    30 -> "هر ۳۰ دقیقه"
                                    60 -> "هر ۱ ساعت"
                                    120 -> "هر ۲ ساعت"
                                    180 -> "هر ۳ ساعت"
                                    else -> "هر $minutes دقیقه"
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showIntervalDialog = false }) {
                    Text("بستن")
                }
            }
        )
    }
}

@Composable
fun ThemeOption(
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
        color = if (selected) AppColors.Primary.copy(alpha = 0.1f)
        else MaterialTheme.colorScheme.surface,
        border = if (selected) BorderStroke(2.dp, AppColors.Primary) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                null,
                tint = if (selected) AppColors.Primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) AppColors.Primary
                    else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selected) {
                Icon(
                    Icons.Default.Speed,
                    null,
                    tint = AppColors.Success,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}
