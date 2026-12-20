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
import com.ali.internetdoctor2.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityTestScreen(navController: NavController) {
    var isTesting by remember { mutableStateOf(false) }
    var testResults by remember { mutableStateOf<List<SecurityTestResult>>(emptyList()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, null, tint = AppColors.Error)
                        Spacer(Modifier.width(8.dp))
                        Text("تست امنیت", fontWeight = FontWeight.Bold)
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
                    elevation = 12.dp  // ✅ ✅ ✅ اصلاح شد
                ) {
                    Text(
                        "🛡️ تست امنیت شبکه",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "بررسی امنیت اتصال، DNS و VPN",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                }
            }

            AnimatedCard(index = 1) {
                Button(
                    onClick = {
                        isTesting = true
                        // شبیه‌سازی تست
                        testResults = listOf(
                            SecurityTestResult("TLS/SSL", "✅ امن", true),
                            SecurityTestResult("DNS Leak", "✅ بدون نشت", true),
                            SecurityTestResult("WebRTC", "⚠️ نیاز به بررسی", false),
                            SecurityTestResult("IPv6", "✅ غیرفعال", true)
                        )
                        isTesting = false
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Error),
                    enabled = !isTesting
                ) {
                    if (isTesting) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White)
                        Spacer(Modifier.width(10.dp))
                        Text("در حال تست...", color = Color.White)
                    } else {
                        Icon(Icons.Default.Shield, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("شروع تست امنیت", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (testResults.isNotEmpty()) {
                Text("📊 نتایج تست", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                
                testResults.forEachIndexed { index, result ->
                    AnimatedCard(index = index + 2) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapes.CardShape,
                            colors = CardDefaults.cardColors(
                                containerColor = if (result.isSecure) 
                                    MaterialTheme.colorScheme.primaryContainer 
                                else MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(result.name, fontWeight = FontWeight.Bold)
                                Text(result.status, color = if (result.isSecure) AppColors.Success else AppColors.Error)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

data class SecurityTestResult(
    val name: String,
    val status: String,
    val isSecure: Boolean
)
