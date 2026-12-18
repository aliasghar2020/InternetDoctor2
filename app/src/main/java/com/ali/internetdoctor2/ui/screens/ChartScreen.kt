package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChartScreen(viewModel: MainViewModel, navController: NavController) {
    val history by viewModel.history.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ShowChart, null, tint = AppColors.Success)
                        Spacer(Modifier.width(8.dp))
                        Text("نمودار روند", fontWeight = FontWeight.Bold)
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
        if (history.size < 2) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.ShowChart,
                        null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text("برای نمایش نمودار حداقل ۲ تست نیاز است")
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // کارت آمار کلی
                AnimatedCard(index = 0) {
                    GradientCard(
                        gradient = AppGradients.SuccessGradient,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "📊 آمار کلی",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            val avgPing = history.map { it.pingMs }.average()
                            val avgDl = history.map { it.downloadSpeed }.average()
                            val healthyRate = history.count { it.isHealthy } * 100 / history.size

                            ChartStat("میانگین پینگ", "${avgPing.toInt()}ms")
                            ChartStat("میانگین دانلود", "${String.format("%.1f", avgDl)}Mbps")
                            ChartStat("نرخ سلامت", "$healthyRate%")
                        }
                    }
                }

                // نمودار پینگ
                AnimatedCard(index = 1) {
                    ChartCard(
                        title = "📈 روند پینگ (ms)",
                        gradient = AppGradients.BlueGradient,
                        values = history.map { it.pingMs.toFloat() }
                    )
                }

                // نمودار دانلود
                AnimatedCard(index = 2) {
                    ChartCard(
                        title = "📥 روند دانلود (Mbps)",
                        gradient = AppGradients.SuccessGradient,
                        values = history.map { it.downloadSpeed.toFloat() }
                    )
                }

                // نمودار سیگنال
                AnimatedCard(index = 3) {
                    ChartCard(
                        title = "📶 روند سیگنال (dBm)",
                        gradient = AppGradients.PurpleGradient,
                        values = history.map { it.signalDbm.toFloat() }
                    )
                }

                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun ChartStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            label,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 11.sp
        )
    }
}

@Composable
fun ChartCard(title: String, gradient: androidx.compose.ui.graphics.Brush, values: List<Float>) {
    if (values.isEmpty()) return

    val maxValue = values.maxOrNull() ?: 0f
    val minValue = values.minOrNull() ?: 0f
    val range = (maxValue - minValue).coerceAtLeast(1f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                val width = size.width
                val height = size.height
                val padding = 16.dp.toPx()
                val chartWidth = width - padding * 2
                val chartHeight = height - padding * 2

                // خط پایه
                drawLine(
                    color = Color.LightGray.copy(alpha = 0.3f),
                    start = Offset(padding, height - padding),
                    end = Offset(width - padding, height - padding),
                    strokeWidth = 2f
                )

                // خط نمودار
                val path = Path()
                val points = values.mapIndexed { index, value ->
                    val x = padding + (index.toFloat() / (values.size - 1).coerceAtLeast(1f)) * chartWidth
                    val normalizedValue = (value - minValue) / range
                    val y = height - padding - normalizedValue * chartHeight
                    Offset(x, y)
                }

                if (points.isNotEmpty()) {
                    path.moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        path.lineTo(points[i].x, points[i].y)
                    }
                    drawPath(
                        path = path,
                        color = AppColors.Primary,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // نقاط
                    points.forEach { point ->
                        drawCircle(
                            color = AppColors.Primary,
                            radius = 6.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 3.dp.toPx(),
                            center = point
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "کمینه: ${minValue.toInt()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "بیشینه: ${maxValue.toInt()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
