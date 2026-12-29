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
import com.ali.internetdoctor2.network.NATType
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedScreen(viewModel: MainViewModel, navController: NavController) {
    val scope = rememberCoroutineScope()
    val ipInfo by viewModel.ipInfo.collectAsState()
    val ispInfo by viewModel.ispInfo.collectAsState()
    val dnsLeakResult by viewModel.dnsLeakResult.collectAsState()
    val hasIPv6 by viewModel.hasIPv6.collectAsState()
    val natType by viewModel.natType.collectAsState()
    val isAdvancedLoading by viewModel.isAdvancedLoading.collectAsState()
    val diagnosisResult by viewModel.diagnosisResult.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Science, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("تست‌های پیشرفته", fontWeight = FontWeight.Bold)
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
            Button(
                onClick = { scope.launch { viewModel.runAdvancedTests() } },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = AppShapes.ButtonShape,
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                enabled = !isAdvancedLoading
            ) {
                if (isAdvancedLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White)
                } else {
                    Icon(Icons.Default.Science, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("اجرای تست‌های پیشرفته", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            if (ipInfo != null) {
                Card(modifier = Modifier.fillMaxWidth(), shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("🌐 اطلاعات IP", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("IP: ${ipInfo?.ip ?: "نامشخص"}", fontSize = 14.sp)
                        Text("شهر: ${ipInfo?.city ?: "نامشخص"}", fontSize = 14.sp)
                        Text("کشور: ${ipInfo?.country ?: "نامشخص"}", fontSize = 14.sp)
                        Text("ISP: ${ipInfo?.org ?: "نامشخص"}", fontSize = 14.sp)
                    }
                }
            }

            if (ispInfo != null) {
                Card(modifier = Modifier.fillMaxWidth(), shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("📡 اطلاعات ISP", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("نام: ${ispInfo?.name ?: "نامشخص"}", fontSize = 14.sp)
                        Text("نوع: ${ispInfo?.type ?: "نامشخص"}", fontSize = 14.sp)
                        Text("ASN: ${ispInfo?.asn ?: "نامشخص"}", fontSize = 14.sp)
                    }
                }
            }

            // ✅ نمایش LineQuality (نه NetworkQuality)
            if (diagnosisResult != null) {
                Card(modifier = Modifier.fillMaxWidth(), shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = if (diagnosisResult?.isHealthy == true) AppColors.Success.copy(alpha = 0.1f) else AppColors.Error.copy(alpha = 0.1f)
                    )) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("🔍 نتیجه آنالیز", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(diagnosisResult?.summary ?: "نتیجه‌ای موجود نیست", fontSize = 14.sp)
                        
                        // ✅ نمایش فیلدهای LineQuality
                        if (diagnosisResult?.quality != null) {
                            Spacer(Modifier.height(8.dp))
                            val q = diagnosisResult!!.quality!!
                            Text("📊 جزئیات کیفیت:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(Modifier.height(4.dp))
                            Text("• پینگ: ${q.pingMs} ms", fontSize = 13.sp)
                            Text("• دانلود: ${String.format("%.2f", q.downloadSpeedMbps)} Mbps", fontSize = 13.sp)
                            Text("• آپلود: ${String.format("%.2f", q.uploadSpeedMbps)} Mbps", fontSize = 13.sp)
                            Text("• افت بسته: ${String.format("%.1f", q.packetLossPercent)}%", fontSize = 13.sp)
                            Text("• جیتر: ${q.jitterMs} ms", fontSize = 13.sp)
                            Text("• قدرت سیگنال: ${q.signalStrengthDbm} dBm", fontSize = 13.sp)
                        }
                        
                        // ✅ نمایش ModemSettings
                        if (diagnosisResult?.suggestedSettings != null) {
                            Spacer(Modifier.height(8.dp))
                            val s = diagnosisResult!!.suggestedSettings!!
                            Text("⚙️ تنظیمات پیشنهادی مودم:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(Modifier.height(4.dp))
                            Text("• کانال: ${s.channel}", fontSize = 13.sp)
                            Text("• پهنای کانال: ${s.channelWidth}", fontSize = 13.sp)
                            Text("• MIMO: ${s.mimoMode}", fontSize = 13.sp)
                            Text("• حالت وایرلس: ${s.wirelessMode}", fontSize = 13.sp)
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth(), shape = AppShapes.CardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("🌍 وضعیت IPv6", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(if (hasIPv6) "✅ پشتیبانی می‌شود" else "❌ پشتیبانی نمی‌شود", fontSize = 14.sp)
                }
            }

            if (natType != null) {
                Card(modifier = Modifier.fillMaxWidth(), shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("🔒 نوع NAT", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("نوع: ${natType?.name ?: "نامشخص"}", fontSize = 14.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            when (natType) {
                                NATType.OPEN -> "✅ NAT باز"
                                NATType.MODERATE -> "⚠️ NAT متوسط"
                                NATType.STRICT -> "❌ NAT بسته"
                                NATType.UNKNOWN -> "❓ نامشخص"
                                else -> "❓ وضعیت نامشخص"
                            },
                            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (dnsLeakResult != null) {
                Card(modifier = Modifier.fillMaxWidth(), shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = if (dnsLeakResult?.isLeaking == false) AppColors.Success.copy(alpha = 0.1f) else AppColors.Error.copy(alpha = 0.1f)
                    )) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("🛡️ تست DNS Leak", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(if (dnsLeakResult?.isLeaking == false) "✅ امن" else "⚠️ نشت DNS", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(dnsLeakResult?.details ?: "", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}
