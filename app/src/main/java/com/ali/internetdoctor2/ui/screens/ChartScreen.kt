package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ali.internetdoctor2.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChartScreen(viewModel: MainViewModel, navController: NavController) {
    val history by viewModel.history.collectAsState()
    val reversedHistory = history.reversed()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("نمودار روند کیفیت") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (reversedHistory.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("هنوز داده‌ای برای نمایش وجود ندارد")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                ChartSection(title = "روند پینگ (ms)", values = reversedHistory.map { it.pingMs.toFloat() }, color = Color(0xFF4CAF50))
                Spacer(Modifier.height(24.dp))
                ChartSection(title = "روند جیتر (ms)", values = reversedHistory.map { it.jitterMs.toFloat() }, color = Color(0xFFFF9800))
                Spacer(Modifier.height(24.dp))
                ChartSection(title = "روند سرعت دانلود (Mbps)", values = reversedHistory.map { it.downloadSpeed.toFloat() }, color = Color(0xFF2196F3))
            }
        }
    }
}

@Composable
fun ChartSection(title: String, values: List<Float>, color: Color) {
    Text(title, style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(8.dp))
    
    val maxValue = values.maxOrNull() ?: 1f
    val safeMaxValue = if (maxValue == 0f) 1f else maxValue

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
    ) {
        val width = size.width
        val height = size.height
        val stepX = width / (values.size - 1).coerceAtLeast(1)

        val path = Path()
        values.forEachIndexed { index, value ->
            val x = index * stepX
            val y = height - (value / safeMaxValue) * height
            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }

        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 4f)
        )

        values.forEachIndexed { index, value ->
            val x = index * stepX
            val y = height - (value / safeMaxValue) * height
            drawCircle(
                color = color,
                radius = 6f,
                center = Offset(x, y)
            )
        }
    }
}
