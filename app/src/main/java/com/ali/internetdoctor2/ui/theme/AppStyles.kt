package com.ali.internetdoctor2.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// ========== پالت رنگ‌ها ==========
object AppColors {
    val PrimaryDark = Color(0xFF003d7a)
    val Primary = Color(0xFF0066CC)
    val PrimaryLight = Color(0xFF0088FF)
    val Accent = Color(0xFF00D4FF)
    val Success = Color(0xFF4CAF50)
    val SuccessLight = Color(0xFF81C784)
    val Warning = Color(0xFFFF9800)
    val WarningLight = Color(0xFFFFB74D)
    val Error = Color(0xFFF44336)
    val ErrorLight = Color(0xFFE57373)
    val Purple = Color(0xFF7C4DFF)
    val PurpleLight = Color(0xFFB388FF)
    val Teal = Color(0xFF00BCD4)
    val TealLight = Color(0xFF4DD0E1)
    val Pink = Color(0xFFE91E63)
    val PinkLight = Color(0xFFF48FB1)
    val GlassWhite = Color(0x33FFFFFF)
    val GlassDark = Color(0x33000000)
}

// ========== گرادیان‌های آماده ==========
object AppGradients {
    val BlueGradient = Brush.linearGradient(
        colors = listOf(AppColors.PrimaryDark, AppColors.Primary, AppColors.PrimaryLight)
    )
    val SuccessGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF2E7D32), AppColors.Success, AppColors.SuccessLight)
    )
    val WarningGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFE65100), AppColors.Warning, AppColors.WarningLight)
    )
    val ErrorGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFC62828), AppColors.Error, AppColors.ErrorLight)
    )
    val PurpleGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF4527A0), AppColors.Purple, AppColors.PurpleLight)
    )
    val TealGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF006064), AppColors.Teal, AppColors.TealLight)
    )
    val PinkGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF880E4F), AppColors.Pink, AppColors.PinkLight)
    )
    val HeroGradient = Brush.verticalGradient(
        colors = listOf(
            AppColors.PrimaryDark,
            AppColors.Primary,
            AppColors.PrimaryLight,
            AppColors.Accent
        )
    )
}

// ========== شکل‌های آماده ==========
object AppShapes {
    val CardShape = RoundedCornerShape(20.dp)
    val ButtonShape = RoundedCornerShape(14.dp)
    val BadgeShape = RoundedCornerShape(10.dp)
    val PillShape = RoundedCornerShape(50)
}

// ========== کارت گرادیانی با سایه ==========
@Composable
fun GradientCard(
    gradient: Brush,
    modifier: Modifier = Modifier,
    elevation: Dp = 8.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = AppShapes.CardShape,
                ambientColor = AppColors.PrimaryDark,
                spotColor = AppColors.PrimaryDark
            )
            .clip(AppShapes.CardShape)
            .background(gradient)
            .padding(20.dp),
        content = content
    )
}

// ========== کارت شیشه‌ای (Glassmorphism) ==========
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .shadow(6.dp, AppShapes.CardShape)
            .clip(AppShapes.CardShape)
            .background(AppColors.GlassWhite)
            .padding(16.dp),
        content = content
    )
}

// ========== انیمیشن ورود کارت ==========
@Composable
fun AnimatedCard(
    index: Int = 0,
    content: @Composable () -> Unit
) {
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(40f) }

    LaunchedEffect(Unit) {
        delay(index * 100L)
        alpha.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
        offsetY.animateTo(0f, tween(500, easing = FastOutSlowInEasing))
    }

    Box(
        modifier = Modifier
            .alpha(alpha.value)
            .offset(y = offsetY.value.dp)
    ) {
        content()
    }
}

// ========== بج آماری رنگی ==========
@Composable
fun StatBadge(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(AppShapes.BadgeShape)
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ========== دکمه گرادیانی (اصلاح‌شده) ==========
@Composable
fun GradientButton(
    onClick: () -> Unit,
    gradient: Brush,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    Box(
        modifier = modifier
            .shadow(4.dp, AppShapes.ButtonShape)
            .clip(AppShapes.ButtonShape)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient),
            shape = AppShapes.ButtonShape,
            onClick = onClick,
            enabled = enabled
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp, horizontal = 20.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}

// ========== آیکون رنگی در دایره ==========
@Composable
fun IconBadge(
    icon: ImageVector,
    backgroundColor: Color,
    iconColor: Color = Color.White,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(size * 0.55f)
        )
    }
}

// ========== عنوان بخش ==========
@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconColor: Color = AppColors.Primary
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (icon != null) {
            IconBadge(
                icon = icon,
                backgroundColor = iconColor,
                iconColor = iconColor,
                size = 40.dp
            )
            Spacer(Modifier.width(12.dp))
        }
        Column {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
