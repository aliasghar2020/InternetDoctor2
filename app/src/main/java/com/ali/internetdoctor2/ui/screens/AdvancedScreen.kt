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
import com.ali.internetdoctor2.network.AdvancedNetworkInfo
import com.ali.internetdoctor2.network.DNSLeakResult
import com.ali.internetdoctor2.network.ISPInfo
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
            // ✅ دکمه اجرای تست‌ها
            Button(
                onClick = {
                    scope.launch {
                        viewModel.runAdvancedTests()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = AppShapes.ButtonShape,
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                enabled = !isAdvancedLoading
            ) {
                if (isAdvancedLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White)
                    Spacer(Modifier.width(10.dp))
                    Text("در حال تست...", color = Color.White)
                } else {
                    Icon(Icons.Default.Science, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("اجرای تست‌های پیشرفته", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // ✅ ✅ ✅ بخش IP Info (اصلاح شده)
            if (ipInfo != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("🌐 اطلاعات IP", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(12.dp))
                        
                        // ✅ استفاده از فیلدهای درست IpInfo
                        InfoRow("IP آدرس", ipInfo?.ip ?: "نامشخص")
                        InfoRow("شهر", ipInfo?.city ?: "نامشخص")
                        InfoRow("کشور", ipInfo?.country ?: "نامشخص")
                        InfoRow("ISP", ipInfo?.org ?: "نامشخص")
                        InfoRow("Timezone", ipInfo?.timezone ?: "نامشخص")
                    }
                }
            }

            // ✅ ✅ ✅ بخش ISP Info (اصلاح شده)
            if (ispInfo != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("📡 اطلاعات ISP", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(12.dp))
                        
                        InfoRow("نام", ispInfo?.name ?: "نامشخص")
                        InfoRow("نوع", ispInfo?.type ?: "نامشخص")
                        InfoRow("ASN", ispInfo?.asn ?: "نامشخص")
                    }
                }
            }

            // ✅ ✅ ✅ بخش نتیجه Diagnosis (اصلاح شده - summary به جای message)
            if (diagnosisResult != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = if (diagnosisResult?.isHealthy == true) 
                            AppColors.Success.copy(alpha = 0.1f) 
                        else 
                            AppColors.Error.copy(alpha = 0.1f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("🔍 نتیجه آنالیز", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(12.dp))
                        
                        // ✅ ✅ ✅ استفاده از summary به جای message
                        Text(
                            diagnosisResult?.summary ?: "نتیجه‌ای موجود نیست",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        
                        if (diagnosisResult?.quality != null) {
                            Spacer(Modifier.height(8.dp))
                            val q = diagnosisResult!!.quality!!
                            InfoRow("پینگ", "${q.pingMs} ms")
                            InfoRow("دانلود", "${String.format("%.2f", q.downloadSpeedMbps)} Mbps")
                            InfoRow("آپلود", "${String.format("%.2f", q.uploadSpeedMbps)} Mbps")
                            InfoRow("افت بسته", "${String.format("%.1f", q.packetLossPercent)}%")
                        }
                    }
                }
            }

            // ✅ ✅ ✅ بخش IPv6
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.CardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("🌍 وضعیت IPv6", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(12.dp))
                    InfoRow(
                        "پشتیبانی",
                        if (hasIPv6) "✅ بله" else "❌ خیر"
                    )
                }
            }

            // ✅ ✅ ✅ بخش NAT Type (اصلاح شده - name به جای type)
            if (natType != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("🔒 نوع NAT", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(12.dp))
                        
                        // ✅ ✅ ✅ استفاده از name به جای type
                        InfoRow("نوع NAT", natType?.name ?: "نامشخص")
                        
                        Spacer(Modifier.height(8.dp))
                        Text(
                            when (natType) {
                                NATType.OPEN -> "✅ NAT باز - مناسب برای بازی و P2P"
                                NATType.MODERATE -> "⚠️ NAT متوسط - اکثر برنامه‌ها کار می‌کنند"
                                NATType.STRICT -> "❌ NAT بسته - محدودیت در بازی و P2P"
                                NATType.UNKNOWN -> "❓ نوع NAT نامشخص"
                                else -> "نامشخص"
                            },
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ✅ ✅ ✅ بخش DNS Leak (اصلاح شده - details به جای description)
            if (dnsLeakResult != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = if (dnsLeakResult?.isLeaking == false)
                            AppColors.Success.copy(alpha = 0.1f)
                        else
                            AppColors.Error.copy(alpha = 0.1f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("🛡️ تست DNS Leak", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(12.dp))
                        
                        InfoRow(
                            "وضعیت",
                            if (dnsLeakResult?.isLeaking == false) "✅ امن" else "⚠️ نشت DNS"
                        )
                        
                        Spacer(Modifier.height(8.dp))
                        
                        // ✅ ✅ ✅ استفاده از details به جای description
                        Text(
                            dnsLeakResult?.details ?: "جزئیاتی موجود نیست",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        if (dnsLeakResult?.dnsServers?.isNotEmpty() == true) {
                            Spacer(Modifier.height(8.dp))
                            Text("سرورهای DNS:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            dnsLeakResult!!.dnsServers.forEach { server ->
                                Text("• $server", fontSize = 12.sp, modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}
