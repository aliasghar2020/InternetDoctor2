package com.ali.internetdoctor2.ui.screens

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceControlScreen(viewModel: MainViewModel, navController: NavController) {
    val context = LocalContext.current
    val deviceList by viewModel.deviceList.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val isBlocking by viewModel.isBlocking.collectAsState()
    val myMacAddress by viewModel.myMacAddress.collectAsState()
    val controlMessage by viewModel.controlMessage.collectAsState()
    val modemConfig by viewModel.modemConfig.collectAsState()

    // ✅ ✅ ✅ تشخیص نوع اتصال فعلی
    val connectionInfo = remember {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork
        val caps = network?.let { cm.getNetworkCapabilities(it) }
        val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val isCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
        val isVpn = caps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
        Triple(isWifi, isCellular, isVpn)
    }
    val (isWifiConnected, isCellularConnected, isVpnActive) = connectionInfo

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MobileOff, null, tint = AppColors.Error)
                        Spacer(Modifier.width(8.dp))
                        Text("کنترل دستگاه‌ها", fontWeight = FontWeight.Bold)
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
            // هدر
            AnimatedCard(index = 0) {
                GradientCard(gradient = AppGradients.ErrorGradient, modifier = Modifier.fillMaxWidth()) {
                    Text("🚫 قطع اینترنت بقیه", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("فقط شما به اینترنت دسترسی داشته باشید", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "💡 این قابلیت روی مودم شما کار می‌کند. برای استفاده از MAC Filtering باید رمز مودم را داشته باشید و به همان وای‌فای متصل باشید.",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }
            }

            // ✅ ✅ ✅ هشدار اگر به WiFi مودم وصل نیست
            if (!isWifiConnected) {
                AnimatedCard(index = 1) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, null, tint = Color(0xFF856404), modifier = Modifier.size(28.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("⚠️ به WiFi مودم متصل نیستید", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF856404))
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                when {
                                    isVpnActive -> "VPN شما روشن است و به داده موبایل وصل هستید.\n\n" +
                                        "💡 برای استفاده از این قابلیت:\n" +
                                        "• VPN را خاموش کنید\n" +
                                        "• به WiFi مودم متصل شوید\n" +
                                        "• سپس دوباره تست کنید"
                                    isCellularConnected -> "شما به داده موبایل (4G/5G) متصل هستید، نه WiFi مودم.\n\n" +
                                        "💡 برای استفاده از این قابلیت:\n" +
                                        "• به WiFi مودم متصل شوید\n" +
                                        "• مطمئن شوید IP مودم (192.168.1.1) در دسترس است\n" +
                                        "• سپس دوباره تست کنید"
                                    else -> "برای استفاده از این قابلیت، باید به WiFi مودم متصل باشید."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF856404)
                            )
                        }
                    }
                }
            }

            // وضعیت شما
            AnimatedCard(index = 2) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(icon = Icons.Default.Wifi, backgroundColor = AppColors.Teal, iconColor = AppColors.Teal, size = 40.dp)
                            Spacer(Modifier.width(12.dp))
                            Text("📱 وضعیت شما", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(12.dp))
                        StatusRow("مودم ذخیره‌شده", if (modemConfig != null) "✅ ${modemConfig!!.brand} (${modemConfig!!.ipAddress})" else "❌ تنظیم نشده")
                        StatusRow("گوشی شما MAC", if (myMacAddress.isNotEmpty()) "✅ $myMacAddress" else "⏳ شناسایی نشده")
                        StatusRow("حالت فعلی", if (isBlocking) "🔴 قطع بقیه" else "🟢 همه متصل هستند")
                        StatusRow("نوع اتصال", when {
                            isVpnActive -> "🌐 VPN"
                            isWifiConnected -> "📶 WiFi"
                            isCellularConnected -> "📱 داده موبایل"
                            else -> "❌ نامشخص"
                        })
                    }
                }
            }

            // دکمه خواندن لیست
            AnimatedCard(index = 3) {
                Button(
                    onClick = { viewModel.scanDevices() },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary, contentColor = Color.White),
                    enabled = !isScanning && isWifiConnected && !isVpnActive
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("در حال اسکن...", color = Color.White, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Default.Search, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("خواندن لیست دستگاه‌های متصل", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // ✅ ✅ ✅ پیام خطا با راهنمای بهتر
            controlMessage?.let { msg ->
                AnimatedCard(index = 4) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                msg.startsWith("✅") -> MaterialTheme.colorScheme.primaryContainer
                                msg.startsWith("❌") -> MaterialTheme.colorScheme.errorContainer
                                else -> Color(0xFFFFF3CD)
                            }
                        )
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                when {
                                    msg.startsWith("✅") -> Icons.Default.CheckCircle
                                    msg.startsWith("❌") -> Icons.Default.Error
                                    else -> Icons.Default.Warning
                                },
                                null,
                                tint = when {
                                    msg.startsWith("✅") -> AppColors.Success
                                    msg.startsWith("❌") -> AppColors.Error
                                    else -> Color(0xFF856404)
                                }
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(msg, style = MaterialTheme.typography.bodyMedium)
                                // ✅ ✅ ✅ راهنمای اضافی برای خطاهای رایج
                                if (msg.contains("MAC") && msg.contains("شناسایی نشد")) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "💡 راه‌حل‌ها:\n" +
                                        "• به WiFi مودم وصل شوید (نه داده موبایل)\n" +
                                        "• VPN را خاموش کنید\n" +
                                        "• مودم را ریستارت کنید\n" +
                                        "• یا از پنل مودم (دکمه پایین صفحه اصلی) استفاده کنید",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF856404)
                                    )
                                }
                                if (msg.contains("اتصال") && msg.contains("ناموفق")) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "💡 راه‌حل‌ها:\n" +
                                        "• IP مودم را چک کنید (192.168.1.1 یا 192.168.0.1)\n" +
                                        "• رمز مودم را از پشت دستگاه بخوانید\n" +
                                        "• VPN را خاموش کنید\n" +
                                        "• مطمئن شوید به همان WiFi وصل هستید",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF856404)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // لیست دستگاه‌ها
            if (deviceList.isNotEmpty()) {
                AnimatedCard(index = 5) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("📱 دستگاه‌های متصل (${deviceList.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(12.dp))
                            deviceList.forEach { device ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(device.deviceName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(device.ipAddress, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(device.macAddress, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            // دکمه قطع سایر دستگاه‌ها
            AnimatedCard(index = 6) {
                Button(
                    onClick = {
                        if (myMacAddress.isEmpty()) {
                            viewModel.scanDevices()
                        } else {
                            viewModel.blockAllOtherDevices()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Purple, contentColor = Color.White),
                    enabled = !isScanning && isWifiConnected && !isVpnActive && modemConfig != null
                ) {
                    Icon(Icons.Default.Block, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isBlocking) "بازگردانی اتصال" else "قطع سایر دستگاه‌ها", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            if (isBlocking) {
                AnimatedCard(index = 7) {
                    Button(
                        onClick = { viewModel.restoreAllDevices() },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = AppShapes.ButtonShape,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.Success, contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.Refresh, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("بازگردانی همه دستگاه‌ها", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // دکمه تغییر اطلاعات مودم
            AnimatedCard(index = 8) {
                OutlinedButton(
                    onClick = { navController.navigate("modem_optimizer") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.Primary)
                ) {
                    Icon(Icons.Default.Settings, null, tint = AppColors.Primary)
                    Spacer(Modifier.width(8.dp))
                    Text("تغییر اطلاعات مودم", color = AppColors.Primary, fontWeight = FontWeight.Bold)
                }
            }

            // ✅ ✅ ✅ پنل مودم (راه‌حل جایگزین)
            AnimatedCard(index = 9) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("💡 اگر این قابلیت کار نکرد:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("• از پنل مودم (دکمه پایین صفحه اصلی) استفاده کنید", style = MaterialTheme.typography.bodySmall)
                        Text("• به بخش MAC Filtering بروید", style = MaterialTheme.typography.bodySmall)
                        Text("• گوشی خود را در لیست سفید قرار دهید", style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { navController.navigate("modem_list") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapes.ButtonShape
                        ) {
                            Icon(Icons.Default.Language, null, tint = AppColors.Primary)
                            Spacer(Modifier.width(8.dp))
                            Text("باز کردن پنل مودم", color = AppColors.Primary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun StatusRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}
