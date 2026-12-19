package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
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
fun ProFeaturesScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, tint = AppColors.Warning)
                        Spacer(Modifier.width(8.dp))
                        Text("نسخه Pro", fontWeight = FontWeight.Bold)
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
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Star,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Internet Doctor Pro",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "تمام ویژگی‌های پیشرفته را باز کنید",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // ویژگی‌های Pro
            AnimatedCard(index = 1) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "✨ ویژگی‌های نسخه Pro",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(12.dp))

                        ProFeature("🚫 حذف تبلیغات", true)
                        ProFeature("📊 تست امنیت پیشرفته", true)
                        ProFeature("🌐 تست کامل IPv6", true)
                        ProFeature("📈 خروجی Excel", true)
                        ProFeature("🔔 هشدارهای پیشرفته", true)
                        ProFeature("🎮 حالت Gaming حرفه‌ای", true)
                        ProFeature("📱 پشتیبانی اولویت‌دار", true)
                    }
                }
            }

            // قیمت‌ها
            AnimatedCard(index = 2) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "💰 انتخاب پلن",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(12.dp))

                        PricingOption(
                            title = "ماهانه",
                            price = "۲۹,۰۰۰ تومان",
                            period = "هر ماه",
                            selected = false,
                            onClick = { }
                        )

                        Spacer(Modifier.height(8.dp))

                        PricingOption(
                            title = "سالانه",
                            price = "۲۴۹,۰۰۰ تومان",
                            period = "هر سال (۴۰٪ تخفیف)",
                            selected = true,
                            onClick = { }
                        )

                        Spacer(Modifier.height(8.dp))

                        PricingOption(
                            title = "مادام‌العمر",
                            price = "۴۹۹,۰۰۰ تومان",
                            period = "یکبار پرداخت",
                            selected = false,
                            onClick = { }
                        )
                    }
                }
            }

            // دکمه خرید
            AnimatedCard(index = 3) {
                Button(
                    onClick = {
                        // در نسخه واقعی، اینجا به درگاه پرداخت متصل می‌شود
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.Warning,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.Star, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "ارتقا به Pro",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun ProFeature(feature: String, included: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (included) Icons.Default.CheckCircle else Icons.Default.Warning,
            null,
            tint = if (included) AppColors.Success else AppColors.Warning,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            feature,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun PricingOption(
    title: String,
    price: String,
    period: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.CardShape,
        color = if (selected) AppColors.Warning.copy(alpha = 0.1f)
        else MaterialTheme.colorScheme.surface,
        border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, AppColors.Warning)
        else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    period,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                price,
                fontWeight = FontWeight.Bold,
                color = if (selected) AppColors.Warning
                else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
