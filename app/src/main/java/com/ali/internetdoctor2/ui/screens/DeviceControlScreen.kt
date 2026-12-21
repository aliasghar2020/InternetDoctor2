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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.InetAddress

data class NetworkDevice(
    val ip: String,
    val mac: String,
    val name: String,
    val isAlive: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceControlScreen(viewModel: MainViewModel, navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    val modemConfig by viewModel.modemConfig.collectAsState()
    val myMacAddress by viewModel.myMacAddress.collectAsState()
    val controlMessage by viewModel.controlMessage.collectAsState()
    val isBlocking by viewModel.isBlocking.collectAsState()
    
    var devices by remember { mutableStateOf<List<NetworkDevice>>(emptyList()) }
    var isScanning by remember { mutableStateOf(false) }
    var scanProgress by remember { mutableStateOf("") }
    var showMacInputDialog by remember { mutableStateOf(false) }
    var manualMac by remember { mutableStateOf("") }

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
                    Text(
                        "🚫 قطع اینترنت بقیه",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "فقط شما به اینترنت دسترسی داشته باشید",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "💡 این قابلیت از MAC Filtering مودم استفاده می‌کند. برای استفاده باید رمز مودم را داشته باشید و به همان وای‌فای متصل باشید.",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }
            }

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
                                    isVpnActive -> "VPN شما روشن است و به داده موبایل وصل هستید.\n\n💡 برای استفاده:\n• VPN را خاموش کنید\n• به WiFi مودم متصل شوید"
                                    isCellularConnected -> "شما به داده موبایل متصل هستید، نه WiFi مودم.\n\n💡 برای استفاده:\n• به WiFi مودم متصل شوید"
                                    else -> "برای استفاده، باید به WiFi مودم متصل باشید."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF856404)
                            )
                        }
                    }
                }
            }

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

            AnimatedCard(index = 3) {
                Button(
                    onClick = {
                        isScanning = true
                        devices = emptyList()
                        scanProgress = "در حال اسکن شبکه..."
                        scope.launch {
                            try {
                                val scannedDevices = scanLocalNetwork(context) { progress ->
                                    scanProgress = progress
                                }
                                devices = scannedDevices
                                scanProgress = "✅ ${scannedDevices.size} دستگاه پیدا شد"
                                
                                if (myMacAddress.isEmpty()) {
                                    val myIp = getMyWifiIp(context)
                                    val myDevice = scannedDevices.firstOrNull { it.ip == myIp }
                                    if (myDevice != null && myDevice.mac.isNotEmpty() && myDevice.mac != "02:00:00:00:00:00") {
                                        viewModel.setMyMacAddress(myDevice.mac)
                                    }
                                }
                            } catch (e: Exception) {
                                scanProgress = "❌ خطا در اسکن: ${e.message}"
                            } finally {
                                isScanning = false
                            }
                        }
                    },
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
                        Text("اسکن شبکه (پیدا کردن دستگاه‌ها)", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (scanProgress.isNotEmpty()) {
                AnimatedCard(index = 4) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(
                            containerColor = if (scanProgress.startsWith("✅")) MaterialTheme.colorScheme.primaryContainer
                            else if (scanProgress.startsWith("❌")) MaterialTheme.colorScheme.errorContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Text(
                            scanProgress,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            if (devices.isNotEmpty()) {
                AnimatedCard(index = 5) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Devices, null, tint = AppColors.Primary, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("📱 دستگاه‌های پیدا شده (${devices.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(12.dp))
                            
                            devices.forEach { device ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            device.name.ifEmpty { device.ip },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            "IP: ${device.ip}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (device.mac.isNotEmpty() && device.mac != "02:00:00:00:00:00") {
                                            Text(
                                                "MAC: ${device.mac}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Icon(
                                        if (device.isAlive) Icons.Default.CheckCircle else Icons.Default.Close,
                                        null,
                                        tint = if (device.isAlive) AppColors.Success else AppColors.Error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            }
                        }
                    }
                }
            }

            if (myMacAddress.isEmpty() && devices.isNotEmpty()) {
                AnimatedCard(index = 6) {
                    OutlinedButton(
                        onClick = { showMacInputDialog = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = AppShapes.ButtonShape,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.Warning)
                    ) {
                        Icon(Icons.Default.Edit, null, tint = AppColors.Warning)
                        Spacer(Modifier.width(8.dp))
                        Text("وارد کردن دستی MAC گوشی", color = AppColors.Warning, fontWeight = FontWeight.Bold)
                    }
                }
            }

            AnimatedCard(index = 7) {
                Button(
                    onClick = {
                        if (myMacAddress.isEmpty()) {
                            viewModel.setControlMessage("❌ ابتدا MAC گوشی خود را شناسایی کنید (با اسکن شبکه یا وارد کردن دستی)")
                        } else if (modemConfig == null) {
                            viewModel.setControlMessage("❌ ابتدا مودم را در صفحه بهینه‌ساز تنظیم کنید")
                        } else {
                            viewModel.blockAllOtherDevices()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Purple, contentColor = Color.White),
                    enabled = isWifiConnected && !isVpnActive && modemConfig != null && myMacAddress.isNotEmpty()
                ) {
                    Icon(Icons.Default.Block, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isBlocking) "بازگردانی اتصال" else "قطع سایر دستگاه‌ها", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            if (isBlocking) {
                AnimatedCard(index = 8) {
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

            controlMessage?.let { msg ->
                AnimatedCard(index = 9) {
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
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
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
                                if (msg.contains("MAC") && msg.contains("شناسایی نشد")) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "💡 راه‌حل‌ها:\n" +
                                        "• دکمه «اسکن شبکه» را بزنید\n" +
                                        "• یا MAC گوشی را دستی وارد کنید\n" +
                                        "• VPN را خاموش کنید\n" +
                                        "• به WiFi مودم وصل شوید",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF856404)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AnimatedCard(index = 10) {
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

            AnimatedCard(index = 11) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("💡 اگر این قابلیت کار نکرد:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("• از پنل مودم (دکمه پایین صفحه اصلی) استفاده کنید", style = MaterialTheme.typography.bodySmall)
                        Text("• به بخش MAC Filtering یا Access Control بروید", style = MaterialTheme.typography.bodySmall)
                        Text("• گوشی خود را در لیست سفید (Whitelist) قرار دهید", style = MaterialTheme.typography.bodySmall)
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

    // ✅ ✅ ✅ دیالوگ وارد کردن MAC با دکمه کپی خودکار
    if (showMacInputDialog) {
        AlertDialog(
            onDismissRequest = { showMacInputDialog = false },
            icon = { Icon(Icons.Default.Edit, null, tint = AppColors.Warning, modifier = Modifier.size(40.dp)) },
            title = { Text("وارد کردن MAC گوشی", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("MAC آدرس گوشی خود را وارد کنید:")
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "💡 برای پیدا کردن MAC:\n" +
                        "• Android: تنظیمات → درباره گوشی → وضعیت → MAC WiFi\n" +
                        "• یا از لیست دستگاه‌های بالا، IP گوشی خود را پیدا کنید",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = manualMac,
                        onValueChange = { manualMac = it },
                        label = { Text("MAC Address (مثال: AA:BB:CC:11:22:33)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    // ✅ ✅ ✅ دکمه کپی خودکار MAC گوشی
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            try {
                                // روش ۱: WiFiManager
                                val wifiManager = context.getSystemService(Context.WIFI_SERVICE) as WifiManager
                                @Suppress("DEPRECATION")
                                val mac = wifiManager.connectionInfo.macAddress
                                if (mac != null && mac != "02:00:00:00:00:00") {
                                    manualMac = mac.uppercase()
                                } else {
                                    // روش ۲: فایل سیستم
                                    val file = java.io.File("/sys/class/net/wlan0/address")
                                    if (file.exists()) {
                                        val fileMac = file.readText().trim()
                                        if (fileMac.isNotEmpty() && fileMac != "02:00:00:00:00:00") {
                                            manualMac = fileMac.uppercase()
                                        } else {
                                            manualMac = "❌ شناسایی نشد - لطفاً دستی وارد کنید"
                                        }
                                    } else {
                                        manualMac = "❌ شناسایی نشد - لطفاً دستی وارد کنید"
                                    }
                                }
                            } catch (e: Exception) {
                                manualMac = "❌ خطا: ${e.message}"
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.ButtonShape
                    ) {
                        Icon(Icons.Default.ContentCopy, null, tint = AppColors.Primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("کپی خودکار MAC گوشی", color = AppColors.Primary, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (manualMac.matches(Regex("^([0-9A-Fa-f]{2}[:-]){5}([0-9A-Fa-f]{2})$"))) {
                            viewModel.setMyMacAddress(manualMac.uppercase())
                            showMacInputDialog = false
                            manualMac = ""
                        } else {
                            viewModel.setControlMessage("❌ فرمت MAC اشتباه است. مثال: AA:BB:CC:11:22:33")
                        }
                    },
                    shape = AppShapes.ButtonShape
                ) {
                    Text("تأیید")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMacInputDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }
}

private suspend fun scanLocalNetwork(context: Context, onProgress: (String) -> Unit): List<NetworkDevice> = withContext(Dispatchers.IO) {
    val devices = mutableListOf<NetworkDevice>()
    val myIp = getMyWifiIp(context)
    
    if (myIp.isEmpty()) {
        onProgress("❌ IP گوشی پیدا نشد")
        return@withContext emptyList()
    }
    
    onProgress("📋 خواندن ARP table...")
    try {
        val arpProcess = Runtime.getRuntime().exec("cat /proc/net/arp")
        val arpReader = BufferedReader(InputStreamReader(arpProcess.inputStream))
        arpReader.readLine()
        var line: String?
        while (arpReader.readLine().also { line = it } != null) {
            val parts = line!!.split("\\s+".toRegex())
            if (parts.size >= 4) {
                val ip = parts[0]
                val mac = parts[3]
                val flags = parts.getOrNull(2) ?: ""
                val isComplete = flags.contains("0x2") || flags.contains("0x6")
                if (ip != myIp && mac != "00:00:00:00:00:00" && isComplete) {
                    devices.add(NetworkDevice(ip = ip, mac = mac, name = resolveHostName(ip), isAlive = true))
                }
            }
        }
        arpReader.close()
        arpProcess.destroy()
    } catch (e: Exception) {
    }
    
    onProgress("🔍 اسکن IP ها (ping sweep)...")
    val subnet = myIp.substringBeforeLast(".")
    val coroutineScope = kotlinx.coroutines.CoroutineScope(Dispatchers.IO)
    
    val pingResults = (1..254).map { i ->
        coroutineScope.async {
            val ip = "$subnet.$i"
            if (ip != myIp) {
                try {
                    val reachable = InetAddress.getByName(ip).isReachable(800)
                    if (reachable) {
                        NetworkDevice(ip = ip, mac = "", name = resolveHostName(ip), isAlive = true)
                    } else null
                } catch (e: Exception) {
                    null
                }
            } else null
        }
    }.awaitAll().filterNotNull()
    
    val existingIps = devices.map { it.ip }.toSet()
    pingResults.forEach { device ->
        if (device.ip !in existingIps) {
            devices.add(device)
        }
    }
    
    val sorted = devices.sortedBy { ipToNumber(it.ip) }
    
    onProgress("✅ ${sorted.size} دستگاه پیدا شد")
    sorted
}

private fun ipToNumber(ip: String): Long {
    return try {
        val parts = ip.split(".")
        parts[0].toLong() * 16777216 + parts[1].toLong() * 65536 + parts[2].toLong() * 256 + parts[3].toLong()
    } catch (e: Exception) {
        0
    }
}

private fun getMyWifiIp(context: Context): String {
    return try {
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val ipInt = wifiManager.connectionInfo.ipAddress
        if (ipInt == 0) "" else
            "${ipInt and 0xFF}.${(ipInt shr 8) and 0xFF}." +
            "${(ipInt shr 16) and 0xFF}.${(ipInt shr 24) and 0xFF}"
    } catch (e: Exception) {
        ""
    }
}

private fun resolveHostName(ip: String): String {
    return try {
        val name = InetAddress.getByName(ip).hostName
        if (name != ip) name else ""
    } catch (e: Exception) {
        ""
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
