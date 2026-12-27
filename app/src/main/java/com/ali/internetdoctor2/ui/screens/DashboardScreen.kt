package com.ali.internetdoctor2.ui.screens

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.data.DailyStats
import com.ali.internetdoctor2.data.StatsRepository
import com.ali.internetdoctor2.data.WeeklyStats
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.utils.AchievementManager
import com.ali.internetdoctor2.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: MainViewModel, navController: NavController) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val statsRepository = remember { StatsRepository(context) }

    var weeklyStats by remember { mutableStateOf<WeeklyStats?>(null) }
    var streak by remember { mutableStateOf(0) }
    var progressPercent by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        scope.launch {
            weeklyStats = statsRepository.getWeeklyStats()
            streak = statsRepository.getTestStreak()
            progressPercent = AchievementManager.getProgressPercentage(context)
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Insights, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("داشبورد آمار", fontWeight = FontWeight.Bold)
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
            // هدر
            AnimatedCard(index = 0) {
                GradientCard(
                    gradient = AppGradients.BlueGradient,
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 12.dp
                ) {
                    Text("📊 داشبورد آمار", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("عملکرد ۷ روز گذشته اینترنت شما", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                val stats = weeklyStats
                if (stats != null && stats.totalTests > 0) {
                    // ✅ کارت‌های خلاصه
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCard(
                            value = "${stats.totalTests}",
                            label = "تعداد تست",
                            icon = Icons.Default.Science,
                            color = AppColors.Primary,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            value = "${stats.healthPercentage}%",
                            label = "سلامت",
                            icon = Icons.Default.Favorite,
                            color = AppColors.Success,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            value = "$streak",
                            label = "روز پیوسته",
                            icon = Icons.Default.LocalFireDepartment,
                            color = AppColors.Warning,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // ✅ نمودار دانلود ۷ روزه
                    AnimatedCard(index = 1) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapes.CardShape,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.TrendingUp, null, tint = AppColors.Success)
                                    Spacer(Modifier.width(8.dp))
                                    Text("📈 روند دانلود (۷ روز)", fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(16.dp))
                                DownloadChart(
                                    days = stats.days,
                                    color = AppColors.Success
                                )
                            }
                        }
                    }

                    // ✅ نمودار پینگ ۷ روزه
                    AnimatedCard(index = 2) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapes.CardShape,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Timer, null, tint = AppColors.Primary)
                                    Spacer(Modifier.width(8.dp))
                                    Text("⏱️ روند پینگ (۷ روز)", fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(16.dp))
                                PingChart(
                                    days = stats.days,
                                    color = AppColors.Primary
                                )
                            }
                        }
                    }

                    // ✅ بهترین و بدترین روز
                    AnimatedCard(index = 3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            stats.bestDay?.let { best ->
                                HighlightCard(
                                    title = "🏆 بهترین روز",
                                    date = formatDayName(best.date),
                                    value = "${String.format("%.1f", best.avgDownload)} Mbps",
                                    color = AppColors.Success,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            stats.worstDay?.let { worst ->
                                HighlightCard(
                                    title = "📉 بدترین روز",
                                    date = formatDayName(worst.date),
                                    value = "${String.format("%.1f", worst.avgDownload)} Mbps",
                                    color = AppColors.Error,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // ✅ جدول روزانه
                    AnimatedCard(index = 4) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapes.CardShape,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("📅 جزئیات روزانه", fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(12.dp))
                                stats.days.forEach { day: DailyStats ->
                                    if (day.testCount > 0) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                formatDayName(day.date),
                                                modifier = Modifier.width(80.dp),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("📥 ${String.format("%.1f", day.avgDownload)} Mbps", fontSize = 11.sp)
                                                Text("⏱️ ${day.avgPing}ms", fontSize = 11.sp)
                                            }
                                            Text(
                                                "${day.testCount} تست",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                                    }
                                }
                            }
                        }
                    }

                    // ✅ پیشرفت achievements
                    AnimatedCard(index = 5) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapes.CardShape,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.EmojiEvents, null, tint = AppColors.Warning)
                                    Spacer(Modifier.width(8.dp))
                                    Text("🏆 دستاوردها", fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(12.dp))
                                LinearProgressIndicator(
                                    progress = { progressPercent / 100f },
                                    modifier = Modifier.fillMaxWidth().height(12.dp),
                                    color = AppColors.Warning,
                                    trackColor = MaterialTheme.colorScheme.surface
                                )
                                Spacer(Modifier.height(8.dp))
                                Text("$progressPercent% از دستاوردها باز شده", fontSize = 12.sp)
                                Spacer(Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = { navController.navigate("achievements") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = AppShapes.ButtonShape
                                ) {
                                    Text("مشاهده همه دستاوردها")
                                }
                            }
                        }
                    }
                } else {
                    // ✅ حالت خالی
                    AnimatedCard(index = 1) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapes.CardShape,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Default.BarChart,
                                    null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                    modifier = Modifier.size(80.dp)
                                )
                                Spacer(Modifier.height(16.dp))
                                Text("هنوز داده‌ای برای نمایش نیست", fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Text("ابتدا چند تست سرعت انجام دهید", fontSize = 13.sp)
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = { navController.navigate("main") },
                                    shape = AppShapes.ButtonShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
                                ) {
                                    Icon(Icons.Default.Speed, null, tint = Color.White)
                                    Spacer(Modifier.width(8.dp))
                                    Text("شروع تست", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

// ✅ ✅ ✅ کارت آمار کوچک
@Composable
fun StatCard(
    value: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = AppShapes.CardShape,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(4.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = color)
            Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ✅ ✅ ✅ کارت برجسته (بهترین/بدترین)
@Composable
fun HighlightCard(
    title: String,
    date: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = AppShapes.CardShape,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = color)
            Spacer(Modifier.height(4.dp))
            Text(date, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = color)
        }
    }
}

// ✅ ✅ ✅ نمودار دانلود - با drawIntoCanvas صحیح
@Composable
fun DownloadChart(days: List<DailyStats>, color: Color) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
    ) {
        val validDays = days.filter { it.testCount > 0 }
        if (validDays.isEmpty()) return@Canvas

        val maxSpeed = validDays.maxOf { it.avgDownload }.coerceAtLeast(1.0).toFloat()
        val stepX = size.width / (days.size - 1).coerceAtLeast(1)
        val chartHeight = size.height - 30f

        // خطوط افقی پس‌زمینه
        for (i in 0..3) {
            val y = chartHeight * (i.toFloat() / 3f)
            drawLine(
                color = Color.LightGray.copy(alpha = 0.3f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f
            )
        }

        // خط نمودار
        val path = Path()
        days.forEachIndexed { index: Int, day: DailyStats ->
            val x = index.toFloat() * stepX
            val y = chartHeight - (day.avgDownload.toFloat() / maxSpeed) * chartHeight
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        // پر کردن زیر نمودار
        val fillPath = Path().apply {
            addPath(path)
            lineTo(size.width, chartHeight)
            lineTo(0f, chartHeight)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(color.copy(alpha = 0.3f), color.copy(alpha = 0.05f))
            )
        )

        drawPath(path = path, color = color, style = Stroke(width = 3f, cap = StrokeCap.Round))

        // نقاط
        days.forEachIndexed { index: Int, day: DailyStats ->
            if (day.testCount > 0) {
                val x = index.toFloat() * stepX
                val y = chartHeight - (day.avgDownload.toFloat() / maxSpeed) * chartHeight
                drawCircle(color = color, radius = 5f, center = Offset(x, y))
                drawCircle(color = Color.White, radius = 2f, center = Offset(x, y))
            }
        }

        // ✅ ✅ ✅ برچسب‌های روز با drawIntoCanvas
        val dayNames = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
        drawIntoCanvas { canvas ->
            val paint = Paint().apply {
                this.color = android.graphics.Color.GRAY
                textSize = 28f
            }
            days.forEachIndexed { index: Int, _: DailyStats ->
                val x = index.toFloat() * stepX
                canvas.nativeCanvas.drawText(dayNames[index], x - 10f, size.height - 5f, paint)
            }
        }
    }
}

// ✅ ✅ ✅ نمودار پینگ - با drawIntoCanvas صحیح
@Composable
fun PingChart(days: List<DailyStats>, color: Color) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
    ) {
        val validDays = days.filter { it.testCount > 0 }
        if (validDays.isEmpty()) return@Canvas

        val maxPing = validDays.maxOf { it.avgPing }.coerceAtLeast(100).toFloat()
        val stepX = size.width / (days.size - 1).coerceAtLeast(1)
        val chartHeight = size.height - 30f

        for (i in 0..3) {
            val y = chartHeight * (i.toFloat() / 3f)
            drawLine(
                color = Color.LightGray.copy(alpha = 0.3f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f
            )
        }

        val path = Path()
        days.forEachIndexed { index: Int, day: DailyStats ->
            val x = index.toFloat() * stepX
            val y = chartHeight - (day.avgPing.toFloat() / maxPing) * chartHeight
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(path = path, color = color, style = Stroke(width = 3f, cap = StrokeCap.Round))

        days.forEachIndexed { index: Int, day: DailyStats ->
            if (day.testCount > 0) {
                val x = index.toFloat() * stepX
                val y = chartHeight - (day.avgPing.toFloat() / maxPing) * chartHeight
                drawCircle(color = color, radius = 5f, center = Offset(x, y))
            }
        }

        // ✅ ✅ ✅ برچسب‌های روز
        val dayNames = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
        drawIntoCanvas { canvas ->
            val paint = Paint().apply {
                this.color = android.graphics.Color.GRAY
                textSize = 28f
            }
            days.forEachIndexed { index: Int, _: DailyStats ->
                val x = index.toFloat() * stepX
                canvas.nativeCanvas.drawText(dayNames[index], x - 10f, size.height - 5f, paint)
            }
        }
    }
}

private fun formatDayName(date: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("EEE", Locale("fa"))
        val dateObj = inputFormat.parse(date)
        if (dateObj != null) outputFormat.format(dateObj) else date
    } catch (e: Exception) {
        date
    }
}
