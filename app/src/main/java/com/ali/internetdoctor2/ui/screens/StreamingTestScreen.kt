package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.network.StreamingTester
import com.ali.internetdoctor2.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StreamingTestScreen(navController: NavController) {
    val scope = rememberCoroutineScope()  // ✅ ✅ ✅ اضافه شد
    var isTesting by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<com.ali.internetdoctor2.network.StreamingResult?>(null) }
    val tester = remember { StreamingTester() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PlayCircle, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("تست Streaming", fontWeight = FontWeight.Bold)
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
            AnimatedCard(index = 0) {
                GradientCard(
                    gradient = AppGradients.PinkGradient,
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 12.dp
                ) {
                    Text("🎬 تست کیفیت Streaming", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("بررسی کیفیت پخش ویدیو", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                }
            }

            AnimatedCard(index = 1) {
                Button(
                    onClick = {
                        isTesting = true
                        result = null
                        scope.launch {  // ✅ ✅ ✅ اصلاح شد
                            result = tester.testStreamingQuality()
                            isTesting = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                    enabled = !isTesting
                ) {
                    if (isTesting) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White)
                        Spacer(Modifier.width(10.dp))
                        Text("در حال تست...", color = Color.White)
                    } else {
                        Icon(Icons.Default.PlayCircle, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("شروع تست Streaming", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            result?.let { res ->
                AnimatedCard(index = 2) {
                    GradientCard(
                        gradient = AppGradients.SuccessGradient,
                        modifier = Modifier.fillMaxWidth(),
                        elevation = 8.dp
                    ) {
                        Text("🎯 کیفیت پیشنهادی", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(res.recommendedQuality.name, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("سرعت: ${String.format("%.2f", res.downloadSpeed)} Mbps", color = Color.White.copy(alpha = 0.9f))
                    }
                }

                AnimatedCard(index = 3) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("✅ کیفیت‌های پشتیبانی شده", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(12.dp))
                            res.supportedQualities.filter { it.supported }.forEach { q ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CheckCircle, null, tint = AppColors.Success, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(q.name, fontWeight = FontWeight.Medium)
                                    Spacer(Modifier.weight(1f))
                                    Text("${String.format("%.1f", q.requiredSpeed)} Mbps", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                AnimatedCard(index = 4) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("❌ کیفیت‌های پشتیبانی نشده", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(12.dp))
                            res.supportedQualities.filter { !it.supported }.forEach { q ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Cancel, null, tint = AppColors.Error, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(q.name, fontWeight = FontWeight.Medium)
                                    Spacer(Modifier.weight(1f))
                                    Text("${String.format("%.1f", q.requiredSpeed)} Mbps", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                AnimatedCard(index = 5) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("📝 جزئیات", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text(res.details, fontSize = 13.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}
