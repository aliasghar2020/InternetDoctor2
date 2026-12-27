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
import com.ali.internetdoctor2.network.VoipTester
import com.ali.internetdoctor2.network.VoipQuality
import com.ali.internetdoctor2.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoipTestScreen(navController: NavController) {
    val scope = rememberCoroutineScope()
    var isTesting by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<com.ali.internetdoctor2.network.VoipResult?>(null) }
    val tester = remember { VoipTester() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Phone, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("تست VoIP", fontWeight = FontWeight.Bold)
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
                    gradient = AppGradients.PurpleGradient,
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 12.dp
                ) {
                    Text("📞 تست کیفیت VoIP", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("بررسی کیفیت تماس‌های اینترنتی", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                }
            }

            AnimatedCard(index = 1) {
                Button(
                    onClick = {
                        isTesting = true
                        result = null
                        scope.launch {
                            result = tester.testVoipQuality()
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
                        Icon(Icons.Default.Phone, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("شروع تست VoIP", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            result?.let { res ->
                AnimatedCard(index = 2) {
                    GradientCard(
                        gradient = when (res.quality) {
                            VoipQuality.EXCELLENT -> AppGradients.SuccessGradient
                            VoipQuality.GOOD -> AppGradients.BlueGradient
                            VoipQuality.FAIR -> AppGradients.WarningGradient
                            VoipQuality.POOR -> AppGradients.ErrorGradient
                            VoipQuality.BAD -> AppGradients.ErrorGradient
                        },
                        modifier = Modifier.fillMaxWidth(),
                        elevation = 8.dp
                    ) {
                        Text("🎯 امتیاز MOS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("${String.format("%.2f", res.mosScore)} / 5.0", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("کیفیت: ${getQualityLabel(res.quality)}", color = Color.White, fontSize = 14.sp)
                    }
                }

                AnimatedCard(index = 3) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("📊 معیارها", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(12.dp))
                            
                            // ✅ ✅ ✅ به جای InfoRow، از Row+Text استفاده می‌کنیم
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("تأخیر (Latency)", style = MaterialTheme.typography.bodyMedium)
                                Text("${res.latency}ms", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("جیتر (Jitter)", style = MaterialTheme.typography.bodyMedium)
                                Text("${res.jitter}ms", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("افت بسته", style = MaterialTheme.typography.bodyMedium)
                                Text("${String.format("%.1f", res.packetLoss)}%", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Codec پیشنهادی", style = MaterialTheme.typography.bodyMedium)
                                Text(res.codec, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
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

private fun getQualityLabel(quality: VoipQuality): String {
    return when (quality) {
        VoipQuality.EXCELLENT -> "عالی"
        VoipQuality.GOOD -> "خوب"
        VoipQuality.FAIR -> "متوسط"
        VoipQuality.POOR -> "ضعیف"
        VoipQuality.BAD -> "بسیار ضعیف"
    }
}
