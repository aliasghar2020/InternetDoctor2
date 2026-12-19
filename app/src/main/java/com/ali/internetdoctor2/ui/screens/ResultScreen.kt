package com.ali.internetdoctor2.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.NetworkWifi
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.network.ModemConfig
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
    val modemConfig by viewModel.modemConfig.collectAsState()
    val isOptimizing by viewModel.isOptimizingModem.collectAsState()
    val optimizeMessage by viewModel.modemOptimizeMessage.collectAsState()
    val context = LocalContext.current

    // ========== وضعیت دیالوگ‌ها ==========
    var showOptimizeDialog by remember { mutableStateOf(false) }
    var showManualLoginDialog by remember { mutableStateOf(false) }
    var dialogBrand by remember { mutableStateOf("") }
    var dialogUsername by remember { mutableStateOf("admin") }
    var dialogPassword by remember { mutableStateOf("") }
    var dialogIp by remember { mutableStateOf("192.168.1.1") }

    // ========== Toast برای پیام PDF ==========
    LaunchedEffect(pdfMessage) {
        pdfMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearPdfMessage()
        }
    }

    // ========== اشتراک‌گذاری خودکار PDF ==========
    LaunchedEffect(pdfFile) {
        pdfFile?.let { file ->
            PdfReportGenerator.sharePdf(context, file)
            viewModel.clearPdfFile()
        }
    }

    // ========== Toast برای نتیجه اعمال مودم ==========
    LaunchedEffect(optimizeMessage) {
        optimizeMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearModemOptimizeMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("نتایج آنالیز", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.CheckCircle, null)
                    }
                }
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
                // ========== کارت وضعیت اصلی ==========
                AnimatedCard(index = 0) // ========== ✅ کارت هشدار VPN ==========
VpnWarningCard(
    modifier = Modifier.fillMaxWidth(),
    customMessage = "VPN نتایج تست سرعت را خراب می‌کند. برای نتیجه دقیق، VPN را خاموش کنید."
)
                {
                    GradientCard(gradient = gradient, modifier = Modifier.fillMaxWidth(), elevation = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                statusIcon,
                                null,
                                tint = Color.White,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(
                                    statusText,
                                    color = Color.White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    if (diagnosis.isHealthy) "✅ همه چیز عالی است" else "⚠️ نیاز به بررسی",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                // ========== کارت‌های آماری ==========
                quality?.let { q ->
                    AnimatedCard(index = 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatCard(
                                icon = Icons.Default.Timer,
                                value = "${q.pingMs}",
                                unit = "ms",
                                label = "پینگ",
                                gradient = AppGradients.BlueGradient,
                                modifier = Modifier.weight(1f)
                            )
                            StatCard(
                                icon = Icons.Default.Speed,
                                value = "${q.downloadSpeedMbps}",
                                unit = "Mbps",
                                label = "دانلود",
                                gradient = AppGradients.SuccessGradient,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    AnimatedCard(index = 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatCard(
                                icon = Icons.Default.Download,
                                value = "${q.uploadSpeedMbps}",
                                unit = "Mbps",
                                label = "آپلود",
                                gradient = AppGradients.PurpleGradient,
                                modifier = Modifier.weight(1f)
                            )
                            StatCard(
                                icon = Icons.Default.NetworkWifi,
                                value = "${q.signalStrengthDbm}",
                                unit = "dBm",
                                label = "سیگنال",
                                gradient = AppGradients.TealGradient,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    AnimatedCard(index = 3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatCard(
                                icon = Icons.Default.Warning,
                                value = "${q.packetLossPercent}",
                                unit = "%",
                                label = "افت بسته",
                                gradient = AppGradients.WarningGradient,
                                modifier = Modifier.weight(1f)
                            )
                            StatCard(
                                icon = Icons.Default.SignalCellularAlt,
                                value = "${q.jitterMs}",
                                unit = "ms",
                                label = "جیتر",
                                gradient = AppGradients.PinkGradient,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // ========== خلاصه ==========
                AnimatedCard(index = 4) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "📋 خلاصه نتایج",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                diagnosis.summary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                // ========== پیشنهاد بهینه‌سازی + دکمه اعمال خودکار ==========
                diagnosis.suggestedSettings?.let { s ->
                    AnimatedCard(index = 5) {
                        GradientCard(gradient = AppGradients.WarningGradient, modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Settings,
                                    null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "پیشنهاد بهینه‌سازی مودم",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            SuggestionRow("کانال WiFi", s.channel.toString())
                            SuggestionRow("عرض باند", s.channelWidth)
                            SuggestionRow("حالت MIMO", s.mimoMode)
                            SuggestionRow("حالت بی‌سیم", s.wirelessMode)

                            Spacer(Modifier.height(16.dp))

                            // ✅ دکمه اعمال خودکار تنظیمات
                            Button(
                                onClick = {
                                    // اگر اطلاعات مودم ذخیره شده، مستقیم اعمال کن
                                    // اگر نه، دیالوگ ورود اطلاعات باز کن
                                    if (modemConfig != null) {
                                        showOptimizeDialog = true
                                    } else {
                                        showManualLoginDialog = true
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = AppShapes.ButtonShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = AppColors.Warning
                                )
                            ) {
                                Icon(Icons.Default.AutoFixHigh, null, tint = AppColors.Warning)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "اعمال خودکار این تنظیمات روی مودم",
                                    color = AppColors.Warning,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // ========== دکمه اشتراک‌گذاری ==========
                AnimatedCard(index = 6) {
                    Button(
                        onClick = {
                            val shareText = buildString {
                                append("📊 نتایج تست اینترنت:\n\n").append(diagnosis.summary)
                                diagnosis.suggestedSettings?.let {
                                    append("\n\nپیشنهاد مودم:\nکانال: ${it.channel}\nعرض باند: ${it.channelWidth}")
                                }
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری"))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = AppShapes.ButtonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.Primary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.Share, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("اشتراک‌گذاری نتایج", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                // ========== دکمه PDF ==========
                AnimatedCard(index = 7) {
                    Button(
                        onClick = { viewModel.exportPdf(diagnosis) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = AppShapes.ButtonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.Purple,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.PictureAsPdf, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("خروجی PDF", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                // ========== دکمه تغییر زبان ==========
                AnimatedCard(index = 8) {
                    OutlinedButton(
                        onClick = { viewModel.changeLanguage(if (language == "fa") "en" else "fa") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = AppShapes.ButtonShape,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = AppColors.Primary
                        ),
                        border = BorderStroke(2.dp, AppColors.Primary)
                    ) {
                        Icon(Icons.Default.Language, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (language == "fa") "Switch to English" else "تغییر به فارسی",
                            color = AppColors.Primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // ========== دکمه‌های پایین ==========
                AnimatedCard(index = 9) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = AppShapes.ButtonShape,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = AppColors.Primary
                            ),
                            border = BorderStroke(2.dp, AppColors.Primary)
                        ) {
                            Text("بازگشت", color = AppColors.Primary, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { navController.navigate("modem_list") },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = AppShapes.ButtonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppColors.Primary,
                                contentColor = Color.White
                            )
                        ) {
                            Text("پنل مودم", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        } ?: Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }

    // ========== دیالوگ تأیید اعمال خودکار ==========
    if (showOptimizeDialog) {
        AlertDialog(
            onDismissRequest = { showOptimizeDialog = false },
            icon = {
                Icon(
                    Icons.Default.Router,
                    null,
                    tint = AppColors.Warning,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = {
                Text(
                    "اعمال خودکار تنظیمات مودم",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text("برنامه می‌خواهد تنظیمات زیر را روی مودم اعمال کند:")
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "• برند: ${modemConfig?.brand ?: "نامشخص"}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "• IP مودم: ${modemConfig?.ipAddress ?: "192.168.1.1"}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "• کانال: 36 | عرض باند: 80MHz | حالت: AC",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "⚠️ نکات مهم:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "• باید به وای‌فای مودم متصل باشید",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "• VPN باید خاموش باشد",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "• ممکن است مودم reboot شود",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        modemConfig?.let { config ->
                            viewModel.applyModemOptimization(config)
                        }
                        showOptimizeDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.Warning,
                        contentColor = Color.White
                    )
                ) {
                    Text("بله، اعمال کن", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showOptimizeDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }

    // ========== دیالوگ ورود اطلاعات مودم (اگر ذخیره نشده) ==========
    if (showManualLoginDialog) {
        AlertDialog(
            onDismissRequest = { showManualLoginDialog = false },
            icon = {
                Icon(
                    Icons.Default.Router,
                    null,
                    tint = AppColors.Primary,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = {
                Text(
                    "اطلاعات مودم مورد نیاز است",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text("برای اعمال خودکار، اطلاعات مودم را وارد کنید:")
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = dialogBrand,
                        onValueChange = { dialogBrand = it },
                        label = { Text("برند (TP-Link/D-Link/Zyxel/Tenda)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = dialogUsername,
                        onValueChange = { dialogUsername = it },
                        label = { Text("نام کاربری") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = dialogPassword,
                        onValueChange = { dialogPassword = it },
                        label = { Text("رمز عبور") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = dialogIp,
                        onValueChange = { dialogIp = it },
                        label = { Text("IP مودم") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (dialogBrand.isNotEmpty() && dialogPassword.isNotEmpty()) {
                            val config = ModemConfig(
                                brand = dialogBrand,
                                username = dialogUsername,
                                password = dialogPassword,
                                ipAddress = dialogIp
                            )
                            viewModel.applyModemOptimization(config)
                            showManualLoginDialog = false
                        } else {
                            Toast.makeText(context, "⚠️ برند و رمز عبور الزامی است", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.Primary,
                        contentColor = Color.White
                    )
                ) {
                    Text("اتصال و اعمال", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showManualLoginDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }

    // ========== دیالوگ پیشرفت اعمال تنظیمات ==========
    if (isOptimizing) {
        AlertDialog(
            onDismissRequest = { },
            icon = {
                CircularProgressIndicator(color = AppColors.Warning)
            },
            title = {
                Text("در حال اعمال تنظیمات...", fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text("لطفاً صبر کنید...\n\n• اتصال به مودم\n• خواندن تنظیمات فعلی\n• اعمال کانال بهینه\n• ذخیره تنظیمات")
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "⚠️ مودم را خاموش نکنید",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = { },
            dismissButton = { }
        )
    }
}

// ========== کارت آماری ==========
@Composable
fun StatCard(
    icon: ImageVector,
    value: String,
    unit: String,
    label: String,
    gradient: androidx.compose.ui.graphics.Brush,
    modifier: Modifier = Modifier
) {
    GradientCard(
        gradient = gradient,
        modifier = modifier,
        elevation = 6.dp
    ) {
        Icon(icon, null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                value,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(4.dp))
            Text(
                unit,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp
            )
        }
        Text(
            label,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 12.sp
        )
    }
}

// ========== ردیف پیشنهاد ==========
@Composable
fun SuggestionRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("• $label", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}
