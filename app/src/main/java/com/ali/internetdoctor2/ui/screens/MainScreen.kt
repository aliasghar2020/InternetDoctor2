package com.ali.internetdoctor2.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ali.internetdoctor2.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel, navController: NavController) {
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    val isMonitoring by viewModel.isMonitoring.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("دکتر اینترنت") },
                actions = {
                    // ✅ آیکون بهینه‌ساز مودم (جدید)
                    IconButton(onClick = { navController.navigate("modem_optimizer") }) {
                        Icon(Icons.Default.Settings, "بهینه‌ساز مودم")
                    }
                    // ✅ آیکون حالت گیمر
                    IconButton(onClick = { navController.navigate("gamer") }) {
                        Icon(Icons.Default.SportsEsports, "حالت گیمر")
                    }
                    // ✅ آیکون تست‌های پیشرفته
                    IconButton(onClick = { navController.navigate("advanced") }) {
                        Icon(Icons.Default.Info, "تست‌های پیشرفته")
                    }
                    // ✅ آیکون راهنما
                    IconButton(onClick = { navController.navigate("guide") }) {
                        Icon(Icons.Default.HelpOutline, "راهنما")
                    }
                    // ✅ آیکون نمودار
                    IconButton(onClick = { navController.navigate("chart") }) {
                        Icon(Icons.Default.ShowChart, "نمودار")
                    }
                    // ✅ آیکون تاریخچه
                    IconButton(onClick = { navController.navigate("history") }) {
                        Icon(Icons.Default.History, "تاریخچه")
                    }
                    // ✅ آیکون سرورها
                    IconButton(onClick = { navController.navigate("server_map") }) {
                        Icon(Icons.Default.LocationOn, "سرورها")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                val infiniteTransition = rememberInfiniteTransition(label = "icon")
                val rotation by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(3000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "rotation"
                )

                Icon(
                    Icons.Default.BugReport,
                    "Icon",
                    modifier = Modifier
                        .size(120.dp)
                        .rotate(if (isAnalyzing) rotation else 0f),
                    tint = MaterialTheme.colorScheme.primary
                )

                Button(
                    onClick = {
                        viewModel.diagnoseNetwork()
                        navController.navigate("result")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = !isAnalyzing
                ) {
                    if (isAnalyzing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("در حال آنالیز...")
                    } else {
                        Icon(Icons.Default.Speed, null)
                        Spacer(Modifier.width(8.dp))
                        Text("شروع تشخیص خط و مودم")
                    }
                }

                OutlinedButton(
                    onClick = { viewModel.toggleMonitoring() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        if (isMonitoring) Icons.Default.Stop else Icons.Default.MonitorHeart,
                        null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (isMonitoring) "توقف مانیتورینگ" else "شروع مانیتورینگ پس‌زمینه")
                }

                OutlinedButton(
                    onClick = { navController.navigate("modem_list") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Language, null)
                    Spacer(Modifier.width(8.dp))
                    Text("پنل مودم")
                }
            }
        }
    }
}
