package com.ali.internetdoctor2.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.ui.components.GradientCard
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsTab(viewModel: MainViewModel, navController: NavController) {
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
            gradient = AppGradients.PurpleGradient,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(AppShadows.Large, AppShapes.CardShape),
            elevation = AppShadows.Large
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.25)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Science,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        "🔬 تست‌های پیشرفته",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "ابزارهای حرفه‌ای تحلیل شبکه",
                        color = Color.White.copy(alpha = 0.95f),
                        fontSize = 13.sp
                    )
                }
            }
        }

        // ✅ بخش امنیت
        SectionHeader(title = "🛡️ امنیت", color = AppColors.Error)
        
        ToolCard(
            icon = Icons.Filled.Speed,
            title = "تست Throttling",
            subtitle = "تشخیص محدودیت ISP",
            gradient = AppGradients.WarningGradient,
            onClick = { navController.navigate("throttling_test") }
        )

        ToolCard(
            icon = Icons.Filled.Security,
            title = "تست MITM",
            subtitle = "بررسی حملات مرد میانی",
            gradient = AppGradients.ErrorGradient,
            onClick = { navController.navigate("mitm_test") }
        )

        // ✅ بخش کیفیت
        SectionHeader(title = "📡 کیفیت", color = AppColors.Success)
        
        ToolCard(
            icon = Icons.Filled.Map,
            title = "Traceroute",
            subtitle = "مسیریابی تا سرور",
            gradient = AppGradients.TealGradient,
            onClick = { navController.navigate("traceroute") }
        )

        ToolCard(
            icon = Icons.Filled.Phone,
            title = "تست VoIP",
            subtitle = "کیفیت تماس اینترنتی",
            gradient = AppGradients.PurpleGradient,
            onClick = { navController.navigate("voip_test") }
        )

        ToolCard(
            icon = Icons.Filled.PlayCircle,
            title = "تست Streaming",
            subtitle = "کیفیت پخش ویدیو",
            gradient = AppGradients.PinkGradient,
            onClick = { navController.navigate("streaming_test") }
        )

        // ✅ بخش مودم
        SectionHeader(title = "📡 مودم", color = AppColors.Purple)
        
        ToolCard(
            icon = Icons.Filled.Language,
            title = "پنل مودم",
            subtitle = "دسترسی به تنظیمات",
            gradient = Brush.horizontalGradient(listOf(Color(0xFF673AB7), Color(0xFF9C27B0))),
            onClick = { navController.navigate("modem_list") }
        )

        ToolCard(
            icon = Icons.Filled.Devices,
            title = "کنترل دستگاه‌ها",
            subtitle = "قطع اینترنت بقیه",
            gradient = Brush.horizontalGradient(listOf(Color(0xFFE91E63), Color(0xFFF06292))),
            onClick = { navController.navigate("device_control") }
        )

        Spacer(Modifier.height(8.dp))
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

// ✅ ✅ ✅ کارت ابزار - زیباتر با گرادیان
@Composable
fun ToolCard(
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
            .height(88.dp)
            .scale(scale)
            .shadow(AppShadows.Medium, AppShapes.CardShape),
        shape = AppShapes.CardShape,
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .clip(AppShapes.CardShape)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ✅ آیکون با گرادیان
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(gradient)
                        .clip(RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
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
