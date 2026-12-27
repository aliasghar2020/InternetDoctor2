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
import com.ali.internetdoctor2.network.MitmTester
import com.ali.internetdoctor2.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MitmTestScreen(navController: NavController) {
    val scope = rememberCoroutineScope()
    var isTesting by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<com.ali.internetdoctor2.network.MitmResult?>(null) }
    val tester = remember { MitmTester() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("تست MITM", fontWeight = FontWeight.Bold)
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
            AnimatedCard(index = 0) {
                GradientCard(
                    gradient = AppGradients.ErrorGradient,
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 12.dp
                ) {
                    Text("🔒 تست MITM", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("بررسی حملات مرد میانی", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                }
            }

            AnimatedCard(index = 1) {
                Button(
                    onClick = {
                        isTesting = true
                        result = null
                        scope.launch {
                            result = tester.testMitm()
                            isTesting = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                    enabled = !isTesting
                ) {
                    if (isTesting) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White)
                        Spacer(Modifier.width(10.dp))
                        Text("در حال تست...", color = Color.White)
                    } else {
                        Icon(Icons.Default.Security, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("شروع تست MITM", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            result?.let { res ->
                AnimatedCard(index = 2) {
                    GradientCard(
                        gradient = if (res.isVulnerable) AppGradients.ErrorGradient else AppGradients.SuccessGradient,
                        modifier = Modifier.fillMaxWidth(),
                        elevation = 8.dp
                    ) {
                        Text(
                            if (res.isVulnerable) "⚠️ آسیب‌پذیری یافت شد" else "✅ امن است",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }

                AnimatedCard(index = 3) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("🔐 اطلاعات گواهی", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(12.dp))
                            
                            // ✅ ✅ ✅ به جای InfoRow، از Row+Text استفاده می‌کنیم
                            MitmInfoRow("معتبر", if (res.certificateValid) "✅ بله" else "❌ خیر")
                            MitmInfoRow("صادرکننده", res.certificateIssuer)
                            MitmInfoRow("انقضا", res.certificateExpiry)
                            MitmInfoRow("TLS Version", res.tlsVersion)
                        }
                    }
                }

                if (res.vulnerabilities.isNotEmpty()) {
                    AnimatedCard(index = 4) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapes.CardShape,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("⚠️ آسیب‌پذیری‌ها", fontWeight = FontWeight.Bold, color = AppColors.Error)
                                Spacer(Modifier.height(8.dp))
                                res.vulnerabilities.forEach { v ->
                                    Text("• $v", color = AppColors.Error)
                                }
                            }
                        }
                    }
                }

                AnimatedCard(index = 5) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("📝 جزئیات", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text(res.details, fontSize = 13.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

// ✅ ✅ ✅ تابع محلی مخصوص این صفحه (private)
@Composable
private fun MitmInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}
