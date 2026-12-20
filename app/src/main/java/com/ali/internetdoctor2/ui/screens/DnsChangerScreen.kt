package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.network.DnsManager
import com.ali.internetdoctor2.network.DnsServer
import com.ali.internetdoctor2.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DnsChangerScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentDns = remember { DnsManager.getCurrentDns(context) }
    // ✅ ✅ ✅ استفاده از DnsServer به جای DnsManager.DnsServer
    var selectedDns by remember { mutableStateOf<DnsServer?>(null) }
    var message by remember { mutableStateOf("") }
    var isApplying by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Dns, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("تغییر DNS", fontWeight = FontWeight.Bold)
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
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedCard(index = 0) {
                GradientCard(gradient = AppGradients.TealGradient, modifier = Modifier.fillMaxWidth()) {
                    Text("🌐 تغییر DNS گوشی", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("DNS سریع‌تر = اینترنت سریع‌تر + امنیت بیشتر", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                }
            }

            // DNS فعلی
            AnimatedCard(index = 1) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("📡 DNS فعلی شما", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        if (currentDns.isNotEmpty()) {
                            currentDns.forEach { dns ->
                                Text("• $dns", style = MaterialTheme.typography.bodyMedium)
                            }
                        } else {
                            Text("نامشخص", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // لیست DNS ها
            Text("🔒 انتخاب DNS جدید", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            DnsManager.dnsServers.forEachIndexed { index, dns ->
                AnimatedCard(index = index + 2) {
                    Surface(
                        onClick = {
                            selectedDns = dns
                            isApplying = true
                            message = "⏳ در حال اعمال..."
                            scope.launch {
                                if (dns.name == "پیش‌فرض ISP") {
                                    val success = DnsManager.disablePrivateDns(context)
                                    isApplying = false
                                    message = if (success) "✅ DNS به حالت پیش‌فرض برگشت" else "❌ خطا در تغییر DNS"
                                } else {
                                    val hostname = DnsManager.dnsToHostname(dns)
                                    val success = DnsManager.setPrivateDns(context, hostname)
                                    isApplying = false
                                    message = if (success) "✅ DNS به ${dns.name} تغییر کرد" else "❌ خطا (نیاز به دسترسی سیستم)"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        color = if (selectedDns == dns) AppColors.Primary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (selectedDns == dns) BorderStroke(2.dp, AppColors.Primary) else null
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (dns.isPrivate) Icons.Default.Security else Icons.Default.Dns,
                                null,
                                tint = if (dns.isPrivate) AppColors.Success else AppColors.Primary,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(dns.name, fontWeight = FontWeight.Bold)
                                Text(dns.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (dns.primary.isNotEmpty()) {
                                    Text("${dns.primary} / ${dns.secondary}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (selectedDns == dns) {
                                Icon(Icons.Default.CheckCircle, null, tint = AppColors.Success)
                            }
                        }
                    }
                }
            }

            if (message.isNotEmpty()) {
                AnimatedCard(index = 20) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (message.startsWith("✅")) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(message, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}
