package com.ali.internetdoctor2.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ✅ ✅ ✅ رنگ‌های جدید - مدرن و زنده
object AppColors {
    // رنگ‌های اصلی
    val Primary = Color(0xFF4F46E5)        // Indigo مدرن
    val PrimaryLight = Color(0xFF818CF8)
    val PrimaryDark = Color(0xFF3730A3)
    
    val Secondary = Color(0xFF0EA5E9)      // Sky Blue
    val SecondaryLight = Color(0xFF38BDF8)
    
    val Success = Color(0xFF10B981)        // Emerald
    val SuccessLight = Color(0xFF34D399)
    
    val Warning = Color(0xFFF59E0B)        // Amber
    val WarningLight = Color(0xFFFBBF24)
    
    val Error = Color(0xFFEF4444)          // Red
    val ErrorLight = Color(0xFFF87171)
    
    val Purple = Color(0xFF8B5CF6)         // Violet
    val Pink = Color(0xFFEC4899)           // Pink
    val Teal = Color(0xFF14B8A6)           // Teal
    
    // رنگ‌های پس‌زمینه
    val Background = Color(0xFFF8FAFC)     // Slate 50
    val Surface = Color(0xFFFFFFFF)
    val SurfaceVariant = Color(0xFFF1F5F9) // Slate 100
    
    // رنگ‌های متن
    val OnPrimary = Color(0xFFFFFFFF)
    val OnSecondary = Color(0xFFFFFFFF)
    val OnBackground = Color(0xFF0F172A)   // Slate 900
    val OnSurface = Color(0xFF1E293B)      // Slate 800
    val OnSurfaceVariant = Color(0xFF64748B) // Slate 500
    
    // رنگ‌های گرادیان
    val GradientStart = Color(0xFF6366F1)
    val GradientEnd = Color(0xFF8B5CF6)
}

// ✅ ✅ ✅ گرادیان‌های جدید - زیباتر
object AppGradients {
    val PrimaryGradient = Brush.horizontalGradient(
        colors = listOf(AppColors.Primary, AppColors.Purple)
    )
    
    val SuccessGradient = Brush.horizontalGradient(
        colors = listOf(AppColors.Success, AppColors.Teal)
    )
    
    val WarningGradient = Brush.horizontalGradient(
        colors = listOf(AppColors.Warning, Color(0xFFFB923C))
    )
    
    val ErrorGradient = Brush.horizontalGradient(
        colors = listOf(AppColors.Error, AppColors.Pink)
    )
    
    val BlueGradient = Brush.horizontalGradient(
        colors = listOf(AppColors.Secondary, AppColors.Primary)
    )
    
    val PurpleGradient = Brush.horizontalGradient(
        colors = listOf(AppColors.Purple, AppColors.Pink)
    )
    
    val TealGradient = Brush.horizontalGradient(
        colors = listOf(AppColors.Teal, AppColors.Secondary)
    )
    
    val PinkGradient = Brush.horizontalGradient(
        colors = listOf(AppColors.Pink, Color(0xFFF472B6))
    )
}

// ✅ ✅ ✅ شکل‌های جدید - گردتر و مدرن‌تر
object AppShapes {
    val CardShape = RoundedCornerShape(20.dp)      // از 16 به 20
    val ButtonShape = RoundedCornerShape(16.dp)    // از 12 به 16
    val ChipShape = RoundedCornerShape(12.dp)
    val DialogShape = RoundedCornerShape(24.dp)    // از 20 به 24
    val BottomSheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
}

// ✅ ✅ ✅ سایه‌های جدید - نرم‌تر و عمیق‌تر
object AppShadows {
    val Small = 2.dp    // برای کارت‌های کوچک
    val Medium = 8.dp   // برای کارت‌های معمولی
    val Large = 16.dp   // برای کارت‌های برجسته
    val ExtraLarge = 24.dp // برای کارت‌های خیلی برجسته
}

// ✅ ✅ ✅ فونت‌های جدید
object AppTypography {
    val TitleLarge = 28.sp
    val TitleMedium = 22.sp
    val TitleSmall = 18.sp
    val BodyLarge = 16.sp
    val BodyMedium = 14.sp
    val BodySmall = 12.sp
    val Caption = 11.sp
}

// ✅ ✅ ✅ تم تاریک
val DarkColorScheme = darkColorScheme(
    primary = AppColors.PrimaryLight,
    secondary = AppColors.SecondaryLight,
    tertiary = AppColors.Purple,
    background = Color(0xFF0F172A),
    surface = Color(0xFF1E293B),
    surfaceVariant = Color(0xFF334155),
    onPrimary = AppColors.OnPrimary,
    onSecondary = AppColors.OnSecondary,
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF94A3B8),
    error = AppColors.ErrorLight,
    errorContainer = Color(0xFF7F1D1D),
    primaryContainer = Color(0xFF312E81),
    secondaryContainer = Color(0xFF0C4A6E)
)

// ✅ ✅ ✅ تم روشن
val LightColorScheme = lightColorScheme(
    primary = AppColors.Primary,
    secondary = AppColors.Secondary,
    tertiary = AppColors.Purple,
    background = AppColors.Background,
    surface = AppColors.Surface,
    surfaceVariant = AppColors.SurfaceVariant,
    onPrimary = AppColors.OnPrimary,
    onSecondary = AppColors.OnSecondary,
    onBackground = AppColors.OnBackground,
    onSurface = AppColors.OnSurface,
    onSurfaceVariant = AppColors.OnSurfaceVariant,
    error = AppColors.Error,
    errorContainer = Color(0xFFFEF2F2),
    primaryContainer = Color(0xFFE0E7FF),
    secondaryContainer = Color(0xFFE0F2FE)
)

@Composable
fun InternetDoctorTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
