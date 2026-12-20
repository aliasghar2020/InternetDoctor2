package com.ali.internetdoctor2.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// ============================================
// ✅ رنگ‌های اصلی برنامه
// ============================================
object AppColors {
    val Primary = Color(0xFF0066CC)
    val PrimaryDark = Color(0xFF003d7a)
    val Secondary = Color(0xFF00D4FF)
    val Tertiary = Color(0xFF7C4DFF)
    
    val Success = Color(0xFF00C853)
    val SuccessDark = Color(0xFF009624)
    val Warning = Color(0xFFFF9800)
    val WarningDark = Color(0xFFF57C00)
    val Error = Color(0xFFFF5252)
    val ErrorDark = Color(0xFFD32F2F)
    
    val Purple = Color(0xFF7C4DFF)
    val Teal = Color(0xFF00BFA5)
    val Pink = Color(0xFFE91E63)
    val Orange = Color(0xFFFF6D00)
    
    val BackgroundLight = Color(0xFFF5F5F5)
    val BackgroundDark = Color(0xFF121212)
    val SurfaceLight = Color(0xFFFFFFFF)
    val SurfaceDark = Color(0xFF1E1E1E)
}

// ============================================
// ✅ گرادیان‌های برنامه
// ============================================
object AppGradients {
    val BlueGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF0066CC), Color(0xFF00D4FF))
    )
    
    val SuccessGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF00C853), Color(0xFF69F0AE))
    )
    
    val ErrorGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFFF5252), Color(0xFFFF8A80))
    )
    
    val PurpleGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF7C4DFF), Color(0xFFB388FF))
    )
    
    val TealGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF00BFA5), Color(0xFF64FFDA))
    )
    
    val WarningGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFFF9800), Color(0xFFFFB74D))
    )
    
    val PinkGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFE91E63), Color(0xFFF06292))
    )
    
    val OrangeGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFFF6D00), Color(0xFFFFAB40))
    )
    
    val HeroGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF0066CC), Color(0xFF00D4FF), Color(0xFF7C4DFF))
    )
    
    val DarkBlueGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF003d7a), Color(0xFF0066CC))
    )
}

// ============================================
// ✅ شکل‌های برنامه
// ============================================
object AppShapes {
    val CardShape = RoundedCornerShape(16.dp)
    val ButtonShape = RoundedCornerShape(12.dp)
    val SmallShape = RoundedCornerShape(8.dp)
    val LargeShape = RoundedCornerShape(24.dp)
}
