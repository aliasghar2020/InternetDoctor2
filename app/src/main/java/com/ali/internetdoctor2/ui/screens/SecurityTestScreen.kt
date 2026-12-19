package com.ali.internetdoctor2.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.network.SecurityTester
import com.ali.internetdoctor2.network.SecurityTestResult
import com.ali.internetdoctor2.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityTestScreen(navController: NavController) {
    var testResult by remember { mutableStateOf<SecurityTestResult?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val securityTester = remember { SecurityTester() }

    LaunchedEffect(Unit) {
        isLoading = true
        testResult = securityTester.runSecurityTest()
        isLoading = false
    }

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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = AppColors.Error)
                    Spacer(Modifier.height(16.dp))
                    Text("در حال بررسی امنیت شبکه...")
                }
            } else {
                testResult?.let { result ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // کارت امتیاز امنیت
                        AnimatedCard(index = 0) {
                            val gradient = when {
                                result.securityScore >= 80 -> AppGradients.SuccessGradient
                                result.securityScore >= 60 -> AppGradients.WarningGradient
                                else -> AppGradients.ErrorGradient
                            }
                            GradientCard(
                                gradient = gradient,
                                modifier = Modifier.fillMaxWidth(),
                                elevation = 12.dp
                            ) {
                                SecurityScoreContent(result.securityScore)
                            }
                        }

                        // کارت وضعیت SSL/TLS
                        AnimatedCard(index = 1) {
                            StatusCard(
                                icon = Icons.Default.Lock,
                                title = "🔐 SSL/TLS",
                                value = result.sslTlsVersion,
                                isGood = result.sslTlsVersion.contains("1.2") || result.sslTlsVersion.contains("1.3")
                            )
                        }

                        // کارت MITM
                        AnimatedCard(index = 2) {
                            StatusCard(
                                icon = Icons.Default.Shield,
                                title = "🛡️ محافظت MITM",
                                value = if (result.isMitmProtected) "فعال ✅" else "غیرفعال ❌",
                                isGood = result.isMitmProtected
                            )
                        }

                        // کارت DNS over HTTPS
                        AnimatedCard(index = 3) {
                            StatusCard(
                                icon = Icons.Default.CheckCircle,
                                title = "🌐 DNS over HTTPS",
                                value = if (result.dnsOverHttps) "فعال ✅" else "غیرفعال ❌",
                                isGood = result.dnsOverHttps
                            )
                        }

                        // کارت پورت‌های باز
                        if (result.openPorts.isNotEmpty()) {
                            AnimatedCard(index = 4) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = AppShapes.CardShape,
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Default.Warning,
                                                null,
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                            Spacer(Modifier.width(12.dp))
                                            Text(
                                                "⚠️ پورت‌های باز",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            "پورت‌های ${result.openPorts.joinToString()} باز هستند و ممکن است خطرناک باشند.",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }

                        // کارت پیشنهادات
                        AnimatedCard(index = 5) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = AppShapes.CardShape,
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconBadge(
                                            icon = Icons.Default.Warning,
                                            backgroundColor = AppColors.Warning,
                                            iconColor = AppColors.Warning,
                                            size = 40.dp
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Text(
                                            "💡 پیشنهادات امنیتی",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    result.recommendations.forEach { rec ->
                                        Text(
                                            "• $rec",
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SecurityScoreContent(score: Int) {
    val animatedScore = remember { Animatable(0f) }

    LaunchedEffect(score) {
        animatedScore.animateTo(score.toFloat(), tween(1500))
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.Shield,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(56.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "امتیاز امنیت",
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 14.sp
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "${animatedScore.value.toInt()}/100",
            fontSize = 56.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(Modifier.height(12.dp))
        Text(
            when {
                score >= 80 -> "🏆 عالی - شبکه امن است"
                score >= 60 -> "⚠️ متوسط - نیاز به بهبود"
                else -> "❌ ضعیف - خطر امنیتی"
            },
            color = Color.White,
            fontSize = 13.sp
        )
    }
}

@Composable
fun StatusCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    isGood: Boolean
) {
    val gradient = if (isGood) AppGradients.SuccessGradient else AppGradients.ErrorGradient
    GradientCard(gradient = gradient, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                icon,
                null,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                value,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
