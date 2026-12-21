package com.ali.internetdoctor2.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.network.GamerServerPinger
import com.ali.internetdoctor2.network.PingResult
import com.ali.internetdoctor2.service.GameBoosterService
import com.ali.internetdoctor2.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamerScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    var pingResults by remember { mutableStateOf<List<PingResult>>(emptyList()) }
    var isPinging by remember { mutableStateOf(false) }
    var selectedGame by remember { mutableStateOf<String?>(null) }
    var isBoosterActive by remember { mutableStateOf(GameBoosterService.isServiceRunning()) }
    var pingHistory by remember { mutableStateOf<List<Long>>(emptyList()) }
    var isMonitoring by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SportsEsports, null, tint = AppColors.Purple)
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ✅ ✅ ✅ هدر - با Column درست (متن‌ها زیر هم)
            AnimatedCard(index = 0) {
                GradientCard(
                    gradient = AppGradients.PurpleGradient,
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 12.dp
                ) {
                    Text(
                        "🎮 حالت گیمر پیشرفته",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "پینگ سرورهای بازی، بهترین سرور و Game Booster",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                }
            }

            // ✅ ✅ ✅ دکمه Game Booster
            AnimatedCard(index = 1) {
                Surface(
                    onClick = {
                        if (isBoosterActive) {
                            GameBoosterService.stop(context)
                            isBoosterActive = false
                            isMonitoring = false
                        } else {
                            GameBoosterService.start(context)
                            isBoosterActive = true
                            isMonitoring = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isBoosterActive) AppGradients.SuccessGradient 
                                else AppGradients.ErrorGradient
                            )
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (isBoosterActive) Icons.Default.CheckCircle else Icons.Default.Bolt,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (isBoosterActive) "⚡ Game Booster فعال است" else "⚡ فعال‌سازی Game Booster",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                if (isBoosterActive) "بهینه‌سازی شبکه برای بازی در حال انجام است" 
                                else "کلیک کنید تا شبکه برای بازی بهینه شود",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 12.sp
                            )
                        }
                        if (isBoosterActive) {
                            val infinite = rememberInfiniteTransition(label = "pulse")
                            val scaleValue by infinite.animateFloat(
                                initialValue = 0.9f, targetValue = 1.1f,
                                animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
                                label = "s"
                            )
                            Icon(
                                Icons.Default.FiberManualRecord,
                                null,
                                tint = Color(0xFF00E676),
                                modifier = Modifier.size(16.dp).scale(scaleValue)
                            )
                        }
                    }
                }
            }

            // ✅ ✅ ✅ نمودار پینگ لحظه‌ای
            if (isMonitoring) {
                LaunchedEffect(Unit) {
                    while (isMonitoring) {
                        try {
                            val ping = GamerServerPinger.pingAllServers().firstOrNull()?.pingMs ?: 0
                            pingHistory = (pingHistory + ping).takeLast(30)
                        } catch (e: Exception) { }
                        delay(3000)
                    }
                }

                AnimatedCard(index = 2) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ShowChart, null, tint = AppColors.Purple)
                                Spacer(Modifier.width(8.dp))
                                Text("📈 نمودار پینگ لحظه‌ای", fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(12.dp))
                            
                            if (pingHistory.isNotEmpty()) {
                                PingChart(pingHistory = pingHistory)
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("آخرین پینگ: ${pingHistory.last()} ms", fontSize = 12.sp)
                                    Text("میانگین: ${pingHistory.average().toLong()} ms", fontSize = 12.sp)
                                }
                            } else {
                                Text("در حال جمع‌آوری داده...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // ✅ ✅ ✅ انتخاب بازی - با اسکرول افقی برای جلوگیری از شکستن PUBG
            AnimatedCard(index = 3) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("🎯 انتخاب بازی", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(12.dp))
                        
                        val games = listOf("همه", "Valorant", "CS2", "Fortnite", "PUBG", "Dota 2")
                        
                        // ✅ ✅ ✅ Row با اسکرول افقی - PUBG دیگر عمودی نمی‌شود
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            games.forEach { game ->
                                FilterChip(
                                    selected = selectedGame == game || (game == "همه" && selectedGame == null),
                                    onClick = { 
                                        selectedGame = if (game == "همه") null else game
                                    },
                                    label = { 
                                        Text(
                                            game, 
                                            fontSize = 12.sp,
                                            maxLines = 1
                                        ) 
                                    },
                                    modifier = Modifier.height(36.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ✅ ✅ ✅ دکمه تست پینگ
            AnimatedCard(index = 4) {
                Button(
                    onClick = {
                        isPinging = true
                        scope.launch {
                            try {
                                pingResults = GamerServerPinger.pingAllServers()
                            } catch (e: Exception) {
                                // خطا را نادیده بگیر
                            }
                            isPinging = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Purple),
                    enabled = !isPinging
                ) {
                    if (isPinging) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White)
                        Spacer(Modifier.width(10.dp))
                        Text("در حال پینگ...", color = Color.White)
                    } else {
                        Icon(Icons.Default.Speed, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("تست پینگ سرورهای بازی", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // ✅ ✅ ✅ نمایش نتایج
            if (pingResults.isNotEmpty()) {
                val filtered = if (selectedGame != null) {
                    pingResults.filter { it.server.game == selectedGame }
                } else {
                    pingResults
                }

                val best = filtered.minByOrNull { it.pingMs }
                if (best != null) {
                    AnimatedCard(index = 5) {
                        GradientCard(
                            gradient = AppGradients.SuccessGradient,
                            modifier = Modifier.fillMaxWidth(),
                            elevation = 8.dp
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.EmojiEvents, null, tint = Color.White, modifier = Modifier.size(32.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("🏆 بهترین سرور", color = Color.White, fontSize = 14.sp)
                                    Text(
                                        "${best.server.icon} ${best.server.name}",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "${best.pingMs} ms",
                                        color = Color.White,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        when {
                                            best.pingMs < 50 -> "🏆 عالی"
                                            best.pingMs < 100 -> "👍 خوب"
                                            best.pingMs < 150 -> "⚠️ متوسط"
                                            else -> "❌ ضعیف"
                                        },
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Text("📊 همه سرورها", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                filtered.forEachIndexed { index, result ->
                    AnimatedCard(index = 6 + index) {
                        ServerPingCard(result = result, isBest = result == best)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// ✅ ✅ ✅ کارت پینگ سرور
@Composable
fun ServerPingCard(result: PingResult, isBest: Boolean) {
    val pingColor = when {
        result.pingMs < 50 -> AppColors.Success
        result.pingMs < 100 -> Color(0xFFFFC107)
        result.pingMs < 150 -> Color(0xFFFF9800)
        else -> AppColors.Error
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.CardShape,
        colors = CardDefaults.cardColors(
            containerColor = if (isBest) AppColors.Success.copy(alpha = 0.1f) 
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(result.server.icon, fontSize = 28.sp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    result.server.name,
                    fontWeight = if (isBest) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 14.sp
                )
                Text(
                    "${result.server.game} • ${result.server.region}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    if (result.isReachable) "${result.pingMs} ms" else "❌",
                    color = pingColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                if (result.packetLoss > 0) {
                    Text(
                        "افت: ${String.format("%.0f", result.packetLoss)}%",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// ✅ ✅ ✅ نمودار پینگ لحظه‌ای
@Composable
fun PingChart(pingHistory: List<Long>) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        if (pingHistory.isEmpty()) return@Canvas
        
        val maxPing = pingHistory.max().toFloat().coerceAtLeast(100f)
        val width = size.width
        val height = size.height
        val stepX = width / (pingHistory.size - 1).coerceAtLeast(1)
        
        // خطوط افقی پس‌زمینه
        for (i in 0..4) {
            val y = height * (i / 4f)
            drawLine(
                color = Color.LightGray.copy(alpha = 0.3f),
                start = Offset(0f, y),
                end = Offset(width, y),
                strokeWidth = 1f
            )
        }
        
        // خط پینگ
        val path = Path()
        pingHistory.forEachIndexed { index, ping ->
            val x = index * stepX
            val y = height - (ping / maxPing) * height
            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }
        
        drawPath(
            path = path,
            color = AppColors.Purple,
            style = Stroke(width = 3f, cap = StrokeCap.Round)
        )
        
        // نقاط
        pingHistory.forEachIndexed { index, ping ->
            val x = index * stepX
            val y = height - (ping / maxPing) * height
            drawCircle(
                color = AppColors.Purple,
                radius = 4f,
                center = Offset(x, y)
            )
        }
    }
}
