package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.NetworkWifi
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.HelpOutline, null, tint = AppColors.Warning)
                        Spacer(Modifier.width(8.dp))
                        Text("راهنمای برنامه", fontWeight = FontWeight.Bold)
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
            // هدر
            AnimatedCard(index = 0) {
                GradientCard(
                    gradient = AppGradients.WarningGradient,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "💡 راهنمای استفاده",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "همه چیز درباره تست اینترنت و مفاهیم شبکه",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                }
            }

            // کارت‌های راهنما
            AnimatedCard(index = 1) {
                GuideCard(
                    icon = Icons.Default.Speed,
                    title = "پینگ (Ping)",
                    description = "پینگ زمان رفت و برگشت بسته‌ها را نشان می‌دهد. پینگ کمتر = بهتر.\n\n• زیر 50ms: عالی (مناسب بازی)\n• 50-100ms: خوب\n• 100-200ms: متوسط\n• بالای 200ms: ضعیف",
                    gradient = AppGradients.BlueGradient
                )
            }

            AnimatedCard(index = 2) {
                GuideCard(
                    icon = Icons.Default.Speed,
                    title = "سرعت دانلود/آپلود",
                    description = "سرعت انتقال داده را نشان می‌دهد.\n\n• دانلود: سرعت دریافت فایل\n• آپلود: سرعت ارسال فایل\n• Mbps: مگابیت بر ثانیه",
                    gradient = AppGradients.SuccessGradient
                )
            }

            AnimatedCard(index = 3) {
                GuideCard(
                    icon = Icons.Default.Warning,
                    title = "افت بسته (Packet Loss)",
                    description = "درصد بسته‌هایی که به مقصد نمی‌رسند.\n\n• 0-2%: عالی\n• 2-5%: قابل قبول\n• 5-10%: مشکل‌دار\n• بالای 10%: بحرانی",
                    gradient = AppGradients.ErrorGradient
                )
            }

            AnimatedCard(index = 4) {
                GuideCard(
                    icon = Icons.Default.Dns,
                    title = "DNS Leak",
                    description = "اگر DNS سرورهای ISP نمایش داده شود، یعنی ترافیک DNS شما از سرورهای عمومی عبور نمی‌کند و احتمال نشت اطلاعات وجود دارد.",
                    gradient = AppGradients.PurpleGradient
                )
            }

            AnimatedCard(index = 5) {
                GuideCard(
                    icon = Icons.Default.NetworkWifi,
                    title = "IPv6",
                    description = "پروتکل جدیدتر اینترنت با آدرس‌دهی بهتر. اگر پشتیبانی شود، یعنی شبکه شما به‌روز است.",
                    gradient = AppGradients.TealGradient
                )
            }

            AnimatedCard(index = 6) {
                GuideCard(
                    icon = Icons.Default.Warning,
                    title = "NAT Type",
                    description = "• Full Cone: بهترین برای بازی و P2P\n• Restricted Cone: متوسط\n• Symmetric: بدترین - مشکلات زیاد در بازی",
                    gradient = AppGradients.WarningGradient
                )
            }

            AnimatedCard(index = 7) {
                GuideCard(
                    icon = Icons.Default.NetworkWifi,
                    title = "سیگنال WiFi (dBm)",
                    description = "قدرت سیگنال وای‌فای:\n\n• -30 تا -50: عالی\n• -50 تا -70: خوب\n• -70 تا -80: ضعیف\n• زیر -80: بسیار ضعیف",
                    gradient = AppGradients.PinkGradient
                )
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun GuideCard(
    icon: ImageVector,
    title: String,
    description: String,
    gradient: androidx.compose.ui.graphics.Brush
) {
    GradientCard(gradient = gradient, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                icon,
                null,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                title,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            description,
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = 20.sp
        )
    }
}
