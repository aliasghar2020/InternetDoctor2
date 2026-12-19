package com.ali.internetdoctor2.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.utils.PdfReportGenerator
import com.ali.internetdoctor2.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(viewModel: MainViewModel, navController: NavController) {
    val result by viewModel.diagnosisResult.collectAsState()
    val pdfFile by viewModel.pdfFile.collectAsState()
    val pdfMessage by viewModel.pdfMessage.collectAsState()
    val language by viewModel.language.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(pdfMessage) {
        pdfMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearPdfMessage()
        }
    }
    LaunchedEffect(pdfFile) {
        pdfFile?.let { file ->
            PdfReportGenerator.sharePdf(context, file)
            viewModel.clearPdfFile()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("نتایج آنالیز", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { paddingValues ->
        result?.let { diagnosis ->
            val quality = diagnosis.quality
            val gradient = if (diagnosis.isHealthy) AppGradients.SuccessGradient else AppGradients.ErrorGradient
            val statusIcon = if (diagnosis.isHealthy) Icons.Default.CheckCircle else Icons.Default.Warning
            val statusText = if (diagnosis.isHealthy) "شبکه سالم" else "مشکل شناسایی شد"

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ✅ هدر با انیمیشن pulse
                AnimatedCard(index = 0) {
                    GradientCard(gradient = gradient, modifier = Modifier.fillMaxWidth(), elevation = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                val infinite = rememberInfiniteTransition(label = "pulse")
                                val pulse by infinite.animateFloat(
                                    initialValue = 0.9f, targetValue = 1.1f,
                                    animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
                                    label = "p"
                                )
                                Icon(
                                    statusIcon, null, tint = Color.White,
                                    modifier = Modifier.size(36.dp).scale(pulse)
                                )
                            }
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(statusText, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    if (diagnosis.isHealthy) "✅ همه چیز عالی است" else "⚠️ نیاز به بررسی",
                                    color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                // ✅ کارت‌های آماری با گرادیان
                quality?.let { q ->
                    AnimatedCard(index = 1) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard(Icons.Default.Timer, "${q.pingMs}", "ms", "پینگ", AppGradients.BlueGradient, Modifier.weight(1f))
                            StatCard(Icons.Default.Speed, "${q.downloadSpeedMbps}", "Mbps", "دانلود", AppGradients.SuccessGradient, Modifier.weight(1f))
                        }
                    }
                    AnimatedCard(index = 2) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard(Icons.Default.Download, "${q.uploadSpeedMbps}", "Mbps", "آپلود", AppGradients.PurpleGradient, Modifier.weight(1f))
                            StatCard(Icons.Default.NetworkWifi, "${q.signalStrengthDbm}", "dBm", "سیگنال", AppGradients.TealGradient, Modifier.weight(1f))
                        }
                    }
                    AnimatedCard(index = 3) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard(Icons.Default.Warning, "${q.packetLossPercent}", "%", "افت بسته", AppGradients.WarningGradient, Modifier.weight(1f))
                            StatCard(Icons.Default.SignalCellularAlt, "${q.jitterMs}", "ms", "جیتر", AppGradients.PinkGradient, Modifier.weight(1f))
                        }
                    }
                }

                // ✅ خلاصه
                AnimatedCard(index = 4) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("📋 خلاصه نتایج", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(12.dp))
                            Text(diagnosis.summary, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                // ✅ پیشنهاد بهینه‌سازی
                diagnosis.suggestedSettings?.let { s ->
                    AnimatedCard(index = 5) {
                        GradientCard(gradient = AppGradients.WarningGradient, modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Settings, null, tint = Color.White, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.width(10.dp))
                                Text("پیشنهاد بهینه‌سازی مودم", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(12.dp))
                            SuggestionRow("کانال WiFi", s.channel.toString())
                            SuggestionRow("عرض باند", s.channelWidth)
                            SuggestionRow("حالت MIMO", s.mimoMode)
                            SuggestionRow("حالت بی‌سیم", s.wirelessMode)
                        }
                    }
                }

                // ✅ دکمه‌ها
                AnimatedCard(index = 6) {
                    Button(
                        onClick = {
                            val shareText = buildString {
                                append("📊 نتایج تست اینترنت:\n\n").append(diagnosis.summary)
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری"))
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = AppShapes.ButtonShape,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary, contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.Share, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("اشتراک‌گذاری نتایج", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                AnimatedCard(index = 7) {
                    Button(
                        onClick = { viewModel.exportPdf(diagnosis) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = AppShapes.ButtonShape,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.Purple, contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("خروجی PDF", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                AnimatedCard(index = 8) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = AppShapes.ButtonShape,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.Primary)
                        ) { Text("بازگشت", color = AppColors.Primary, fontWeight = FontWeight.Bold) }
                        Button(
                            onClick = { navController.navigate("modem_list") },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = AppShapes.ButtonShape,
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary, contentColor = Color.White)
                        ) { Text("پنل مودم", color = Color.White, fontWeight = FontWeight.Bold) }
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        } ?: run {
            // ✅ ✅ ✅ اسکلتون لودینگ به جای spinner ساده
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val infinite = rememberInfiniteTransition(label = "load")
                    val rotate by infinite.animateFloat(
                        initialValue = 0f, targetValue = 360f,
                        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing)),
                        label = "r"
                    )
                    Box(
                        modifier = Modifier.size(80.dp).clip(CircleShape)
                            .background(AppGradients.BlueGradient)
                            .rotate(rotate),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.BugReport, null, tint = Color.White, modifier = Modifier.size(40.dp))
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("در حال تحلیل شبکه...", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("لطفاً صبر کنید", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun StatCard(icon: ImageVector, value: String, unit: String, label: String, gradient: Brush, modifier: Modifier = Modifier) {
    GradientCard(gradient = gradient, modifier = modifier, elevation = 6.dp) {
        Icon(icon, null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(4.dp))
            Text(unit, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
        }
        Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
    }
}

@Composable
fun SuggestionRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("• $label", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}
