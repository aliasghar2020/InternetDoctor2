package com.ali.internetdoctor2.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.ui.components.GradientCard
import com.ali.internetdoctor2.ui.components.SkeletonButton
import com.ali.internetdoctor2.ui.components.SkeletonCard
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTab(viewModel: MainViewModel, navController: NavController) {
    val diagnosisResult by viewModel.diagnosisResult.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    val selectedServer by viewModel.selectedServer.collectAsState()
    val scope = rememberCoroutineScope()
    
    // ✅ ✅ ✅ Pull to Refresh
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
                        viewModel.diagnoseNetwork()
                        // صبر کردن تا پایان تست
                        while (viewModel.isAnalyzing.value) {
                            delay(100)
                        }
                        isRefreshing = false
                    }
                }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            // ✅ هدر
            GradientCard(
                gradient = Brush.horizontalGradient(
                    listOf(Color(0xFF4F46E5), Color(0xFF0EA5E9))
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                elevation = 4.dp
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(52.dp),
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.20f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Outlined.Public,
                                    null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "دکتر اینترنت",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "تست سرعت و بهینه‌سازی شبکه",
                                color = Color.White.copy(alpha = 0.90f),
                                fontSize = 13.sp
                            )
                        }
                        IconButton(onClick = { navController.navigate("settings") }) {
                            Icon(
                                Icons.Outlined.Settings,
                                null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        onClick = { navController.navigate("server_selection") },
                        modifier = Modifier.padding(top = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.20f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(selectedServer.flag, fontSize = 14.sp)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                selectedServer.nameFa,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.Outlined.ChevronRight,
                                null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // ✅ دکمه تست سرعت با Skeleton
            if (isAnalyzing) {
                SkeletonButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    height = 150.dp
                )
            } else {
                Surface(
                    onClick = { viewModel.diagnoseNetwork() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(150.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, Color(0xFF4F46E5).copy(alpha = 0.10f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFFEEF2FF), Color(0xFFE0F2FE))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                modifier = Modifier.size(64.dp),
                                shape = CircleShape,
                                color = AppColors.Primary
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Filled.Speed,
                                        null,
                                        tint = Color.White,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "شروع تست سرعت",
                                color = AppColors.PrimaryDark,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "برای شروع ضربه بزنید",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // ✅ کارت نتیجه با Skeleton
            if (isAnalyzing) {
                SkeletonCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    height = 90.dp
                )
            } else {
                diagnosisResult?.let { result ->
                    val healthy = result.isHealthy
                    val accent = if (healthy) AppColors.Success else AppColors.Error
                    val bg = if (healthy) Color(0xFFECFDF5) else Color(0xFFFEF2F2)

                    Surface(
                        onClick = { navController.navigate("result") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = bg,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(48.dp),
                                shape = CircleShape,
                                color = accent.copy(alpha = 0.15f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        if (healthy) Icons.Filled.CheckCircle else Icons.Filled.WarningAmber,
                                        null,
                                        tint = accent,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    if (healthy) "اینترنت شما سالم است" else "نیاز به بررسی دارد",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = accent
                                )
                                Text(
                                    "ضربه برای مشاهده جزئیات",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                Icons.Filled.ChevronRight,
                                null,
                                tint = accent.copy(alpha = 0.6f),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            // ✅ دسترسی سریع
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "دسترسی سریع",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickTile(
                        icon = Icons.Outlined.Public,
                        title = "IP من",
                        gradient = Brush.linearGradient(listOf(Color(0xFF14B8A6), Color(0xFF0EA5E9))),
                        onClick = { navController.navigate("ip_info") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickTile(
                        icon = Icons.Outlined.Dns,
                        title = "DNS",
                        gradient = Brush.linearGradient(listOf(Color(0xFF8B5CF6), Color(0xFF6366F1))),
                        onClick = { navController.navigate("dns_changer") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickTile(
                        icon = Icons.Outlined.Shield,
                        title = "امنیت",
                        gradient = Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFEC4899))),
                        onClick = { navController.navigate("security_test") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickTile(
                        icon = Icons.Outlined.SportsEsports,
                        title = "گیمر",
                        gradient = Brush.linearGradient(listOf(Color(0xFFEC4899), Color(0xFFA855F7))),
                        onClick = { navController.navigate("gamer") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickTile(
                        icon = Icons.Outlined.Router,
                        title = "مودم",
                        gradient = Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF14B8A6))),
                        onClick = { navController.navigate("modem_optimizer") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickTile(
                        icon = Icons.Outlined.Wifi,
                        title = "کانال",
                        gradient = Brush.linearGradient(listOf(Color(0xFF0EA5E9), Color(0xFF6366F1))),
                        onClick = { navController.navigate("wifi_scanner") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun QuickTile(
    icon: ImageVector,
    title: String,
    gradient: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressedState = interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressedState.value) 0.94f else 1f,
        animationSpec = tween(150)
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .height(104.dp)
            .scale(scale),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .clip(RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            icon,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
