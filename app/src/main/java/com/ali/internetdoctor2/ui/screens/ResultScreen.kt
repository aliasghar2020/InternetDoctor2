package com.ali.internetdoctor2.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.diagnosis.AiProblemDetector
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.utils.PdfReportGenerator
import com.ali.internetdoctor2.utils.ResultImageGenerator
import com.ali.internetdoctor2.viewmodel.MainViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(viewModel: MainViewModel, navController: NavController) {
    val result by viewModel.diagnosisResult.collectAsState()
    val pdfFile by viewModel.pdfFile.collectAsState()
    val pdfMessage by viewModel.pdfMessage.collectAsState()
    val context = LocalContext.current

    // ✅ تشخیص AI
    val aiDiagnosis = remember(result) {
        result?.quality?.let { q ->
            val provider = com.ali.internetdoctor2.network.NetworkInfoProvider(context)
            val connType = provider.getConnectionType()
            val isVpn = provider.isVpnActive()
            val signal = provider.getWifiSignalStrength()
            AiProblemDetector().analyze(q, connType, isVpn, signal)
        } ?: emptyList()
    }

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
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { paddingValues ->
        result?.let { diagnosis ->
            val quality = diagnosis.quality
            val score = calculateScore(quality)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // هدر با گیج امتیاز
                AnimatedCard(index = 0) {
                    GradientCard(
                        gradient = if (diagnosis.isHealthy) AppGradients.SuccessGradient else AppGradients.ErrorGradient,
                        modifier = Modifier.fillMaxWidth(),
                        elevation = 12.dp  // ✅ ✅ ✅ اصلاح شد: Int → Dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ScoreGauge(
                                score = score,
                                color = Color.White,
                                modifier = Modifier.size(110.dp)
                            )
                            Spacer(Modifier.width(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    if (diagnosis.isHealthy) "شبکه سالم ✅" else "نیاز به بررسی ⚠️",
                                    color = Color.White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    getQualityLabel(score),
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 14.sp
                                )
                                Spacer(Modifier.height(12.dp))
                                val statusText = when {
                                    score >= 80 -> "🏆 عالی - آماده بازی و استریم"
                                    score >= 60 -> "👍 خوب - عملکرد مناسب"
                                    score >= 40 -> "⚠️ متوسط - نیاز به بهینه‌سازی"
                                    else -> "❌ ضعیف - بررسی فوری"
                                }
                                Text(
                                    statusText,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.2f))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                quality?.let { q ->
                    AnimatedCard(index = 1) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricCard(
                                icon = Icons.Default.Timer,
                                label = "پینگ",
                                value = "${q.pingMs}",
                                unit = "ms",
                                progress = getProgress(q.pingMs, 200),
                                good = q.pingMs <= 100,
                                gradient = AppGradients.BlueGradient,
                                modifier = Modifier.weight(1f)
                            )
                            MetricCard(
                                icon = Icons.Default.Speed,
                                label = "دانلود",
                                value = "${q.downloadSpeedMbps}",
                                unit = "Mbps",
                                progress = getProgress(q.downloadSpeedMbps, 50.0),
                                good = q.downloadSpeedMbps >= 5,
                                gradient = AppGradients.SuccessGradient,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    AnimatedCard(index = 2) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricCard(
                                icon = Icons.Default.Upload,
                                label = "آپلود",
                                value = if (q.uploadSpeedMbps > 0) "${q.uploadSpeedMbps}" else "-",
                                unit = "Mbps",
                                progress = getProgress(q.uploadSpeedMbps, 20.0),
                                good = q.uploadSpeedMbps >= 2,
                                gradient = AppGradients.PurpleGradient,
                                modifier = Modifier.weight(1f)
                            )
                            MetricCard(
                                icon = Icons.Default.NetworkWifi,
                                label = "سیگنال",
                                value = "${q.signalStrengthDbm}",
                                unit = "dBm",
                                progress = getSignalProgress(q.signalStrengthDbm),
                                good = q.signalStrengthDbm > -70,
                                gradient = AppGradients.TealGradient,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    AnimatedCard(index = 3) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricCard(
                                icon = Icons.Default.Warning,
                                label = "افت بسته",
                                value = "${q.packetLossPercent}",
                                unit = "%",
                                progress = getProgress(q.packetLossPercent, 10.0),
                                good = q.packetLossPercent <= 2,
                                gradient = AppGradients.WarningGradient,
                                modifier = Modifier.weight(1f)
                            )
                            MetricCard(
                                icon = Icons.Default.ShowChart,
                                label = "جیتر",
                                value = "${q.jitterMs}",
                                unit = "ms",
                                progress = getProgress(q.jitterMs, 50),
                                good = q.jitterMs <= 20,
                                gradient = AppGradients.PinkGradient,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // ✅ بخش تشخیص AI
                if (aiDiagnosis.isNotEmpty()) {
                    AnimatedCard(index = 4) {
                        GradientCard(gradient = AppGradients.PurpleGradient, modifier = Modifier.fillMaxWidth(), elevation = 8.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "🤖 تشخیص هوشمند مشکل",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "بر اساس ${aiDiagnosis.size} الگوی هوشمند",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 12.sp
                            )
                        }
                    }

                    aiDiagnosis.forEachIndexed { i, diag ->
                        AnimatedCard(index = 5 + i) {
                            AiDiagnosisCard(diagnosis = diag, index = i)
                        }
                    }
                }

                // کارت وضعیت اتصال
                AnimatedCard(index = 10) {
                    ConnectionStatusCard(viewModel = viewModel)
                }

                // خلاصه
                AnimatedCard(index = 11) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Description, null, tint = AppColors.Primary)
                                Spacer(Modifier.width(8.dp))
                                Text("📋 گزارش کامل", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(diagnosis.summary, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                // پیشنهاد بهینه‌سازی
                diagnosis.suggestedSettings?.let { s ->
                    AnimatedCard(index = 12) {
                        GradientCard(gradient = AppGradients.WarningGradient, modifier = Modifier.fillMaxWidth(), elevation = 8.dp) {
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

                // ✅ دکمه ساخت تصویر نتایج
                AnimatedCard(index = 13) {
                    Button(
                        onClick = {
                            try {
                                val file = ResultImageGenerator.generateResultImage(context, diagnosis)
                                if (file != null) {
                                    ResultImageGenerator.shareImage(context, file)
                                } else {
                                    Toast.makeText(context, "❌ خطا در ساخت تصویر", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "❌ خطا: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = AppShapes.ButtonShape,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.Pink, contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.CameraAlt, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("📸 ساخت تصویر برای اینستاگرام", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                // دکمه اشتراک‌گذاری متن
                AnimatedCard(index = 14) {
                    Button(
                        onClick = {
                            val shareText = buildString {
                                append("📊 نتایج تست اینترنت با دکتر اینترنت:\n\n")
                                append(diagnosis.summary)
                                append("\n\n🔗 اپلیکیشن را دانلود کنید")
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                                putExtra(Intent.EXTRA_SUBJECT, "نتایج تست اینترنت من")
                            }
                            context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری در:"))
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = AppShapes.ButtonShape,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary, contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.Share, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("اشتراک‌گذاری متنی", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                AnimatedCard(index = 15) {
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

                AnimatedCard(index = 16) {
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
            // صفحه لودینگ
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val infinite = rememberInfiniteTransition(label = "load")
                    val rotateAngle by infinite.animateFloat(
                        initialValue = 0f, targetValue = 360f,
                        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing)),
                        label = "r"
                    )
                    val pulse by infinite.animateFloat(
                        initialValue = 0.9f, targetValue = 1.1f,
                        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
                        label = "p"
                    )
                    Box(
                        modifier = Modifier.size(100.dp).clip(CircleShape)
                            .background(AppGradients.BlueGradient)
                            .scale(pulse),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.BugReport, null, tint = Color.White, modifier = Modifier.size(48.dp).rotate(rotateAngle))
                    }
                    Spacer(Modifier.height(24.dp))
                    Text("در حال تحلیل شبکه...", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("پینگ، سرعت، DNS و NAT", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(24.dp))
                    LinearProgressIndicator(
                        modifier = Modifier.width(200.dp).height(4.dp).clip(RoundedCornerShape(2.dp)),
                        color = AppColors.Primary
                    )
                }
            }
        }
    }
}

private fun calculateScore(q: com.ali.internetdoctor2.data.LineQuality?): Int {
    if (q == null) return 0
    var score = 100
    score -= when {
        q.pingMs <= 50 -> 0
        q.pingMs <= 100 -> 10
        q.pingMs <= 200 -> 25
        q.pingMs <= 300 -> 40
        else -> 60
    }
    score -= when {
        q.downloadSpeedMbps >= 20 -> 0
        q.downloadSpeedMbps >= 10 -> 10
        q.downloadSpeedMbps >= 5 -> 20
        q.downloadSpeedMbps >= 1 -> 35
        else -> 50
    }
    score -= when {
        q.packetLossPercent <= 1 -> 0
        q.packetLossPercent <= 5 -> 15
        q.packetLossPercent <= 10 -> 30
        else -> 50
    }
    return score.coerceIn(0, 100)
}

private fun getQualityLabel(score: Int): String {
    return when {
        score >= 80 -> "کیفیت عالی"
        score >= 60 -> "کیفیت خوب"
        score >= 40 -> "کیفیت متوسط"
        else -> "کیفیت ضعیف"
    }
}

private fun getProgress(value: Long, max: Long): Float {
    if (max <= 0) return 0f
    return (value.toFloat() / max.toFloat()).coerceIn(0f, 1f)
}

private fun getProgress(value: Double, max: Double): Float {
    if (max <= 0) return 0f
    return (value / max).toFloat().coerceIn(0f, 1f)
}

private fun getSignalProgress(dbm: Int): Float {
    return ((dbm + 90).toFloat() / 60f).coerceIn(0f, 1f)
}

@Composable
fun ScoreGauge(score: Int, color: Color, modifier: Modifier = Modifier) {
    val animatedScore = remember { Animatable(0f) }
    LaunchedEffect(score) {
        animatedScore.animateTo(score.toFloat(), tween(1500, easing = FastOutSlowInEasing))
    }
    val sweepAngle = (animatedScore.value / 100f) * 360f

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 12.dp.toPx()
            val arcSize = size.width - strokeWidth
            val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
            drawArc(
                color = Color.White.copy(alpha = 0.25f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(arcSize, arcSize),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = Size(arcSize, arcSize),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                animatedScore.value.roundToInt().toString(),
                color = color,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Text("/100", color = color.copy(alpha = 0.8f), fontSize = 12.sp)
        }
    }
}

@Composable
fun MetricCard(
    icon: ImageVector,
    label: String,
    value: String,
    unit: String,
    progress: Float,
    good: Boolean,
    gradient: Brush,
    modifier: Modifier = Modifier
) {
    val animatedProgress = remember { Animatable(0f) }
    LaunchedEffect(progress) {
        animatedProgress.animateTo(progress, tween(1200, easing = FastOutSlowInEasing))
    }

    GradientCard(gradient = gradient, modifier = modifier, elevation = 6.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(value, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(4.dp))
                    Text(unit, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                }
            }
            Icon(
                if (good) Icons.Default.CheckCircle else Icons.Default.Warning,
                null,
                tint = if (good) Color(0xFF00E676) else Color(0xFFFF5252),
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.White.copy(alpha = 0.25f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress.value)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.White)
            )
        }
    }
}

@Composable
fun ConnectionStatusCard(viewModel: MainViewModel) {
    val context = LocalContext.current
    val networkInfoProvider = remember { com.ali.internetdoctor2.network.NetworkInfoProvider(context) }
    val mobileInfo = remember { networkInfoProvider.getMobileNetworkInfo() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.CardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(
                    icon = Icons.Default.Wifi,
                    backgroundColor = AppColors.Primary,
                    iconColor = AppColors.Primary,
                    size = 40.dp
                )
                Spacer(Modifier.width(12.dp))
                Text("🔌 وضعیت اتصال", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            InfoRow("نوع اتصال", networkInfoProvider.getConnectionTypeName())
            if (mobileInfo != null) {
                InfoRow("اپراتور", mobileInfo.operatorName)
                InfoRow("نوع شبکه", mobileInfo.networkType)
                if (mobileInfo.signalDbm != -127) {
                    InfoRow("سیگنال موبایل", "${mobileInfo.signalDbm} dBm")
                }
            }
        }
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

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}
