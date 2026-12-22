package com.ali.internetdoctor2.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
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
import kotlinx.coroutines.launch

// ✅ ✅ ✅ داده‌های محلی برای این صفحه
data class ChannelInfo(
    val channel: Int,
    val count: Int
)

data class WifiScanResult(
    val currentChannel: Int,
    val bestChannel: Int,
    val busyChannels: List<ChannelInfo>,
    val freeChannels: List<Int>,
    val allNetworks: List<NetworkInfo>
)

data class NetworkInfo(
    val ssid: String,
    val channel: Int,
    val signalStrength: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WifiScannerScreen(viewModel: MainViewModel, navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val modemConfig by viewModel.modemConfig.collectAsState()

    var isScanning by remember { mutableStateOf(false) }
    var scanResult by remember { mutableStateOf<WifiScanResult?>(null) }
    var isChanging by remember { mutableStateOf(false) }
    var changeMessage by remember { mutableStateOf<String?>(null) }
    var changeSuccess by remember { mutableStateOf(false) }
    var hasPermission by remember { mutableStateOf(false) }

    // ✅ ✅ ✅ درخواست دسترسی Location
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                       permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        
        if (hasPermission) {
            // شروع اسکن بعد از گرفتن دسترسی
            scope.launch {
                isScanning = true
                scanResult = null
                scanResult = performWifiScan(context)
                isScanning = false
            }
        } else {
            changeMessage = "❌ بدون دسترسی Location، اسکن WiFi ممکن نیست"
        }
    }

    // بررسی اولیه دسترسی
    LaunchedEffect(Unit) {
        hasPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Wifi, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("WiFi اسکن کانال", fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        if (!hasPermission) {
                            locationPermissionLauncher.launch(arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ))
                        } else {
                            scope.launch {
                                isScanning = true
                                scanResult = null
                                scanResult = performWifiScan(context)
                                isScanning = false
                            }
                        }
                    }) {
                        Icon(Icons.Default.Refresh, "اسکن مجدد")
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
                    gradient = AppGradients.PurpleGradient,
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 12.dp
                ) {
                    Text(
                        "📶 WiFi اسکن کانال‌ها",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "بهترین کانال WiFi را برای مودم خود پیدا کنید",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                }
            }

            // دکمه اسکن
            AnimatedCard(index = 1) {
                Button(
                    onClick = {
                        if (!hasPermission) {
                            locationPermissionLauncher.launch(arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ))
                            changeMessage = "⏳ در حال درخواست دسترسی Location..."
                        } else {
                            scope.launch {
                                isScanning = true
                                scanResult = null
                                scanResult = performWifiScan(context)
                                isScanning = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                    enabled = !isScanning
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White)
                        Spacer(Modifier.width(10.dp))
                        Text("در حال اسکن...", color = Color.White)
                    } else {
                        Icon(Icons.Default.Search, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("شروع اسکن کانال‌ها", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // نتیجه اسکن
            val result = scanResult
            if (result != null) {
                // پیشنهاد
                AnimatedCard(index = 2) {
                    GradientCard(
                        gradient = if (result.currentChannel == result.bestChannel) 
                            AppGradients.SuccessGradient else AppGradients.WarningGradient,
                        modifier = Modifier.fillMaxWidth(),
                        elevation = 8.dp
                    ) {
                        Text("✅ پیشنهاد", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (result.currentChannel == result.bestChannel)
                                "کانال فعلی شما بهینه است 👍"
                            else
                                "⚠️ کانال ${result.currentChannel} شلوغ است. به کانال ${result.bestChannel} تغییر دهید",
                            color = Color.White,
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("بهترین کانال", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                                Text("${result.bestChannel}", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("کانال فعلی", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                                Text("${result.currentChannel}", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // ✅ ✅ ✅ دکمه تغییر خودکار کانال
                if (result.currentChannel != result.bestChannel) {
                    AnimatedCard(index = 3) {
                        Button(
                            onClick = {
                                isChanging = true
                                changeMessage = null
                                scope.launch {
                                    val newChannel = result.bestChannel
                                    val config = modemConfig
                                    
                                    if (config == null) {
                                        changeMessage = "❌ ابتدا مودم را در صفحه بهینه‌ساز تنظیم کنید\n\n💡 دکمه «تغییر اطلاعات مودم» را بزنید"
                                        changeSuccess = false
                                        isChanging = false
                                        return@launch
                                    }
                                    
                                    // تلاش برای تغییر خودکار کانال
                                    val success = tryChangeChannelAutomatically(
                                        ip = config.ipAddress,
                                        username = config.username,
                                        password = config.password,
                                        brand = config.brand,
                                        newChannel = newChannel
                                    )
                                    
                                    if (success) {
                                        changeMessage = "✅ کانال با موفقیت به $newChannel تغییر کرد!\n\n💡 اگر WiFi قطع شد، دوباره وصل شوید"
                                        changeSuccess = true
                                    } else {
                                        changeMessage = "⚠️ تغییر خودکار ناموفق بود\n\n" +
                                            "🔧 باز کردن صفحه تنظیمات WiFi مودم...\n" +
                                            "در صفحه باز شده:\n" +
                                            "• Channel را روی $newChannel بگذارید\n" +
                                            "• Save را بزنید"
                                        changeSuccess = false
                                        
                                        // باز کردن مستقیم صفحه تنظیمات WiFi
                                        try {
                                            val settingsUrl = when (config.brand.lowercase()) {
                                                "tp-link" -> "http://${config.ipAddress}/admin/wireless.asp"
                                                "tenda" -> "http://${config.ipAddress}/wireless.html"
                                                "d-link" -> "http://${config.ipAddress}/level_1/wireless_basic.html"
                                                "zyxel" -> "http://${config.ipAddress}/wlan_basic.htm"
                                                "huawei" -> "http://${config.ipAddress}/html/wlan/wlan_basic.html"
                                                else -> "http://${config.ipAddress}"
                                            }
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(settingsUrl))
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            changeMessage += "\n\n💡 به صورت دستی به http://${config.ipAddress} بروید"
                                        }
                                    }
                                    isChanging = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = AppShapes.ButtonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppColors.Success,
                                contentColor = Color.White
                            ),
                            enabled = !isChanging
                        ) {
                            if (isChanging) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White)
                                Spacer(Modifier.width(10.dp))
                                Text("در حال تغییر کانال...", color = Color.White)
                            } else {
                                Icon(Icons.Default.Bolt, null, tint = Color.White)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "⚡ تغییر خودکار به کانال ${result.bestChannel}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }

                // پیام نتیجه تغییر
                val msg = changeMessage
                if (msg != null) {
                    AnimatedCard(index = 4) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapes.CardShape,
                            colors = CardDefaults.cardColors(
                                containerColor = if (changeSuccess) 
                                    MaterialTheme.colorScheme.primaryContainer 
                                else Color(0xFFFFF3CD)
                            )
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                                Icon(
                                    if (changeSuccess) Icons.Default.CheckCircle else Icons.Default.Info,
                                    null,
                                    tint = if (changeSuccess) AppColors.Success else Color(0xFF856404),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(msg, style = MaterialTheme.typography.bodyMedium)
                                    if (!changeSuccess) {
                                        Spacer(Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = {
                                                val config = modemConfig
                                                if (config != null) {
                                                    try {
                                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("http://${config.ipAddress}"))
                                                        context.startActivity(intent)
                                                    } catch (e: Exception) { }
                                                }
                                            },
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
                }

                // کانال‌های شلوغ
                AnimatedCard(index = 5) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("📊 کانال‌های شلوغ (اجتناب کنید)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            if (result.busyChannels.isEmpty()) {
                                Text("✅ هیچ کانال شلوغی یافت نشد", color = AppColors.Success)
                            } else {
                                result.busyChannels.forEach { ch: ChannelInfo ->
                                    Text("⚠️ کانال ${ch.channel} - ${ch.count} شبکه")
                                }
                            }
                        }
                    }
                }

                // کانال‌های آزاد
                AnimatedCard(index = 6) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("✅ کانال‌های آزاد", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            result.freeChannels.forEach { ch: Int ->
                                Text("• کانال $ch", color = AppColors.Primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else if (!isScanning) {
                AnimatedCard(index = 2) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.Wifi,
                                null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(Modifier.height(16.dp))
                            Text("برای شروع، دکمه اسکن را بزنید")
                            if (!hasPermission) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "⚠️ دسترسی Location لازم است",
                                    color = AppColors.Warning,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

// ✅ ✅ ✅ تابع اسکن WiFi با WifiManager
private fun performWifiScan(context: Context): WifiScanResult {
    val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
    
    // ✅ دریافت کانال فعلی
    val currentChannel = try {
        @Suppress("DEPRECATION")
        val wifiInfo = wifiManager.connectionInfo
        // Android معمولاً فرکانس را برمی‌گرداند، باید به کانال تبدیل شود
        val freq = wifiInfo.frequency
        if (freq > 0) frequencyToChannel(freq) else 1
    } catch (e: Exception) {
        1
    }
    
    // ✅ اسکن شبکه‌های WiFi
    val networks = mutableListOf<NetworkInfo>()
    
    try {
        @Suppress("DEPRECATION")
        val scanResults = wifiManager.scanResults
        if (scanResults != null) {
            for (result in scanResults) {
                val freq = result.frequency
                val channel = frequencyToChannel(freq)
                val signal = result.level
                networks.add(NetworkInfo(result.SSID ?: "Unknown", channel, signal))
            }
        }
    } catch (e: Exception) {
        // اسکن ممکن است نیاز به دسترسی داشته باشد
    }
    
    // ✅ محاسبه تعداد شبکه در هر کانال
    val channelCounts = mutableMapOf<Int, Int>()
    for (net in networks) {
        channelCounts[net.channel] = (channelCounts[net.channel] ?: 0) + 1
    }
    
    // ✅ پیدا کردن کانال‌های شلوغ (بیش از 2 شبکه)
    val busyChannels = channelCounts.entries
        .filter { it.value > 2 }
        .map { ChannelInfo(it.key, it.value) }
        .sortedBy { it.channel }
    
    // ✅ پیدا کردن کانال‌های آزاد (کانال 1-13 که شبکه ندارند یا کم دارند)
    val freeChannels = (1..13).filter { ch ->
        (channelCounts[ch] ?: 0) <= 1
    }
    
    // ✅ پیدا کردن بهترین کانال (کانال آزاد با کمترین تداخل)
    val bestChannel = freeChannels.firstOrNull() ?: 
        channelCounts.entries.minByOrNull { it.value }?.key ?: 1
    
    return WifiScanResult(
        currentChannel = currentChannel,
        bestChannel = bestChannel,
        busyChannels = busyChannels,
        freeChannels = freeChannels,
        allNetworks = networks
    )
}

// ✅ ✅ ✅ تبدیل فرکانس به کانال
private fun frequencyToChannel(freq: Int): Int {
    return when {
        freq <= 0 -> 1
        freq < 2412 -> 1
        freq == 2484 -> 14
        freq < 5000 -> (freq - 2407) / 5
        freq == 5935 -> 2
        freq < 5935 -> (freq - 5000) / 5
        else -> (freq - 5950) / 5
    }
}

// ✅ ✅ ✅ تابع تغییر خودکار کانال
private suspend fun tryChangeChannelAutomatically(
    ip: String,
    username: String,
    password: String,
    brand: String,
    newChannel: Int
): Boolean = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
    val auth = "Basic " + android.util.Base64.encodeToString(
        "$username:$password".toByteArray(),
        android.util.Base64.NO_WRAP
    )
    
    val attempts = when (brand.lowercase()) {
        "tp-link" -> listOf(
            Triple("http://$ip/admin/mu_wlan.cgi?action=save&wireless.channel=$newChannel", "POST", ""),
            Triple("http://$ip/admin/wireless_settings.cgi", "POST", "channel=$newChannel&channelWidth=40MHz")
        )
        "tenda" -> listOf(
            Triple("http://$ip/goform/setWireless", "POST", "channel=$newChannel&bandWidth=40MHz"),
            Triple("http://$ip/goform/WifiSet", "POST", "Channel=$newChannel")
        )
        "d-link" -> listOf(
            Triple("http://$ip/formset/wlan_basic", "POST", "channel=$newChannel"),
            Triple("http://$ip/settings/wlan_basic.html", "POST", "channel=$newChannel")
        )
        "zyxel" -> listOf(
            Triple("http://$ip/xml-bin/wlan_basic.xml", "POST", "<channel>$newChannel</channel>")
        )
        "huawei" -> listOf(
            Triple("http://$ip/api/net/wlan/basic", "POST", "{\"Channel\":$newChannel}")
        )
        else -> listOf(
            Triple("http://$ip/wireless_settings.cgi", "POST", "channel=$newChannel"),
            Triple("http://$ip/goform/setWireless", "POST", "channel=$newChannel"),
            Triple("http://$ip/admin/wireless.asp", "POST", "channel=$newChannel")
        )
    }
    
    for ((urlStr, method, body) in attempts) {
        try {
            val conn = java.net.URL(urlStr).openConnection() as java.net.HttpURLConnection
            conn.connectTimeout = 4000
            conn.readTimeout = 4000
            conn.requestMethod = method
            conn.doOutput = true
            conn.setRequestProperty("Authorization", auth)
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 12)")
            
            if (body.isNotEmpty()) {
                conn.outputStream.write(body.toByteArray())
                conn.outputStream.flush()
            }
            conn.outputStream.close()
            
            val code = conn.responseCode
            conn.disconnect()
            
            if (code in 200..299) {
                return@withContext true
            }
        } catch (e: Exception) {
            // ادامه با روش بعدی
        }
    }
    
    false
}
