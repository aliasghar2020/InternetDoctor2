package com.ali.internetdoctor2.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedScreen(viewModel: MainViewModel, navController: NavController) {
    val ispInfo by viewModel.ispInfo.collectAsState()
    val dnsLeakResult by viewModel.dnsLeakResult.collectAsState()
    val hasIPv6 by viewModel.hasIPv6.collectAsState()
    val natType by viewModel.natType.collectAsState()
    val isLoading by viewModel.isAdvancedLoading.collectAsState()

    val scope = rememberCoroutineScope()

    // اجرای تست‌ها هنگام ورود به صفحه
    LaunchedEffect(Unit) {
        if (ispInfo == null && dnsLeakResult == null && natType == null) {
            viewModel.runAdvancedTests()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Tune, null, tint = AppColors.Teal)
                        Spacer(Modifier.width(8.dp))
                        Text("تست‌های پیشرفته", fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                },
                actions = {
                    // دکمه رفرش دستی
                    IconButton(onClick = {
                        scope.launch {
                            viewModel.runAdvancedTests()
                        }
                    }) {
                        Icon(Icons.Default.Tune, "اجرای مجدد", tint = AppColors.Teal)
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
            // نمایش Loading
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = AppColors.Teal, strokeWidth = 3.dp)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "در حال اجرای تست‌های پیشرفته...",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "لطفاً صبر کنید (حدود ۱۰-۱۵ ثانیه)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // کارت ISP
            AnimatedCard(index = 0) {
                GradientCard(
                    gradient = AppGradients.BlueGradient,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Public,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "🌐 اطلاعات ISP",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(12.dp))

                    if (isLoading) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.3f)
                        )
                    } else if (ispInfo != null) {
                        IspRow("IP عمومی", ispInfo!!.publicIp)
                        IspRow("اپراتور", ispInfo!!.isp)
                        IspRow("شهر", ispInfo!!.city)
                        IspRow("کشور", ispInfo!!.country)
                        if (ispInfo!!.org.isNotEmpty() && ispInfo!!.org != ispInfo!!.isp) {
                            IspRow("سازمان", ispInfo!!.org)
                        }
                    } else {
                        Text(
                            "❌ اطلاعات ISP دریافت نشد\n\n" +
                            "💡 دلیل احتمالی:\n" +
                            "• VPN روشن است\n" +
                            "• اتصال اینترنت ضعیف است\n" +
                            "• سرورهای ISP در دسترس نیستند",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // کارت هشدار VPN
            VpnWarningCard(
                modifier = Modifier.fillMaxWidth(),
                customMessage = "VPN اطلاعات ISP و DNS Leak را مخفی می‌کند."
            )

            // کارت DNS Leak
            AnimatedCard(index = 1) {
                val dnsGradient = when {
                    dnsLeakResult == null -> AppGradients.WarningGradient
                    dnsLeakResult!!.isLeaking -> AppGradients.WarningGradient
                    else -> AppGradients.SuccessGradient
                }
                GradientCard(gradient = dnsGradient, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Dns,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "🔒 تست DNS Leak",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(12.dp))

                    if (isLoading) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.3f)
                        )
                    } else if (dnsLeakResult != null) {
                        Text(
                            dnsLeakResult!!.message,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        if (dnsLeakResult!!.dnsServers.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "سرورها: ${dnsLeakResult!!.dnsServers.joinToString(", ")}",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 12.sp
                            )
                        }
                    } else {
                        Text(
                            "❌ DNS Leak تست نشد\n\n" +
                            "💡 دلیل: دسترسی به سرورهای DNS ممکن نیست",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // کارت IPv6
            AnimatedCard(index = 2) {
                val ipv6Gradient = if (hasIPv6) AppGradients.SuccessGradient else AppGradients.ErrorGradient
                GradientCard(gradient = ipv6Gradient, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Language,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "📡 پشتیبانی IPv6",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (hasIPv6) "✅ شبکه شما از IPv6 پشتیبانی می‌کند"
                        else "❌ شبکه شما فقط IPv4 دارد",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // کارت NAT
            AnimatedCard(index = 3) {
                natType?.let { nat ->
                    val natGradient = if (nat.type.contains("Full Cone"))
                        AppGradients.SuccessGradient
                    else if (nat.type.contains("Restricted"))
                        AppGradients.WarningGradient
                    else
                        AppGradients.ErrorGradient
                    GradientCard(gradient = natGradient, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Tune,
                                null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "🔍 نوع NAT",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            nat.type,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            nat.description,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } ?: run {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "🔍 نوع NAT",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(8.dp))
                            if (isLoading) {
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            } else {
                                Text(
                                    "❌ NAT تشخیص داده نشد\n\n" +
                                    "💡 دلیل: سرورهای STUN در دسترس نیستند",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            // کارت راهنما
            AnimatedCard(index = 4) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(
                                icon = Icons.Default.Lightbulb,
                                backgroundColor = AppColors.Warning,
                                iconColor = AppColors.Warning,
                                size = 40.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "💡 راهنما",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        GuideRow("NAT Full Cone: بهترین برای بازی آنلاین")
                        GuideRow("DNS Leak: اگر DNS سرورهای ISP نمایش داده شود، یعنی leak دارید")
                        GuideRow("IPv6: پروتکل جدیدتر اینترنت با آدرس‌دهی بهتر")
                        GuideRow("برای نتیجه دقیق‌تر، VPN را خاموش کنید")
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

// ========== کامپوننت ردیف ISP ==========
@Composable
fun IspRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            "$label:",
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 13.sp
        )
        Text(
            value,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

// ========== کامپوننت ردیف راهنما ==========
@Composable
fun GuideRow(text: String) {
    Text(
        "• $text",
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}
