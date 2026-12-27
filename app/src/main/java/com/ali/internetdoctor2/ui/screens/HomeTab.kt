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
fun HomeTab(viewModel: MainViewModel, navController: NavController) {
    val diagnosisResult by viewModel.diagnosisResult.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "🌐 دکتر اینترنت",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "تست سرعت و بهینه‌سازی اینترنت",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 13.sp
                        )
                    }
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(Icons.Default.Settings, null, tint = Color.White)
                    }
                }
            }
        }

        // ✅ دکمه اصلی تست سرعت
        AnimatedCard(index = 1) {
            Button(
                onClick = { viewModel.diagnoseNetwork() },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                shape = AppShapes.ButtonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.Primary
                ),
                enabled = !isAnalyzing
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (isAnalyzing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(40.dp),
                            color = Color.White,
                            strokeWidth = 3.dp
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("در حال تست...", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(
                            Icons.Default.Speed,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "شروع تست سرعت",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // نمایش نتیجه آخرین تست
        diagnosisResult?.let { result ->
            AnimatedCard(index = 2) {
                Button(
                    onClick = { navController.navigate("result") },
                    modifier = Modifier.fillMaxWidth().height(80.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (result.isHealthy) AppColors.Success else AppColors.Error
                    )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (result.isHealthy) Icons.Default.CheckCircle else Icons.Default.Warning,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                if (result.isHealthy) "✅ اینترنت سالم است" else "⚠️ نیاز به بررسی",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                "برای مشاهده جزئیات کلیک کنید",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // ✅ ابزارهای سریع
        Text("⚡ دسترسی سریع", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                icon = Icons.Default.Public,
                title = "IP من",
                color = AppColors.Teal,
                onClick = { navController.navigate("ip_info") },
                modifier = Modifier.weight(1f)
            )
            QuickActionCard(
                icon = Icons.Default.Dns,
                title = "DNS",
                color = AppColors.Purple,
                onClick = { navController.navigate("dns_changer") },
                modifier = Modifier.weight(1f)
            )
            QuickActionCard(
                icon = Icons.Default.Shield,
                title = "امنیت",
                color = AppColors.Error,
                onClick = { navController.navigate("security_test") },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                icon = Icons.Default.SportsEsports,
                title = "گیمر",
                color = AppColors.Pink,
                onClick = { navController.navigate("gamer") },
                modifier = Modifier.weight(1f)
            )
            QuickActionCard(
                icon = Icons.Default.Router,
                title = "مودم",
                color = AppColors.Success,
                onClick = { navController.navigate("modem_optimizer") },
                modifier = Modifier.weight(1f)
            )
            QuickActionCard(
                icon = Icons.Default.Wifi,
                title = "کانال",
                color = Color(0xFF009688),
                onClick = { navController.navigate("wifi_scanner") },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun QuickActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(90.dp),
        shape = AppShapes.CardShape,
        color = color.copy(alpha = 0.1f),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(32.dp))
            Spacer(Modifier.height(8.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = color)
        }
    }
}
