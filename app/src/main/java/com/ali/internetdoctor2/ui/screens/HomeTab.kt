package com.ali.internetdoctor2.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.ui.components.GradientCard
import com.ali.internetdoctor2.ui.components.PressableCard
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTab(viewModel: MainViewModel, navController: NavController) {
    val diagnosisResult by viewModel.diagnosisResult.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    
    // ✅ ✅ ✅ انیمیشن پالس برای دکمه اصلی
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // ✅ ✅ ✅ هدر با گرادیان زیباتر
        Spacer(Modifier.height(8.dp))
        
        GradientCard(
            gradient = AppGradients.PrimaryGradient,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .shadow(AppShadows.Large, AppShapes.CardShape),
            elevation = AppShadows.Large
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "🌐 دکتر اینترنت",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "تست سرعت، تحلیل شبکه و بهینه‌سازی",
                        color = Color.White.copy(alpha = 0.95f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(8.dp))
                    Row {
                        Surface(
                            modifier = Modifier.padding(end = 8.dp),
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2)
                        ) {
                            Text(
                                "نسخه 3.0",
                                color = Color.White,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                IconButton(onClick = { navController.navigate("settings") }) {
                    Icon(
                        Icons.Outlined.Settings,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // ✅ ✅ ✅ دکمه اصلی تست سرعت - بزرگ و برجسته
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .shadow(AppShadows.ExtraLarge, AppShapes.CardShape),
                shape = AppShapes.CardShape
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(AppGradients.PrimaryGradient)
                        .clip(AppShapes.CardShape),
                    contentAlignment = Alignment.Center
                ) {
                    // ✅ انیمیشن پالس
                    if (!isAnalyzing) {
                        Surface(
                            modifier = Modifier
                                .size(140.dp)
                                .scale(pulseScale),
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.1)
                        ) {}
                    }
                    
                    Button(
                        onClick = { viewModel.diagnoseNetwork() },
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(100.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = AppColors.Primary
                        ),
                        enabled = !isAnalyzing,
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 8.dp,
                            pressedElevation = 4.dp
                        )
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (isAnalyzing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(44.dp),
                                    color = AppColors.Primary,
                                    strokeWidth = 4.dp
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    "در حال تست...",
                                    color = AppColors.Primary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Icon(
                                    Icons.Filled.Speed,
                                    null,
                                    tint = AppColors.Primary,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "شروع تست سرعت",
                                    color = AppColors.Primary,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // ✅ ✅ ✅ نمایش نتیجه آخرین تست
        diagnosisResult?.let { result ->
            PressableCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(90.dp),
                shape = AppShapes.CardShape,
                color = if (result.isHealthy) AppColors.Success.copy(alpha = 0.15f) 
                        else AppColors.Error.copy(alpha = 0.15f),
                elevation = AppShadows.Medium,
                onClick = { navController.navigate("result") }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = CircleShape,
                        color = if (result.isHealthy) AppColors.Success else AppColors.Error
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (result.isHealthy) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (result.isHealthy) "✅ اینترنت سالم است" else "⚠️ نیاز به بررسی",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = if (result.isHealthy) AppColors.Success else AppColors.Error
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "برای مشاهده جزئیات کلیک کنید",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        Icons.Filled.ChevronRight,
                        null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // ✅ ✅ ✅ بخش دسترسی سریع - گرید ۳ تایی
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "⚡ دسترسی سریع",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            // ردیف ۱
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    icon = Icons.Filled.Public,
                    title = "IP من",
                    subtitle = "مشاهده IP",
                    gradient = AppGradients.TealGradient,
                    onClick = { navController.navigate("ip_info") },
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    icon = Icons.Filled.Dns,
                    title = "DNS",
                    subtitle = "تغییر DNS",
                    gradient = AppGradients.PurpleGradient,
                    onClick = { navController.navigate("dns_changer") },
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    icon = Icons.Filled.Shield,
                    title = "امنیت",
                    subtitle = "تست امنیت",
                    gradient = AppGradients.ErrorGradient,
                    onClick = { navController.navigate("security_test") },
                    modifier = Modifier.weight(1f)
                )
            }
            
            // ردیف ۲
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    icon = Icons.Filled.SportsEsports,
                    title = "گیمر",
                    subtitle = "حالت بازی",
                    gradient = AppGradients.PinkGradient,
                    onClick = { navController.navigate("gamer") },
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    icon = Icons.Filled.Router,
                    title = "مودم",
                    subtitle = "بهینه‌سازی",
                    gradient = AppGradients.SuccessGradient,
                    onClick = { navController.navigate("modem_optimizer") },
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    icon = Icons.Filled.Wifi,
                    title = "کانال",
                    subtitle = "اسکن WiFi",
                    gradient = AppGradients.BlueGradient,
                    onClick = { navController.navigate("wifi_scanner") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

// ✅ ✅ ✅ کارت دسترسی سریع - زیباتر با گرادیان
@Composable
fun QuickActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    gradient: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(150)
    )
    
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(110.dp)
            .scale(scale)
            .shadow(AppShadows.Medium, AppShapes.CardShape),
        shape = AppShapes.CardShape,
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .clip(AppShapes.CardShape),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(12.dp)
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.25)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            icon,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
                Text(
                    subtitle,
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.9)
                )
            }
        }
    }
}
