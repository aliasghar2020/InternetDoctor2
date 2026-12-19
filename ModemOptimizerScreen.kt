package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Block
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModemOptimizerScreen(navController: NavController) {
    var selectedBrand by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("admin") }
    var password by remember { mutableStateOf("") }
    var isConnected by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var macFilteringEnabled by remember { mutableStateOf(false) }

    val brands = listOf("TP-Link", "D-Link", "Zyxel")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("⚙️ بهینه‌ساز مودم") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                }
            )
        }
    ) { paddingValues ->
        // ========== ✅ کارت هشدار VPN ==========
VpnWarningCard(
    modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 8.dp),
    customMessage = "برای اتصال به مودم و اعمال تنظیمات، VPN باید خاموش باشد."
)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // کارت انتخاب برند
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("📡 برند مودم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    brands.forEach { brand ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedBrand == brand,
                                onClick = { selectedBrand = brand }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(brand, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }

            // کارت اطلاعات ورود
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("🔑 اطلاعات ورود", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("نام کاربری") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("رمز عبور") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // دکمه اتصال
            Button(
                onClick = {
                    if (selectedBrand.isEmpty()) {
                        message = "⚠️ لطفاً برند مودم را انتخاب کنید"
                    } else if (password.isEmpty()) {
                        message = "⚠️ لطفاً رمز عبور را وارد کنید"
                    } else {
                        isLoading = true
                        message = "⏳ در حال اتصال به مودم..."
                        // TODO: اتصال واقعی به مودم
                        isLoading = false
                        isConnected = true
                        message = "✅ با موفقیت متصل شد"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Icon(Icons.Default.Router, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isConnected) "متصل است" else "اتصال به مودم")
                }
            }

            // دکمه بهینه‌سازی سرعت
            if (isConnected) {
                Button(
                    onClick = {
                        isLoading = true
                        message = "⏳ در حال بهینه‌سازی تنظیمات..."
                        // TODO: اعمال تنظیمات بهینه
                        isLoading = false
                        message = "✅ تنظیمات بهینه اعمال شد (Channel: 36, Width: 80MHz, Mode: AC)"
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Speed, null)
                    Spacer(Modifier.width(8.dp))
                    Text("بهینه‌سازی سرعت اینترنت")
                }

                // دکمه قطع دستگاه‌ها
                Button(
                    onClick = {
                        if (macFilteringEnabled) {
                            // غیرفعال‌سازی MAC Filtering
                            isLoading = true
                            message = "⏳ در حال بازگردانی اتصال دستگاه‌ها..."
                            // TODO: غیرفعال‌سازی MAC Filtering
                            isLoading = false
                            macFilteringEnabled = false
                            message = "✅ همه دستگاه‌ها دوباره متصل شدند"
                        } else {
                            // فعال‌سازی MAC Filtering
                            isLoading = true
                            message = "⏳ در حال قطع سایر دستگاه‌ها..."
                            // TODO: فعال‌سازی MAC Filtering
                            isLoading = false
                            macFilteringEnabled = true
                            message = "✅ سایر دستگاه‌ها قطع شدند (فقط شما متصل هستید)"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (macFilteringEnabled) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Icon(Icons.Default.Block, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (macFilteringEnabled) "بازگردانی اتصال دستگاه‌ها" else "قطع سایر دستگاه‌ها")
                }
            }

            // نمایش پیام
            if (message.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (message.startsWith("✅")) MaterialTheme.colorScheme.primaryContainer
                        else if (message.startsWith("⚠️")) MaterialTheme.colorScheme.errorContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(
                        message,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // راهنما
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("💡 راهنما", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("• این قابلیت فقط وقتی کار می‌کند که به وای‌فای مودم متصل باشید", style = MaterialTheme.typography.bodySmall)
                    Text("• username/password پیش‌فرض معمولاً admin/admin است", style = MaterialTheme.typography.bodySmall)
                    Text("• پس از بهینه‌سازی، ممکن است مودم reboot شود", style = MaterialTheme.typography.bodySmall)
                    Text("• MAC Filtering همه دستگاه‌ها به جز شما را قطع می‌کند", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
