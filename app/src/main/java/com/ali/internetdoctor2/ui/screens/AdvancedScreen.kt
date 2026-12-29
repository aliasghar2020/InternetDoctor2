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
            // دکمه اجرای تست‌ها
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

            // بخش IP Info
            if (ipInfo != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("🌐 اطلاعات IP", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(12.dp))
                        
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("IP آدرس", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(ipInfo?.ip ?: "نامشخص", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("شهر", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(ipInfo?.city ?: "نامشخص", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("کشور", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(ipInfo?.country ?: "نامشخص", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("ISP", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(ipInfo?.org ?: "نامشخص", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Timezone", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(ipInfo?.timezone ?: "نامشخص", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // بخش ISP Info
            if (ispInfo != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("📡 اطلاعات ISP", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(12.dp))
                        
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("نام", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(ispInfo?.name ?: "نامشخص", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("نوع", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(ispInfo?.type ?: "نامشخص", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("ASN", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(ispInfo?.asn ?: "نامشخص", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // بخش نتیجه Diagnosis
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
                        
                        Text(
                            diagnosisResult?.summary ?: "نتیجه‌ای موجود نیست",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        
                        if (diagnosisResult?.quality != null) {
                            Spacer(Modifier.height(8.dp))
                            val q = diagnosisResult!!.quality!!
                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("پینگ", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${q.pingMs} ms", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            }
                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("دانلود", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${String.format("%.2f", q.downloadSpeedMbps)} Mbps", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            }
                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("آپلود", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${String.format("%.2f", q.uploadSpeedMbps)} Mbps", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            }
                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("افت بسته", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${String.format("%.1f", q.packetLossPercent)}%", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // بخش IPv6
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.CardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("🌍 وضعیت IPv6", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("پشتیبانی", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(if (hasIPv6) "✅ بله" else "❌ خیر", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // بخش NAT Type
            if (natType != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("🔒 نوع NAT", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(12.dp))
                        
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("نوع NAT", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(natType?.name ?: "نامشخص", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                        
                        Spacer(Modifier.height(8.dp))
                        // ✅ ✅ ✅ اضافه کردن else برای exhaustiveness
                        Text(
                            when (natType) {
                                NATType.OPEN -> "✅ NAT باز - مناسب برای بازی و P2P"
                                NATType.MODERATE -> "⚠️ NAT متوسط - اکثر برنامه‌ها کار می‌کنند"
                                NATType.STRICT -> "❌ NAT بسته - محدودیت در بازی و P2P"
                                NATType.UNKNOWN -> "❓ نوع NAT نامشخص"
                                else -> "❓ وضعیت نامشخص"  // ✅ ✅ ✅ اضافه شد
                            },
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // بخش DNS Leak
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
                        
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("وضعیت", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                if (dnsLeakResult?.isLeaking == false) "✅ امن" else "⚠️ نشت DNS",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        Spacer(Modifier.height(8.dp))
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
