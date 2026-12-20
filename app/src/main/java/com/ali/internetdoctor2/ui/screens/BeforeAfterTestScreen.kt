package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.data.LineQuality
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeforeAfterTestScreen(viewModel: MainViewModel, navController: NavController) {
    val beforeResult by viewModel.diagnosisResult.collectAsState()
    val scope = rememberCoroutineScope()

    var afterResult by remember { mutableStateOf<LineQuality?>(null) }
    var isTestingAfter by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CompareArrows, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("مقایسه قبل و بعد", fontWeight = FontWeight.Bold)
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
                    gradient = AppGradients.PurpleGradient,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "📊 مقایسه قبل و بعد از بهینه‌سازی",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "ابتدا تست 'قبل' را انجام دهید، تنظیمات را تغییر دهید، سپس تست 'بعد' را بگیرید",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                }
            }

            // تست قبل
            AnimatedCard(index = 1) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(
                                icon = Icons.Default.Speed,
                                backgroundColor = AppColors.Warning,
                                iconColor = AppColors.Warning,
                                size = 40.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Text("🔴 تست قبل از بهینه‌سازی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(12.dp))

                        if (beforeResult?.quality != null) {
                            val q = beforeResult!!.quality!!
                            ComparisonRow("پینگ", "${q.pingMs} ms")
                            ComparisonRow("دانلود", "${q.downloadSpeedMbps} Mbps")
                            ComparisonRow("آپلود", "${q.uploadSpeedMbps} Mbps")
                            ComparisonRow("افت بسته", "${q.packetLossPercent}%")
                            ComparisonRow("جیتر", "${q.jitterMs} ms")
                            ComparisonRow("سیگنال", "${q.signalStrengthDbm} dBm")
                        } else {
                            Text(
                                "⚠️ هنوز تست 'قبل' انجام نشده است",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "لطفاً ابتدا از صفحه اصلی، تست سرعت انجام دهید",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // دکمه تست بعد
            AnimatedCard(index = 2) {
                Button(
                    onClick = {
                        if (beforeResult?.quality != null) {
                            isTestingAfter = true
                            // ✅ ✅ ✅ استفاده از scope.launch به جای GlobalScope
                            scope.launch {
                                viewModel.diagnoseNetwork()
                                // صبر برای نتیجه
                                delay(15000)
                                isTestingAfter = false
                                afterResult = viewModel.diagnosisResult.value?.quality
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Success),
                    enabled = !isTestingAfter && beforeResult?.quality != null
                ) {
                    if (isTestingAfter) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White)
                        Spacer(Modifier.width(10.dp))
                        Text("در حال تست...", color = Color.White)
                    } else {
                        Icon(Icons.Default.Speed, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("انجام تست 'بعد' از بهینه‌سازی", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // تست بعد
            if (afterResult != null) {
                AnimatedCard(index = 3) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconBadge(
                                    icon = Icons.Default.Speed,
                                    backgroundColor = AppColors.Success,
                                    iconColor = AppColors.Success,
                                    size = 40.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Text("🟢 تست بعد از بهینه‌سازی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(12.dp))
                            ComparisonRow("پینگ", "${afterResult!!.pingMs} ms")
                            ComparisonRow("دانلود", "${afterResult!!.downloadSpeedMbps} Mbps")
                            ComparisonRow("آپلود", "${afterResult!!.uploadSpeedMbps} Mbps")
                            ComparisonRow("افت بسته", "${afterResult!!.packetLossPercent}%")
                            ComparisonRow("جیتر", "${afterResult!!.jitterMs} ms")
                            ComparisonRow("سیگنال", "${afterResult!!.signalStrengthDbm} dBm")
                        }
                    }
                }

                // مقایسه
                if (beforeResult?.quality != null) {
                    AnimatedCard(index = 4) {
                        GradientCard(
                            gradient = if (afterResult!!.downloadSpeedMbps > beforeResult!!.quality!!.downloadSpeedMbps)
                                AppGradients.SuccessGradient else AppGradients.ErrorGradient,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("📈 نتیجه مقایسه", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(12.dp))

                            val before = beforeResult!!.quality!!
                            val after = afterResult!!

                            ComparisonResultRow("پینگ", before.pingMs, after.pingMs, "ms", lowerIsBetter = true)
                            ComparisonResultRow("دانلود", before.downloadSpeedMbps, after.downloadSpeedMbps, "Mbps", lowerIsBetter = false)
                            ComparisonResultRow("آپلود", before.uploadSpeedMbps, after.uploadSpeedMbps, "Mbps", lowerIsBetter = false)
                            ComparisonResultRow("افت بسته", before.packetLossPercent, after.packetLossPercent, "%", lowerIsBetter = true)
                            ComparisonResultRow("جیتر", before.jitterMs, after.jitterMs, "ms", lowerIsBetter = true)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun ComparisonRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ComparisonResultRow(label: String, before: Number, after: Number, unit: String, lowerIsBetter: Boolean) {
    val improved = if (lowerIsBetter) after.toDouble() < before.toDouble() else after.toDouble() > before.toDouble()
    val change = after.toDouble() - before.toDouble()
    val changePercent = if (before.toDouble() != 0.0) (change / before.toDouble()) * 100 else 0.0

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, fontSize = 13.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("${before} → ${after} $unit", color = Color.White, fontSize = 12.sp)
            Spacer(Modifier.width(8.dp))
            Text(
                if (improved) "✅ +${String.format("%.0f", changePercent)}%" else "❌ ${String.format("%.0f", changePercent)}%",
                color = if (improved) Color(0xFF00E676) else Color(0xFFFF5252),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}
