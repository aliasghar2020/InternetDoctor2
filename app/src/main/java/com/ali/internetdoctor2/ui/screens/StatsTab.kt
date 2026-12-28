package com.ali.internetdoctor2.ui.screens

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
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsTab(viewModel: MainViewModel, navController: NavController) {
    val scope = rememberCoroutineScope()
    
    val pullRefreshState = rememberPullToRefreshState()
    var isRefreshing by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pullToRefresh(
                isRefreshing = isRefreshing,
                state = pullRefreshState,
                onRefresh = {
                    scope.launch {
                        isRefreshing = true
                        delay(1000)
                        isRefreshing = false
                    }
                }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            GradientCard(
                gradient = AppGradients.TealGradient,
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
                                Icons.Filled.Insights,
                                null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(
                            "📊 آمار و دستاوردها",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            "عملکرد اینترنت شما در یک نگاه",
                            color = Color.White.copy(alpha = 0.95f),
                            fontSize = 13.sp
                        )
                    }
                }
            }

            StatActionCard(
                icon = Icons.Filled.Insights,
                title = "داشبورد آمار",
                subtitle = "نمودار ۷ روز گذشته",
                gradient = Brush.horizontalGradient(listOf(Color(0xFF3F51B5), Color(0xFF5C6BC0))),
                onClick = { navController.navigate("dashboard") }
            )

            StatActionCard(
                icon = Icons.Filled.EmojiEvents,
                title = "دستاوردها",
                subtitle = "۱۵ جایزه برای کسب کردن",
                gradient = Brush.horizontalGradient(listOf(Color(0xFFFF9800), Color(0xFFFFB74D))),
                onClick = { navController.navigate("achievements") }
            )

            StatActionCard(
                icon = Icons.Filled.History,
                title = "تاریخچه تست‌ها",
                subtitle = "همه تست‌های انجام شده",
                gradient = Brush.horizontalGradient(listOf(Color(0xFF795548), Color(0xFF8D6E63))),
                onClick = { navController.navigate("history") }
            )

            StatActionCard(
                icon = Icons.Filled.ShowChart,
                title = "نمودار پیشرفت",
                subtitle = "روند تغییرات سرعت",
                gradient = Brush.horizontalGradient(listOf(Color(0xFF607D8B), Color(0xFF78909C))),
                onClick = { navController.navigate("chart") }
            )

            StatActionCard(
                icon = Icons.Filled.CompareArrows,
                title = "مقایسه قبل و بعد",
                subtitle = "تأثیر بهینه‌سازی",
                gradient = Brush.horizontalGradient(listOf(Color(0xFF4CAF50), Color(0xFF66BB6A))),
                onClick = { navController.navigate("before_after") }
            )

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun StatActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    gradient: Brush,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressedState = interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressedState.value) 0.97f else 1f,
        animationSpec = tween(150)
    )
    
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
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
            Surface(
                modifier = Modifier.size(64.dp),
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(gradient)
                        .clip(RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                modifier = Modifier.size(36.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.ChevronRight,
                        null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
