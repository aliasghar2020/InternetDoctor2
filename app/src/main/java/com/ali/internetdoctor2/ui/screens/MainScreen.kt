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
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel, navController: NavController) {
    val diagnosisResult by viewModel.diagnosisResult.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Public, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("دکتر اینترنت", fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(Icons.Default.Settings, "تنظیمات")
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
                    Text(
                        "🌐 دکتر اینترنت",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "تست سرعت، تحلیل شبکه و بهینه‌سازی اینترنت",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 14.sp
                    )
                }
            }

            // دکمه شروع تست
            AnimatedCard(index = 1) {
                Button(
                    onClick = { viewModel.diagnoseNetwork() },
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                    enabled = !isAnalyzing
                ) {
                    if (isAnalyzing) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                        Spacer(Modifier.width(12.dp))
                        Text("در حال تست...", color = Color.White, fontSize = 18.sp)
                    } else {
                        Icon(Icons.Default.Speed, null, tint = Color.White, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("شروع تست سرعت", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // نمایش نتیجه
            diagnosisResult?.let { result ->
                AnimatedCard(index = 2) {
                    Button(
                        onClick = { navController.navigate("result") },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = AppShapes.ButtonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (result.isHealthy) AppColors.Success else AppColors.Error
                        )
                    ) {
                        Icon(Icons.Default.Assessment, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("مشاهده نتایج", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // بخش ابزارهای اصلی
            Text("🛠️ ابزارهای اصلی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            // IP من
            AnimatedCard(index = 3) {
                Button(
                    onClick = { navController.navigate("ip_info") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Teal)
                ) {
                    Icon(Icons.Default.Public, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("🌐 IP من", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // تغییر DNS
            AnimatedCard(index = 4) {
                Button(
                    onClick = { navController.navigate("dns_changer") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Purple)
                ) {
                    Icon(Icons.Default.Dns, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("🔒 تغییر DNS", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // تست امنیت
            AnimatedCard(index = 5) {
                Button(
                    onClick = { navController.navigate("security_test") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Error)
                ) {
                    Icon(Icons.Default.Shield, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("🛡️ تست امنیت", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // حالت گیمر
            AnimatedCard(index = 6) {
                Button(
                    onClick = { navController.navigate("gamer") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Pink)
                ) {
                    Icon(Icons.Default.SportsEsports, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("🎮 حالت گیمر", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // بهینه‌ساز مودم
            AnimatedCard(index = 7) {
                Button(
                    onClick = { navController.navigate("modem_optimizer") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Success)
                ) {
                    Icon(Icons.Default.Router, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("📡 بهینه‌ساز مودم", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // پنل مودم
            AnimatedCard(index = 8) {
                Button(
                    onClick = { navController.navigate("modem_list") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7))
                ) {
                    Icon(Icons.Default.Language, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("🌍 پنل مودم", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // اسکن کانال WiFi
            AnimatedCard(index = 9) {
                Button(
                    onClick = { navController.navigate("wifi_scanner") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009688))
                ) {
                    Icon(Icons.Default.Wifi, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("📶 اسکن کانال WiFi", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // کنترل دستگاه‌ها
            AnimatedCard(index = 10) {
                Button(
                    onClick = { navController.navigate("device_control") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))
                ) {
                    Icon(Icons.Default.Devices, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("📱 کنترل دستگاه‌ها", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // بخش تست‌های پیشرفته
            Text("🔬 تست‌های پیشرفته", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            // ✅ تست Throttling
            AnimatedCard(index = 11) {
                Button(
                    onClick = { navController.navigate("throttling_test") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Warning)
                ) {
                    Icon(Icons.Default.Speed, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("⚡ تست Throttling", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // ✅ Traceroute
            AnimatedCard(index = 12) {
                Button(
                    onClick = { navController.navigate("traceroute") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Teal)
                ) {
                    Icon(Icons.Default.Map, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("🗺️ Traceroute", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // ✅ تست VoIP
            AnimatedCard(index = 13) {
                Button(
                    onClick = { navController.navigate("voip_test") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Purple)
                ) {
                    Icon(Icons.Default.Phone, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("📞 تست VoIP", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // ✅ تست Streaming
            AnimatedCard(index = 14) {
                Button(
                    onClick = { navController.navigate("streaming_test") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Pink)
                ) {
                    Icon(Icons.Default.PlayCircle, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("🎬 تست Streaming", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // ✅ تست MITM
            AnimatedCard(index = 15) {
                Button(
                    onClick = { navController.navigate("mitm_test") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Error)
                ) {
                    Icon(Icons.Default.Security, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("🔒 تست MITM", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // بخش ابزارهای دیگر
            Text("📊 ابزارهای دیگر", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            // تاریخچه
            AnimatedCard(index = 16) {
                Button(
                    onClick = { navController.navigate("history") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF795548))
                ) {
                    Icon(Icons.Default.History, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("📋 تاریخچه", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // نمودار
            AnimatedCard(index = 17) {
                Button(
                    onClick = { navController.navigate("chart") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF607D8B))
                ) {
                    Icon(Icons.Default.ShowChart, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("📈 نمودار", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // ✅ ✅ ✅ داشبورد آمار
            AnimatedCard(index = 18) {
                Button(
                    onClick = { navController.navigate("dashboard") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F51B5))
                ) {
                    Icon(Icons.Default.Insights, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("📊 داشبورد آمار", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // ✅ ✅ ✅ دستاوردها
            AnimatedCard(index = 19) {
                Button(
                    onClick = { navController.navigate("achievements") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                ) {
                    Icon(Icons.Default.EmojiEvents, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("🏆 دستاوردها", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // مقایسه قبل و بعد
            AnimatedCard(index = 20) {
                Button(
                    onClick = { navController.navigate("before_after") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Icon(Icons.Default.CompareArrows, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("🔄 مقایسه قبل و بعد", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
