package com.ali.internetdoctor2.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.ui.components.GradientCard
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.utils.ThemeManager
import com.ali.internetdoctor2.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsTab(viewModel: MainViewModel, navController: NavController) {
    val context = LocalContext.current
    val themeMode by viewModel.themeMode.collectAsState()
    val language by viewModel.language.collectAsState()

    var showThemeSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // ✅ هدر
        GradientCard(
            gradient = AppGradients.WarningGradient,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(AppShadows.Large, AppShapes.CardShape),
            elevation = AppShadows.Large
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.25f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Settings,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        "⚙️ تنظیمات",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "برنامه را شخصی‌سازی کنید",
                        color = Color.White.copy(alpha = 0.95f),
                        fontSize = 13.sp
                    )
                }
            }
        }

        // ✅ بخش ظاهر
        SectionHeader(title = "🎨 ظاهر", color = AppColors.Purple)

        SettingCard(
            icon = Icons.Filled.Palette,
            title = "تم برنامه",
            subtitle = getThemeLabel(themeMode),
            gradient = Brush.horizontalGradient(listOf(AppColors.Purple, Color(0xFFA78BFA))),
            onClick = { showThemeSheet = true }
        )

        // ✅ بخش عمومی
        SectionHeader(title = "🌐 عمومی", color = AppColors.Teal)

        SettingCard(
            icon = Icons.Filled.Language,
            title = "زبان",
            subtitle = if (language == "fa") "فارسی" else "English",
            gradient = Brush.horizontalGradient(listOf(AppColors.Teal, AppColors.Secondary)),
            onClick = { showLanguageSheet = true }
        )

        SettingCard(
            icon = Icons.Filled.Notifications,
            title = "اعلان‌ها",
            subtitle = "مدیریت اعلان‌های برنامه",
            gradient = Brush.horizontalGradient(listOf(AppColors.Warning, Color(0xFFFB923C))),
            onClick = {
                try {
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                } catch (e: Exception) { }
            }
        )

        // ✅ بخش اطلاعات
        SectionHeader(title = "ℹ️ اطلاعات", color = AppColors.Primary)

        SettingCard(
            icon = Icons.Filled.Info,
            title = "درباره برنامه",
            subtitle = "نسخه 3.0.0",
            gradient = Brush.horizontalGradient(listOf(AppColors.Primary, AppColors.PrimaryLight)),
            onClick = { showAboutDialog = true }
        )

        SettingCard(
            icon = Icons.Filled.Share,
            title = "اشتراک‌گذاری",
            subtitle = "معرفی به دوستان",
            gradient = Brush.horizontalGradient(listOf(Color(0xFF4CAF50), Color(0xFF66BB6A))),
            onClick = {
                try {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "🌐 دکتر اینترنت - بهترین ابزار تست سرعت\n" +
                            "https://cafebazaar.ir/app/com.ali.internetdoctor2"
                        )
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری با:"))
                } catch (e: Exception) { }
            }
        )

        SettingCard(
            icon = Icons.Filled.Star,
            title = "امتیاز به برنامه",
            subtitle = "نظر خود را ثبت کنید",
            gradient = Brush.horizontalGradient(listOf(Color(0xFFFF9800), Color(0xFFFFB74D))),
            onClick = {
                try {
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        data = Uri.parse("https://cafebazaar.ir/app/com.ali.internetdoctor2")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                } catch (e: Exception) { }
            }
        )

        SettingCard(
            icon = Icons.Filled.HelpOutline,
            title = "راهنمای برنامه",
            subtitle = "آموزش استفاده از قابلیت‌ها",
            gradient = Brush.horizontalGradient(listOf(AppColors.Pink, Color(0xFFF472B6))),
            onClick = { navController.navigate("guide") }
        )

        Spacer(Modifier.height(8.dp))
    }

    // ✅ BottomSheet تم
    if (showThemeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showThemeSheet = false },
            shape = AppShapes.BottomSheetShape,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "🎨 انتخاب تم",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(20.dp))
                
                ThemeOptionRow(
                    icon = Icons.Filled.LightMode,
                    title = "تم روشن",
                    subtitle = "استفاده از رنگ‌های روشن",
                    selected = themeMode == ThemeManager.ThemeMode.LIGHT,
                    gradient = Brush.horizontalGradient(listOf(Color(0xFFFFEB3B), Color(0xFFFFC107))),
                    onClick = {
                        viewModel.setTheme(ThemeManager.ThemeMode.LIGHT)
                        showThemeSheet = false
                    }
                )
                Spacer(Modifier.height(10.dp))
                ThemeOptionRow(
                    icon = Icons.Filled.DarkMode,
                    title = "تم تاریک",
                    subtitle = "مناسب شب - کاهش خستگی چشم",
                    selected = themeMode == ThemeManager.ThemeMode.DARK,
                    gradient = Brush.horizontalGradient(listOf(Color(0xFF37474F), Color(0xFF546E7A))),
                    onClick = {
                        viewModel.setTheme(ThemeManager.ThemeMode.DARK)
                        showThemeSheet = false
                    }
                )
                Spacer(Modifier.height(10.dp))
                ThemeOptionRow(
                    icon = Icons.Filled.AutoAwesome,
                    title = "تم سیستم",
                    subtitle = "مطابق تنظیمات گوشی",
                    selected = themeMode == ThemeManager.ThemeMode.SYSTEM,
                    gradient = Brush.horizontalGradient(listOf(AppColors.Primary, AppColors.Purple)),
                    onClick = {
                        viewModel.setTheme(ThemeManager.ThemeMode.SYSTEM)
                        showThemeSheet = false
                    }
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // ✅ BottomSheet زبان
    if (showLanguageSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLanguageSheet = false },
            shape = AppShapes.BottomSheetShape,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "🌐 انتخاب زبان",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(20.dp))
                
                ThemeOptionRow(
                    icon = Icons.Filled.Language,
                    title = "فارسی",
                    subtitle = "زبان اصلی برنامه",
                    selected = language == "fa",
                    gradient = Brush.horizontalGradient(listOf(AppColors.Success, AppColors.Teal)),
                    onClick = {
                        viewModel.changeLanguage("fa")
                        showLanguageSheet = false
                    }
                )
                Spacer(Modifier.height(10.dp))
                ThemeOptionRow(
                    icon = Icons.Filled.Language,
                    title = "English",
                    subtitle = "International language",
                    selected = language == "en",
                    gradient = Brush.horizontalGradient(listOf(AppColors.Primary, AppColors.Secondary)),
                    onClick = {
                        viewModel.changeLanguage("en")
                        showLanguageSheet = false
                    }
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // ✅ Dialog درباره
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            shape = AppShapes.DialogShape,
            icon = {
                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = CircleShape,
                    color = AppColors.Primary.copy(alpha = 0.15f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Info,
                            null,
                            tint = AppColors.Primary,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            },
            title = { 
                Text(
                    "دکتر اینترنت",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp
                ) 
            },
            text = {
                Column {
                    Text("🌐 دکتر اینترنت", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("نسخه: 3.0.0", fontSize = 14.sp)
                    Text("سازنده: Ali", fontSize = 14.sp)
                    Text("تعداد قابلیت‌ها: ۲۵+", fontSize = 14.sp)
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "برنامه‌ای کامل برای تست سرعت، تحلیل شبکه، بهینه‌سازی مودم و امنیت اینترنت.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("📧 ali.internetdoctor@gmail.com", fontSize = 12.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAboutDialog = false },
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
                ) { 
                    Text("باشه", color = Color.White, fontWeight = FontWeight.Bold) 
                }
            }
        )
    }
}

// ✅ ✅ ✅ ردیف انتخاب تم/زبان - زیباتر
@Composable
fun ThemeOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    gradient: Brush,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(150)
    )
    
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .shadow(AppShadows.Small, AppShapes.CardShape),
        shape = AppShapes.CardShape,
        color = if (selected) AppColors.Primary.copy(alpha = 0.1f) 
                else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(14.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(gradient)
                        .clip(RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = if (selected) AppColors.Primary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selected) {
                Surface(
                    modifier = Modifier.size(28.dp),
                    shape = CircleShape,
                    color = AppColors.Success
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Check,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

// ✅ ✅ ✅ کارت تنظیمات - زیباتر
@Composable
fun SettingCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    gradient: Brush,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(150)
    )
    
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .scale(scale)
            .shadow(AppShadows.Small, AppShapes.CardShape),
        shape = AppShapes.CardShape,
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .clip(AppShapes.CardShape)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(14.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(gradient)
                        .clip(RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Filled.ChevronRight,
                null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// ✅ ✅ ✅ هدر بخش
@Composable
fun SectionHeader(title: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(4.dp),
            shape = CircleShape,
            color = color
        ) {}
        Spacer(Modifier.width(10.dp))
        Text(
            title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

private fun getThemeLabel(mode: ThemeManager.ThemeMode): String {
    return when (mode) {
        ThemeManager.ThemeMode.LIGHT -> "روشن ☀️"
        ThemeManager.ThemeMode.DARK -> "تاریک 🌙"
        ThemeManager.ThemeMode.SYSTEM -> "سیستم 🔄"
    }
}
