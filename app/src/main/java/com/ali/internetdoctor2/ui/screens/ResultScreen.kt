package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.ali.internetdoctor2.ui.components.SkeletonCard
import com.ali.internetdoctor2.ui.components.SkeletonHeader
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(viewModel: MainViewModel, navController: NavController) {
    val diagnosisResult by viewModel.diagnosisResult.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Assessment, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("نتایج آنالیز", fontWeight = FontWeight.Bold)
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
            // ✅ ✅ ✅ Skeleton Loading هنگام تحلیل
            if (isAnalyzing || diagnosisResult == null) {
                SkeletonHeader()
                Spacer(Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SkeletonCard(modifier = Modifier.weight(1f), height = 100.dp)
                    SkeletonCard(modifier = Modifier.weight(1f), height = 100.dp)
                    SkeletonCard(modifier = Modifier.weight(1f), height = 100.dp)
                }
                
                SkeletonCard(height = 150.dp)
                SkeletonCard(height = 120.dp)
                SkeletonCard(height = 100.dp)
            } else {
                val result = diagnosisResult!!
                val quality = result.quality

                // ✅ هدر نتیجه - ✅ ✅ ✅ حذف result.message
                val isHealthy = result.isHealthy
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = if (isHealthy) AppColors.Success.copy(alpha = 0.1f) 
                                        else AppColors.Error.copy(alpha = 0.1f)
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.size(56.dp),
                                shape = CircleShape,
                                color = if (isHealthy) AppColors.Success else AppColors.Error
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        if (isHealthy) Icons.Default.CheckCircle else Icons.Default.Warning,
                                        null,
                                        tint = Color.White,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    if (isHealthy) "✅ اینترنت سالم است" else "⚠️ نیاز به بررسی",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = if (isHealthy) AppColors.Success else AppColors.Error
                                )
                                // ✅ ✅ ✅ حذف result.message - فقط عنوان نمایش داده می‌شود
                                Text(
                                    "برای جزئیات بیشتر به پایین اسکرول کنید",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // ✅ کارت‌های آمار
                if (quality != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatMiniCard(
                            icon = Icons.Default.Speed,
                            label = "دانلود",
                            value = "${String.format("%.1f", quality.downloadSpeedMbps)}",
                            unit = "Mbps",
                            color = AppColors.Success,
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniCard(
                            icon = Icons.Default.Upload,
                            label = "آپلود",
                            value = "${String.format("%.1f", quality.uploadSpeedMbps)}",
                            unit = "Mbps",
                            color = AppColors.Primary,
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniCard(
                            icon = Icons.Default.Timer,
                            label = "پینگ",
                            value = "${quality.pingMs}",
                            unit = "ms",
                            color = AppColors.Warning,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // ✅ جزئیات بیشتر
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("📊 جزئیات بیشتر", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(Modifier.height(12.dp))
                            
                            InfoRow("جیتر", "${quality.jitterMs} ms")
                            InfoRow("افت بسته", "${String.format("%.1f", quality.packetLossPercent)}%")
                            if (quality.signalStrengthDbm != 0) {
                                InfoRow("قدرت سیگنال", "${quality.signalStrengthDbm} dBm")
                            }
                        }
                    }

                    // ✅ ✅ ✅ حذف بخش recommendations - به جای آن یک کارت راهنما
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = AppColors.Warning.copy(alpha = 0.1f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("💡 راهنما", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AppColors.Warning)
                            Spacer(Modifier.height(8.dp))
                            
                            // ✅ ✅ ✅ متن ثابت به جای recommendations
                            Text("• برای بهبود سرعت، سرور نزدیک‌تر انتخاب کنید", fontSize = 13.sp)
                            Spacer(Modifier.height(4.dp))
                            Text("• پینگ پایین‌تر = تجربه بهتر در بازی و تماس", fontSize = 13.sp)
                            Spacer(Modifier.height(4.dp))
                            Text("• افت بسته کمتر از ۱٪ ایده‌آل است", fontSize = 13.sp)
                        }
                    }

                    // ✅ دکمه‌های اکشن
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.diagnoseNetwork() },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = AppShapes.ButtonShape,
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
                        ) {
                            Icon(Icons.Default.Refresh, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("تست مجدد", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { viewModel.exportPdf(result) },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = AppShapes.ButtonShape,
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Success)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("خروجی PDF", color = Color.White, fontWeight = FontWeight.Bold)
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
fun StatMiniCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    unit: String,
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
            Spacer(Modifier.height(6.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = color)
            Text(unit, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ✅ ✅ ✅ ردیف اطلاعات
@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}
