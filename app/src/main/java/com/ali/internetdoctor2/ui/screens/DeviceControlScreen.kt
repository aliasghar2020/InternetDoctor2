package com.ali.internetdoctor2.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.net.InetAddress
import java.net.NetworkInterface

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
    var showBlockDialog by remember { mutableStateOf(false) }
    var autoDetectMessage by remember { mutableStateOf("") }
    var detectedMacRaw by remember { mutableStateOf("") }
    var hasLocationPermission by remember { mutableStateOf(false) }
    var showMacGuideDialog by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasLocationPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                               permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        
        if (hasLocationPermission) {
            val mac = detectMyMac(context, devices)
            if (mac.isNotEmpty() && mac != "02:00:00:00:00:00") {
                manualMac = mac
                detectedMacRaw = mac
                autoDetectMessage = "✅ MAC شناسایی شد: $mac"
            } else {
                detectedMacRaw = mac
                autoDetectMessage = "⚠️ MAC نامعتبر است\n\n" +
                    "🔴 احتمالاً به WiFi وصل نیستید\n" +
                    "📱 دکمه «باز کردن تنظیمات WiFi» را بزنید"
            }
        } else {
            autoDetectMessage = "❌ دسترسی Location لازم است"
        }
    }

    LaunchedEffect(Unit) {
        hasLocationPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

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
                    Text("🚫 قطع اینترنت بقیه", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("فقط شما به اینترنت دسترسی داشته باشید", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                }
            }

            // ✅ ✅ ✅ هشدار بزرگ اگر WiFi وصل نباشد
            if (!isWifiConnected) {
                AnimatedCard(index = 1) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.WifiOff,
                                    null,
                                    tint = AppColors.Error,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    "🔴 به WiFi وصل نیستید!",
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.Error,
                                    fontSize = 16.sp
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                when {
                                    isVpnActive -> "VPN روشن است و به داده موبایل وصل هستید"
                                    isCellularConnected -> "به داده موبایل (4G/5G) وصل هستید"
                                    else -> "هیچ اتصالی وجود ندارد"
                                },
                                fontSize = 13.sp,
                                color = Color(0xFF856404)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "⚠️ بدون اتصال به WiFi مودم:\n• MAC گوشی شناسایی نمی‌شود\n• دستگاه‌ها پیدا نمی‌شوند\n• قطع اینترنت کار نمی‌کند",
                                fontSize = 12.sp,
                                color = Color(0xFF856404)
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    try {
                                        val intent = Intent(Settings.ACTION_WIFI_SETTINGS)
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        try {
                                            val intent = Intent(Settings.ACTION_SETTINGS)
                                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            context.startActivity(intent)
                                        } catch (e2: Exception) { }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = AppShapes.ButtonShape,
                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
                            ) {
                                Icon(Icons.Default.Wifi, null, tint = Color.White)
                                Spacer(Modifier.width(8.dp))
                                Text("باز کردن تنظیمات WiFi", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // پیش‌نیازها
            AnimatedCard(index = 2) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("✅ پیش‌نیازها", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        
                        RequirementRow(
                            label = "اتصال به WiFi مودم",
                            isMet = isWifiConnected && !isVpnActive,
                            hint = if (!isWifiConnected) "به WiFi مودم وصل شوید" else "VPN را خاموش کنید"
                        )
                        RequirementRow(
                            label = "تنظیمات مودم ذخیره شده",
                            isMet = modemConfig != null,
                            hint = "به صفحه بهینه‌ساز مودم بروید"
                        )
                        RequirementRow(
                            label = "MAC گوشی شناسایی شده",
                            isMet = myMacAddress.isNotEmpty() && myMacAddress != "02:00:00:00:00:00",
                            hint = "اسکن شبکه یا وارد کردن دستی MAC"
                        )
                        RequirementRow(
                            label = "دستگاه‌ها اسکن شده",
                            isMet = devices.isNotEmpty(),
                            hint = "دکمه اسکن شبکه را بزنید"
                        )
                    }
                }
            }

            AnimatedCard(index = 3) {
                Button(
                    onClick = {
                        isScanning = true
                        devices = emptyList()
                        scanProgress = "در حال اسکن..."
                        scope.launch {
                            try {
                                val scannedDevices = scanWithArpTable(context) { progress ->
                                    scanProgress = progress
                                }
                                devices = scannedDevices
                                
                                if (scannedDevices.isEmpty()) {
                                    scanProgress = "⚠️ هیچ دستگاهی پیدا نشد\n\n💡 مطمئن شوید:\n• به WiFi مودم وصل هستید\n• VPN خاموش است"
                                } else {
                                    scanProgress = "✅ ${scannedDevices.size} دستگاه پیدا شد"
                                }
                                
                                if (myMacAddress.isEmpty() && scannedDevices.isNotEmpty()) {
                                    val detectedMac = detectMyMac(context, scannedDevices)
                                    detectedMacRaw = detectedMac
                                    if (detectedMac.isNotEmpty() && detectedMac != "02:00:00:00:00:00") {
                                        viewModel.setMyMacAddress(detectedMac)
                                        scanProgress = "✅ ${scannedDevices.size} دستگاه\nMAC گوشی: $detectedMac"
                                    }
                                }
                            } catch (e: Exception) {
                                scanProgress = "❌ خطا: ${e.message}"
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
                            else Color(0xFFFFF3CD)
                        )
                    ) {
                        Text(scanProgress, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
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
                            Text("📱 دستگاه‌های پیدا شده (${devices.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(12.dp))
                            
                            val myIp = getMyWifiIp(context)
                            devices.forEach { device ->
                                val isMyDevice = device.ip == myIp
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            if (isMyDevice) "📱 ${device.ip} (شما)" else device.ip,
                                            fontWeight = if (isMyDevice) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 13.sp,
                                            color = if (isMyDevice) AppColors.Primary else Color.Unspecified
                                        )
                                        Text("IP: ${device.ip}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (device.mac.isNotEmpty() && device.mac != "02:00:00:00:00:00") {
                                            Text("MAC: ${device.mac}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Icon(
                                        if (isMyDevice) Icons.Default.PhoneAndroid else Icons.Default.CheckCircle,
                                        null,
                                        tint = if (isMyDevice) AppColors.Primary else AppColors.Success,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            }
                        }
                    }
                }
            }

            if (myMacAddress.isEmpty() || myMacAddress == "02:00:00:00:00:00") {
                AnimatedCard(index = 6) {
                    OutlinedButton(
                        onClick = { 
                            showMacInputDialog = true
                            autoDetectMessage = ""
                            manualMac = ""
                            detectedMacRaw = ""
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = AppShapes.ButtonShape,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.Warning)
                    ) {
                        Icon(Icons.Default.Edit, null, tint = AppColors.Warning)
                        Spacer(Modifier.width(8.dp))
                        Text("وارد کردن MAC گوشی", color = AppColors.Warning, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                AnimatedCard(index = 6) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = AppColors.Success.copy(alpha = 0.1f))
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, null, tint = AppColors.Success)
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("MAC گوشی شما:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(myMacAddress, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AppColors.Success)
                            }
                            IconButton(onClick = { 
                                viewModel.setMyMacAddress("") 
                                manualMac = ""
                            }) {
                                Icon(Icons.Default.Close, null, tint = AppColors.Error)
                            }
                        }
                    }
                }
            }

            AnimatedCard(index = 7) {
                Button(
                    onClick = {
                        when {
                            !isWifiConnected -> {
                                viewModel.setControlMessage("❌ به WiFi مودم متصل نیستید\n\n💡 دکمه «باز کردن تنظیمات WiFi» را بزنید")
                            }
                            isVpnActive -> {
                                viewModel.setControlMessage("❌ VPN روشن است\n\n💡 VPN را خاموش کنید")
                            }
                            modemConfig == null -> {
                                showBlockDialog = true
                            }
                            myMacAddress.isEmpty() || myMacAddress == "02:00:00:00:00:00" -> {
                                showMacInputDialog = true
                            }
                            else -> {
                                viewModel.blockAllOtherDevices()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Purple, contentColor = Color.White)
                ) {
                    Icon(Icons.Default.Block, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isBlocking) "بازگردانی اتصال" else "قطع سایر دستگاه‌ها", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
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
                                Spacer(Modifier.height(8.dp))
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

            Spacer(Modifier.height(8.dp))
        }
    }

    // ✅ ✅ ✅ دیالوگ MAC با دکمه باز کردن تنظیمات گوشی
    if (showMacInputDialog) {
        AlertDialog(
            onDismissRequest = { showMacInputDialog = false },
            icon = { Icon(Icons.Default.Edit, null, tint = AppColors.Warning, modifier = Modifier.size(40.dp)) },
            title = { Text("وارد کردن MAC گوشی", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("MAC آدرس گوشی خود را وارد کنید:")
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = manualMac,
                        onValueChange = { 
                            val cleaned = it.uppercase().replace(Regex("[^A-F0-9:]"), "")
                            manualMac = cleaned
                        },
                        label = { Text("MAC Address") },
                        placeholder = { Text("AA:BB:CC:11:22:33") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    if (detectedMacRaw.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (detectedMacRaw == "02:00:00:00:00:00") 
                                    Color(0xFFFFF3CD) else MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (detectedMacRaw == "02:00:00:00:00:00") Icons.Default.Warning else Icons.Default.Info,
                                    null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text("تشخیص داده شده:", fontSize = 11.sp)
                                    Text(
                                        detectedMacRaw,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (detectedMacRaw == "02:00:00:00:00:00") 
                                            Color(0xFF856404) else AppColors.Primary
                                    )
                                }
                            }
                        }
                    }
                    
                    Spacer(Modifier.height(12.dp))
                    
                    // ✅ ✅ ✅ دکمه ۱: کپی خودکار
                    Button(
                        onClick = {
                            autoDetectMessage = "⏳ در حال شناسایی..."
                            
                            if (!hasLocationPermission) {
                                locationPermissionLauncher.launch(arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ))
                                autoDetectMessage = "⏳ در حال درخواست دسترسی Location..."
                            } else {
                                val mac = detectMyMac(context, devices)
                                detectedMacRaw = mac
                                if (mac.isNotEmpty() && mac != "02:00:00:00:00:00") {
                                    manualMac = mac
                                    autoDetectMessage = "✅ MAC شناسایی شد: $mac"
                                } else {
                                    autoDetectMessage = "⚠️ MAC نامعتبر (02:00...)\n\n🔴 به WiFi وصل نیستید؟"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.ButtonShape,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
                    ) {
                        Icon(Icons.Default.ContentCopy, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("کپی خودکار MAC گوشی", color = Color.White, fontSize = 13.sp)
                    }
                    
                    Spacer(Modifier.height(8.dp))
                    
                    // ✅ ✅ ✅ دکمه ۲: Paste از کلیپ‌بورد
                    Button(
                        onClick = {
                            try {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = clipboard.primaryClip
                                if (clip != null && clip.itemCount > 0) {
                                    val text = clip.getItemAt(0).text?.toString() ?: ""
                                    val macRegex = Regex("([0-9A-Fa-f]{2}[:-]){5}([0-9A-Fa-f]{2})")
                                    val match = macRegex.find(text)
                                    if (match != null) {
                                        manualMac = match.value.uppercase()
                                        autoDetectMessage = "✅ از کلیپ‌بورد کپی شد: ${match.value.uppercase()}"
                                    } else {
                                        autoDetectMessage = "⚠️ در کلیپ‌بورد MAC معتبر نیست\n\n💡 ابتدا از تنظیمات گوشی کپی کنید"
                                    }
                                } else {
                                    autoDetectMessage = "⚠️ کلیپ‌بورد خالی است"
                                }
                            } catch (e: Exception) {
                                autoDetectMessage = "❌ خطا در دسترسی به کلیپ‌بورد"
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.ButtonShape,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.Teal)
                    ) {
                        Icon(Icons.Default.ContentPaste, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Paste از کلیپ‌بورد", color = Color.White, fontSize = 13.sp)
                    }
                    
                    Spacer(Modifier.height(8.dp))
                    
                    // ✅ ✅ ✅ دکمه ۳: باز کردن تنظیمات گوشی
                    Button(
                        onClick = {
                            try {
                                val intent = Intent(Settings.ACTION_DEVICE_INFO_SETTINGS)
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(intent)
                                autoDetectMessage = "📱 صفحه وضعیت گوشی باز شد\n\n💡 به پایین اسکرول کنید\n• «MAC آدرس WiFi» را پیدا کنید\n• آن را کپی کنید\n• برگردید و Paste بزنید"
                            } catch (e: Exception) {
                                try {
                                    val intent = Intent(Settings.ACTION_SETTINGS)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    context.startActivity(intent)
                                    autoDetectMessage = "📱 تنظیمات گوشی باز شد\n\n💡 دنبال «درباره گوشی» بگردید"
                                } catch (e2: Exception) {
                                    autoDetectMessage = "❌ خطا در باز کردن تنظیمات"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.ButtonShape,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.Warning)
                    ) {
                        Icon(Icons.Default.PhoneAndroid, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("باز کردن تنظیمات گوشی", color = Color.White, fontSize = 13.sp)
                    }
                    
                    if (autoDetectMessage.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            autoDetectMessage,
                            fontSize = 12.sp,
                            color = if (autoDetectMessage.startsWith("✅")) AppColors.Success 
                                   else if (autoDetectMessage.startsWith("❌")) AppColors.Error 
                                   else Color(0xFF856404)
                        )
                    }
                    
                    Spacer(Modifier.height(12.dp))
                    
                    // ✅ ✅ ✅ دکمه راهنمای تصویری
                    OutlinedButton(
                        onClick = { showMacGuideDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.ButtonShape
                    ) {
                        Icon(Icons.Default.HelpOutline, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(4.dp))
                        Text("راهنمای تصویری پیدا کردن MAC", color = AppColors.Primary, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (manualMac.matches(Regex("^([0-9A-F]{2}[:-]){5}([0-9A-F]{2})$"))) {
                            viewModel.setMyMacAddress(manualMac.uppercase())
                            showMacInputDialog = false
                            manualMac = ""
                            autoDetectMessage = ""
                            detectedMacRaw = ""
                        } else {
                            autoDetectMessage = "❌ فرمت MAC اشتباه است\nمثال: AA:BB:CC:11:22:33"
                        }
                    },
                    shape = AppShapes.ButtonShape
                ) { Text("تأیید") }
            },
            dismissButton = {
                TextButton(onClick = { showMacInputDialog = false }) { Text("انصراف") }
            }
        )
    }

    // ✅ ✅ ✅ دیالوگ راهنمای تصویری MAC
    if (showMacGuideDialog) {
        AlertDialog(
            onDismissRequest = { showMacGuideDialog = false },
            icon = { Icon(Icons.Default.HelpOutline, null, tint = AppColors.Primary, modifier = Modifier.size(40.dp)) },
            title = { Text("راهنمای پیدا کردن MAC", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    // سامسونگ
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("📱 سامسونگ (Samsung):", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("1. تنظیمات", fontSize = 12.sp)
                            Text("2. درباره گوشی", fontSize = 12.sp)
                            Text("3. اطلاعات نرم‌افزار", fontSize = 12.sp)
                            Text("4. آدرس MAC WiFi ← کپی کنید", fontSize = 12.sp, color = AppColors.Primary, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    
                    // شیائومی
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("📱 شیائومی (Xiaomi):", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("1. تنظیمات", fontSize = 12.sp)
                            Text("2. درباره گوشی", fontSize = 12.sp)
                            Text("3. وضعیت", fontSize = 12.sp)
                            Text("4. آدرس MAC WiFi ← کپی کنید", fontSize = 12.sp, color = AppColors.Primary, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    
                    // هواوی
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("📱 هواوی / دیگر:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("1. تنظیمات", fontSize = 12.sp)
                            Text("2. درباره گوشی", fontSize = 12.sp)
                            Text("3. وضعیت", fontSize = 12.sp)
                            Text("4. آدرس MAC WiFi ← کپی کنید", fontSize = 12.sp, color = AppColors.Primary, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    
                    // ✅ ✅ ✅ روش جایگزین: از طریق WiFi
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("🔧 روش جایگزین (از پنل مودم):", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF856404))
                            Text("1. در مرورگر به 192.168.1.1 بروید", fontSize = 11.sp, color = Color(0xFF856404))
                            Text("2. وارد شوید (admin/admin)", fontSize = 11.sp, color = Color(0xFF856404))
                            Text("3. بخش Wireless → Connected Devices", fontSize = 11.sp, color = Color(0xFF856404))
                            Text("4. MAC گوشی خود را پیدا کنید", fontSize = 11.sp, color = Color(0xFF856404))
                            Text("5. کپی کنید و اینجا Paste کنید", fontSize = 11.sp, color = Color(0xFF856404))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showMacGuideDialog = false
                        // باز کردن مستقیم تنظیمات گوشی
                        try {
                            val intent = Intent(Settings.ACTION_DEVICE_INFO_SETTINGS)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(intent)
                        } catch (e: Exception) { }
                    },
                    shape = AppShapes.ButtonShape
                ) { Text("برو به تنظیمات") }
            },
            dismissButton = {
                TextButton(onClick = { showMacGuideDialog = false }) { Text("بستن") }
            }
        )
    }

    if (showBlockDialog) {
        AlertDialog(
            onDismissRequest = { showBlockDialog = false },
            icon = { Icon(Icons.Default.Info, null, tint = AppColors.Primary, modifier = Modifier.size(40.dp)) },
            title = { Text("تنظیم مودم لازم است", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("برای قطع اینترنت بقیه، باید اطلاعات مودم را وارد کنید:")
                    Spacer(Modifier.height(8.dp))
                    Text("• IP مودم (معمولاً 192.168.1.1)")
                    Text("• نام کاربری (معمولاً admin)")
                    Text("• رمز عبور (پشت مودم نوشته شده)")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showBlockDialog = false
                        navController.navigate("modem_optimizer")
                    },
                    shape = AppShapes.ButtonShape
                ) { Text("رفتن به تنظیمات") }
            },
            dismissButton = {
                TextButton(onClick = { showBlockDialog = false }) { Text("انصراف") }
            }
        )
    }
}

private fun detectMyMac(context: Context, devices: List<NetworkDevice>): String {
    val myIp = getMyWifiIp(context)
    
    // ✅ روش ۱: تطبیق IP با لیست دستگاه‌ها
    if (myIp.isNotEmpty() && devices.isNotEmpty()) {
        val myDevice = devices.firstOrNull { 
            it.ip == myIp && it.mac.isNotEmpty() && it.mac != "02:00:00:00:00:00" && it.mac != "00:00:00:00:00:00"
        }
        if (myDevice != null) return myDevice.mac.uppercase()
    }
    
    // ✅ روش ۲: فایل سیستم
    val interfaces = listOf("wlan0", "wlan1", "wifi0", "ath0", "ath1", "ap0", "swlan0")
    for (iface in interfaces) {
        try {
            val file = File("/sys/class/net/$iface/address")
            if (file.exists()) {
                val mac = file.readText().trim()
                if (mac.isNotEmpty() && mac != "00:00:00:00:00:00" && mac != "02:00:00:00:00:00" && mac.length == 17) {
                    return mac.uppercase()
                }
            }
        } catch (e: Exception) { }
    }
    
    // ✅ روش ۳: ARP table
    try {
        val arpProcess = Runtime.getRuntime().exec("cat /proc/net/arp")
        val reader = BufferedReader(InputStreamReader(arpProcess.inputStream))
        reader.readLine()
        var line: String?
        while (reader.readLine().also { line = it } != null) {
            val parts = line!!.split("\\s+".toRegex())
            if (parts.size >= 4 && parts[0] == myIp) {
                val mac = parts[3]
                if (mac != "00:00:00:00:00:00" && mac != "02:00:00:00:00:00") {
                    reader.close()
                    arpProcess.destroy()
                    return mac.uppercase()
                }
            }
        }
        reader.close()
        arpProcess.destroy()
    } catch (e: Exception) { }
    
    // ✅ روش ۴: ip link show
    try {
        val process = Runtime.getRuntime().exec("ip link show")
        val reader = BufferedReader(InputStreamReader(process.inputStream))
        var line: String?
        var currentIface = ""
        while (reader.readLine().also { line = it } != null) {
            val l = line!!.trim()
            if (l.contains(": wlan") || l.contains(": ath") || l.contains(": ap")) {
                currentIface = l
            } else if (l.contains("link/ether") && (currentIface.contains("wlan") || currentIface.contains("ath") || currentIface.contains("ap"))) {
                val regex = Regex("link/ether\\s+([0-9a-fA-F:]{17})")
                val match = regex.find(l)
                val mac = match?.groupValues?.get(1)
                if (mac != null && mac != "02:00:00:00:00:00") {
                    reader.close()
                    process.destroy()
                    return mac.uppercase()
                }
            }
        }
        reader.close()
        process.destroy()
    } catch (e: Exception) { }
    
    // ✅ روش ۵: NetworkInterface
    try {
        val netInterfaces = NetworkInterface.getNetworkInterfaces()
        for (intf in netInterfaces) {
            if (intf.name.startsWith("wlan") || intf.name.startsWith("ath") || intf.name == "ap0") {
                val hardwareAddress = intf.hardwareAddress
                if (hardwareAddress != null && hardwareAddress.isNotEmpty()) {
                    val mac = hardwareAddress.joinToString(":") { String.format("%02X", it) }
                    if (mac != "02:00:00:00:00:00") return mac
                }
            }
        }
    } catch (e: Exception) { }
    
    // ✅ روش ۶: WifiManager
    try {
        val wifiManager = context.getSystemService(Context.WIFI_SERVICE) as WifiManager
        @Suppress("DEPRECATION")
        val mac = wifiManager.connectionInfo.macAddress
        if (mac != null && mac != "02:00:00:00:00:00") return mac.uppercase()
    } catch (e: Exception) { }
    
    return "02:00:00:00:00:00"
}

private suspend fun scanWithArpTable(context: Context, onProgress: (String) -> Unit): List<NetworkDevice> = withContext(Dispatchers.IO) {
    val devices = mutableListOf<NetworkDevice>()
    val myIp = getMyWifiIp(context)
    
    if (myIp.isEmpty()) {
        onProgress("❌ IP گوشی پیدا نشد - به WiFi وصل شوید")
        return@withContext emptyList()
    }
    
    onProgress("📋 خواندن ARP table...")
    
    try {
        val arpProcess = Runtime.getRuntime().exec("cat /proc/net/arp")
        val reader = BufferedReader(InputStreamReader(arpProcess.inputStream))
        reader.readLine()
        var line: String?
        while (reader.readLine().also { line = it } != null) {
            val parts = line!!.split("\\s+".toRegex())
            if (parts.size >= 4) {
                val ip = parts[0]
                val mac = parts[3]
                if (ip != myIp && mac != "00:00:00:00:00:00" && mac != "02:00:00:00:00:00") {
                    devices.add(NetworkDevice(ip = ip, mac = mac.uppercase(), name = resolveHostName(ip), isAlive = true))
                }
            }
        }
        reader.close()
        arpProcess.destroy()
    } catch (e: Exception) { }
    
    try {
        val process = Runtime.getRuntime().exec("ip neigh show")
        val reader = BufferedReader(InputStreamReader(process.inputStream))
        var line: String?
        while (reader.readLine().also { line = it } != null) {
            val parts = line!!.split("\\s+".toRegex())
            if (parts.size >= 5) {
                val ip = parts[0]
                val state = parts.getOrNull(2) ?: ""
                val macIndex = parts.indexOf("lladdr")
                if (macIndex >= 0 && macIndex + 1 < parts.size) {
                    val mac = parts[macIndex + 1]
                    if (ip != myIp && (state == "REACHABLE" || state == "STALE" || state == "DELAYED") && mac != "00:00:00:00:00:00") {
                        if (devices.none { it.ip == ip }) {
                            devices.add(NetworkDevice(ip = ip, mac = mac.uppercase(), name = resolveHostName(ip), isAlive = true))
                        }
                    }
                }
            }
        }
        reader.close()
        process.destroy()
    } catch (e: Exception) { }
    
    if (devices.size < 5) {
        onProgress("🔍 اسکن IP ها...")
        val subnet = myIp.substringBeforeLast(".")
        val existingIps = devices.map { it.ip }.toSet()
        val coroutineScope = CoroutineScope(Dispatchers.IO)
        
        val pingResults = (1..254).map { i ->
            coroutineScope.async {
                val ip = "$subnet.$i"
                if (ip != myIp && ip !in existingIps) {
                    try {
                        val reachable = InetAddress.getByName(ip).isReachable(600)
                        if (reachable) NetworkDevice(ip = ip, mac = "", name = resolveHostName(ip), isAlive = true) 
                        else null
                    } catch (e: Exception) { null }
                } else null
            }
        }.awaitAll().filterNotNull()
        
        devices.addAll(pingResults)
    }
    
    val sorted = devices.sortedBy { ipToNumber(it.ip) }
    onProgress("✅ ${sorted.size} دستگاه پیدا شد")
    sorted
}

@Composable
fun RequirementRow(label: String, isMet: Boolean, hint: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (isMet) Icons.Default.CheckCircle else Icons.Default.Cancel,
            null,
            tint = if (isMet) AppColors.Success else AppColors.Error,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            if (!isMet) {
                Text("💡 $hint", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun ipToNumber(ip: String): Long {
    return try {
        val parts = ip.split(".")
        parts[0].toLong() * 16777216 + parts[1].toLong() * 65536 + parts[2].toLong() * 256 + parts[3].toLong()
    } catch (e: Exception) { 0 }
}

private fun getMyWifiIp(context: Context): String {
    return try {
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val ipInt = wifiManager.connectionInfo.ipAddress
        if (ipInt == 0) "" else
            "${ipInt and 0xFF}.${(ipInt shr 8) and 0xFF}." +
            "${(ipInt shr 16) and 0xFF}.${(ipInt shr 24) and 0xFF}"
    } catch (e: Exception) { "" }
}

private fun resolveHostName(ip: String): String {
    return try {
        val name = InetAddress.getByName(ip).hostName
        if (name != ip) name else ""
    } catch (e: Exception) { "" }
}
