package com.ali.internetdoctor2.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.network.GamerTestResult
import com.ali.internetdoctor2.network.GamerNetworkInfo
import com.ali.internetdoctor2.network.GamePingResult
import com.ali.internetdoctor2.network.NATType
import com.ali.internetdoctor2.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamerScreen(navController: NavController) {
    var testResult by remember { mutableStateOf<GamerTestResult?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val gamerNetworkInfo = remember { GamerNetworkInfo() }

    LaunchedEffect(Unit) {
        isLoading = true
        testResult = gamerNetworkInfo.runGamerTest()
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, null, tint = AppColors.Purple)
                        Spacer(Modifier.width(8.dp))
                        Text("حالت گیمر", fontWeight = FontWeight.Bold)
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = AppColors.Purple)
                    Spacer(Modifier.height(16.dp))
                    Text("در حال تست سرورهای بازی...")
                }
            } else {
                testResult?.let { result ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        VpnWarningCard(
                            modifier = Modifier.fillMaxWidth(),
                            customMessage = "VPN پینگ بازی‌ها را به شدت افزایش می‌دهد."
                        )

                        AnimatedCard(index = 0) {
                            GradientCard(
                                gradient = AppGradients.PurpleGradient,
                                modifier = Modifier.fillMaxWidth(),
                                elevation = 12.dp
                            ) {
                                GamingScoreContent(result.gamingScore)
                            }
                        }

                        AnimatedCard(index = 1) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = AppShapes.CardShape,
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        "📊 آمار کلی",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        StatItem("پینگ میانگین", "${result.gameResults.filter { it.ping < 999 }.map { it.ping }.average().toInt()}ms", AppColors.Primary)
                                        StatItem("Jitter", "${result.averageJitter}ms", AppColors.Warning)
                                        StatItem("Packet Loss", "${String.format("%.1f", result.averagePacketLoss)}%", AppColors.Error)
                                    }
                                }
                            }
                        }

                        AnimatedCard(index = 2) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                GradientCard(
                                    gradient = AppGradients.SuccessGradient,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("✅ بهترین سرور", color = Color.White, fontSize = 12.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(result.bestServer, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                GradientCard(
                                    gradient = AppGradients.ErrorGradient,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("❌ بدترین سرور", color = Color.White, fontSize = 12.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(result.worstServer, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }

                        AnimatedCard(index = 3) {
                            GameResultsCard(result.gameResults)
                        }

                        AnimatedCard(index = 4) {
                            BestDnsCard(result.bestDns, result.bestDnsPing)
                        }

                        AnimatedCard(index = 5) {
                            NatTypeCard(result.natType)
                        }

                        AnimatedCard(index = 6) {
                            RecommendationsCard(result.recommendations)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GamingScoreContent(score: Int) {
    val animatedScore = remember { Animatable(0f) }

    LaunchedEffect(score) {
        animatedScore.animateTo(score.toFloat(), tween(1500))
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.EmojiEvents,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(56.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "امتیاز گیمینگ",
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 14.sp
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "${animatedScore.value.toInt()}/100",
            fontSize = 56.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(Modifier.height(12.dp))
        Text(
            when {
                score >= 80 -> "🏆 عالی - آماده بازی حرفه‌ای"
                score >= 60 -> "✅ خوب - بازی روان"
                score >= 40 -> "⚠️ متوسط - ممکن است لگ داشته باشید"
                else -> "❌ ضعیف - نیاز به بهینه‌سازی"
            },
            color = Color.White,
            fontSize = 13.sp
        )
    }
}

@Composable
fun StatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            color = color,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )
    }
}

@Composable
fun GameResultsCard(results: List<GamePingResult>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(
                    icon = Icons.Default.Speed,
                    backgroundColor = AppColors.Purple,
                    iconColor = AppColors.Purple,
                    size = 40.dp
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    "🎮 پینگ بازی‌ها",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(16.dp))

            results.forEachIndexed { index, result ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                result.gameName,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "${result.serverName} • ${result.serverRegion}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "${result.ping}ms",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = when (result.status) {
                                    "excellent" -> AppColors.Success
                                    "good" -> AppColors.Primary
                                    "fair" -> AppColors.Warning
                                    else -> AppColors.Error
                                }
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "J:${result.jitter}ms",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "L:${String.format("%.0f", result.packetLoss)}%",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    if (index < results.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BestDnsCard(dns: String, ping: Long) {
    GradientCard(
        gradient = AppGradients.TealGradient,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Public,
                null,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "🌐 بهترین DNS برای گیم",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    dns,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${ping}ms",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "پینگ",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun NatTypeCard(natType: NATType) {
    val gradient = if (natType.type.contains("Full Cone"))
        AppGradients.SuccessGradient
    else if (natType.type.contains("Restricted"))
        AppGradients.WarningGradient
    else
        AppGradients.ErrorGradient

    GradientCard(gradient = gradient, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Tune,
                null,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    "🔍 نوع NAT",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    natType.type,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            natType.description,
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun RecommendationsCard(recommendations: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(
                    icon = Icons.Default.Warning,
                    backgroundColor = AppColors.Warning,
                    iconColor = AppColors.Warning,
                    size = 40.dp
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    "💡 پیشنهادات بهینه‌سازی",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(12.dp))

            recommendations.forEach { rec ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text("• ", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        rec,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
