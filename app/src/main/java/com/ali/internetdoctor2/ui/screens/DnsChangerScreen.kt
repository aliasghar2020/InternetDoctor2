package com.ali.internetdoctor2.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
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
    val clipboardManager = LocalClipboardManager.current
    val currentDns = remember { DnsManager.getCurrentDns(context) }
    var selectedDns by remember { mutableStateOf<DnsServer?>(null) }
    var message by remember { mutableStateOf("") }
    var messageType by remember { mutableStateOf(MessageType.INFO) }
    var showAdbDialog by remember { mutableStateOf(false) }
    var adbCommand by remember { mutableStateOf("") }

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
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedCard(index = 0) {
                GradientCard(gradient = AppGradients.TealGradient, modifier = Modifier.fillMaxWidth(), elevation = 12.dp) {
                    Text("🌐 تغییر DNS گوشی", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("DNS سریع‌تر = اینترنت سریع‌تر + امنیت بیشتر", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                }
            }

            // ✅ ✅ ✅ توضیح مهم درباره دسترسی سیستم
            AnimatedCard(index = 1) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, null, tint = Color(0xFF856404), modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("⚠️ نکته مهم", fontWeight = FontWeight.Bold, color = Color(0xFF856404))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "تغییر Private DNS به صورت خودکار نیاز به دسترسی سیستم دارد. " +
                            "شما می‌توانید:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF856404)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "1️⃣ از تنظیمات گوشی تغییر دهید (آسان‌ترین)\n" +
                            "2️⃣ یا با ADB دستور بدهید (پیشرفته)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF856404)
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    try {
                                        val intent = Intent(Settings.ACTION_SECURITY_SETTINGS)
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        try {
                                            val intent = Intent(Settings.ACTION_SETTINGS)
                                            context.startActivity(intent)
                                        } catch (e2: Exception) {
                                            message = "❌ خطا در باز کردن تنظیمات"
                                            messageType = MessageType.ERROR
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = AppShapes.ButtonShape,
                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
                            ) {
                                Icon(Icons.Default.Settings, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("تنظیمات", color = Color.White, fontSize = 13.sp)
                            }
                            OutlinedButton(
                                onClick = { showAdbDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = AppShapes.ButtonShape
                            ) {
                                Icon(Icons.Default.Terminal, null)
                                Spacer(Modifier.width(4.dp))
                                Text("ADB", fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // DNS فعلی
            AnimatedCard(index = 2) {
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
                AnimatedCard(index = index + 3) {
                    Surface(
                        onClick = {
                            selectedDns = dns
                            // ✅ ✅ ✅ باز کردن تنظیمات به جای تلاش برای تغییر خودکار
                            try {
                                val intent = Intent(Settings.ACTION_SECURITY_SETTINGS)
                                context.startActivity(intent)
                                message = "📱 در تنظیمات، Private DNS را روی ${dns.name} بگذارید:\n" +
                                    DnsManager.dnsToHostname(dns).ifEmpty { dns.primary }
                                messageType = MessageType.INFO
                            } catch (e: Exception) {
                                message = "❌ خطا در باز کردن تنظیمات"
                                messageType = MessageType.ERROR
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
                            containerColor = when (messageType) {
                                MessageType.SUCCESS -> MaterialTheme.colorScheme.primaryContainer
                                MessageType.ERROR -> MaterialTheme.colorScheme.errorContainer
                                MessageType.INFO -> MaterialTheme.colorScheme.surfaceVariant
                                MessageType.WARNING -> Color(0xFFFFF3CD)
                            }
                        )
                    ) {
                        Text(message, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }

    // ✅ ✅ ✅ دیالوگ راهنمای ADB
    if (showAdbDialog && selectedDns != null) {
        val hostname = DnsManager.dnsToHostname(selectedDns!!)
        adbCommand = "adb shell settings put global private_dns_mode hostname\n" +
            "adb shell settings put global private_dns_specifier $hostname"
        
        AlertDialog(
            onDismissRequest = { showAdbDialog = false },
            icon = { Icon(Icons.Default.Terminal, null, tint = AppColors.Primary, modifier = Modifier.size(40.dp)) },
            title = { Text("دستور ADB برای ${selectedDns!!.name}", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("این دستور را در کامپیوتر با ADB اجرا کنید:", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                    ) {
                        Text(
                            adbCommand,
                            color = Color(0xFF00FF00),
                            fontSize = 12.sp,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "💡 برای کپی کردن دستور، دکمه زیر را بزنید",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(adbCommand))
                        message = "✅ دستور کپی شد! در کامپیوتر با ADB اجرا کنید"
                        messageType = MessageType.SUCCESS
                        showAdbDialog = false
                    },
                    shape = AppShapes.ButtonShape
                ) {
                    Icon(Icons.Default.ContentCopy, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("کپی دستور", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdbDialog = false }) {
                    Text("بستن")
                }
            }
        )
    }
}
