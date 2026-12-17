package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ali.internetdoctor2.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedScreen(viewModel: MainViewModel, navController: NavController) {
    val ispInfo by viewModel.ispInfo.collectAsState()
    val dnsLeakResult by viewModel.dnsLeakResult.collectAsState()
    val hasIPv6 by viewModel.hasIPv6.collectAsState()
    val natType by viewModel.natType.collectAsState()
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoading = true
        viewModel.runAdvancedTests()
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("تست‌های پیشرفته") },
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
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            // ✅ کارت اطلاعات ISP
            ispInfo?.let { info ->
                InfoCard(
                    title = "🌐 اطلاعات ISP",
                    content = buildString {
                        append("IP عمومی: ${info.publicIp}\n")
                        append("اپراتور: ${info.isp}\n")
                        append("شهر: ${info.city}\n")
                        append("کشور: ${info.country}")
                    }
                )
            }

            // ✅ کارت DNS Leak
            dnsLeakResult?.let { result ->
                InfoCard(
                    title = "🔒 تست DNS Leak",
                    content = buildString {
                        append("${result.message}\n\n")
                        append("DNS سرورها:\n")
                        result.dnsServers.forEach { dns ->
                            append("• $dns\n")
                        }
                    },
                    isWarning = result.isLeaking
                )
            }

            // ✅ کارت IPv6
            InfoCard(
                title = "📡 پشتیبانی IPv6",
                content = if (hasIPv6) "✅ شبکه شما از IPv6 پشتیبانی می‌کند"
                else "❌ شبکه شما فقط IPv4 دارد",
                isWarning = !hasIPv6
            )

            // ✅ کارت NAT Type
            natType?.let { nat ->
                InfoCard(
                    title = "🔍 نوع NAT",
                    content = "${nat.type}\n\n${nat.description}",
                    isWarning = nat.type.contains("Symmetric")
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                "💡 راهنما:\n" +
                "• NAT Full Cone: بهترین برای بازی آنلاین\n" +
                "• DNS Leak: اگر DNS سرورهای ISP شما نمایش داده شود، یعنی leak دارید\n" +
                "• IPv6: پروتکل جدیدتر اینترنت با آدرس‌دهی بهتر",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun InfoCard(title: String, content: String, isWarning: Boolean = false) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isWarning) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                content,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
