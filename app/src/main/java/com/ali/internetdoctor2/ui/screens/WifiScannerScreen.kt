package com.ali.internetdoctor2.ui.screens

import android.content.Intent
import android.net.Uri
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
import com.ali.internetdoctor2.network.WifiChannelScanner
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WifiScannerScreen(viewModel: MainViewModel, navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scanner = remember { WifiChannelScanner(context) }
    val modemConfig by viewModel.modemConfig.collectAsState()

    var isScanning by remember { mutableStateOf(false) }
    var scanResult by remember { mutableStateOf<WifiChannelScanner.ScanResult?>(null) }
    var isChanging by remember { mutableStateOf(false) }
    var changeMessage by remember { mutableStateOf<String?>(null) }
    var changeSuccess by remember { mutableStateOf(false) }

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
                        isScanning = true
                        scanResult = null
                        scope.launch {
                            scanResult = scanner.scanChannels()
                            isScanning = false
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
                        "را برای مودم خود پیدا کنید بهترین WiFi کانال",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                }
            }

            // دکمه اسکن
            AnimatedCard(index = 1) {
                Button(
                    onClick = {
                        isScanning = true
                        scanResult = null
                        scope.launch {
                            scanResult = scanner.scanChannels()
                            isScanning = false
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
            scanResult?.let { result ->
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
                                "کانال ${result.currentChannel} شلوغ است. به کانال ${result.bestChannel} تغییر دهید ⚠️",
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
                                        changeMessage = "❌ ابتدا مودم را در صفحه بهینه‌ساز تنظیم کنید\n\n💡 دکمه «تنظیمات مودم» را بزنید"
                                        changeSuccess = false
                                        isChanging = false
                                        return@launch
                                    }
                                    
                                    // ✅ ✅ ✅ تلاش برای تغییر خودکار کانال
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
                                        // ✅ ✅ ✅ fallback: باز کردن مستقیم صفحه تنظیمات
                                        changeMessage = "⚠️ تغییر خودکار ناموفق بود\n\n" +
                                            "🔧 باز کردن صفحه تنظیمات WiFi مودم...\n" +
                                            "در صفحه باز شده:\n" +
                                            "• Channel را روی $newChannel بگذارید\n" +
                                            "• Save را بزنید"
                                        changeSuccess = false
                                        
                                        // باز کردن deep link به صفحه تنظیمات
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

                // ✅ ✅ ✅ پیام نتیجه تغییر
                changeMessage?.let { msg ->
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
                                result.busyChannels.forEach { ch ->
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
                            result.freeChannels.forEach { ch ->
                                Text("• کانال $ch", color = AppColors.Primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } ?: run {
                if (!isScanning) {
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
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

// ✅ ✅ ✅ تابع تغییر خودکار کانال - تلاش با روش‌های مختلف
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
    
    // ✅ ✅ ✅ تعریف درخواست‌ها برای برندهای مختلف
    val attempts = when (brand.lowercase()) {
        "tp-link" -> listOf(
            Triple(
                "http://$ip/admin/mu_wlan.cgi?action=save&wireless.channel=$newChannel",
                "POST",
                ""
            ),
            Triple(
                "http://$ip/admin/wireless_settings.cgi",
                "POST",
                "channel=$newChannel&channelWidth=40MHz"
            )
        )
        "tenda" -> listOf(
            Triple(
                "http://$ip/goform/setWireless",
                "POST",
                "channel=$newChannel&bandWidth=40MHz"
            ),
            Triple(
                "http://$ip/goform/WifiSet",
                "POST",
                "Channel=$newChannel"
            )
        )
        "d-link" -> listOf(
            Triple(
                "http://$ip/formset/wlan_basic",
                "POST",
                "channel=$newChannel"
            ),
            Triple(
                "http://$ip/settings/wlan_basic.html",
                "POST",
                "channel=$newChannel"
            )
        )
        "zyxel" -> listOf(
            Triple(
                "http://$ip/xml-bin/wlan_basic.xml",
                "POST",
                "<channel>$newChannel</channel>"
            )
        )
        "huawei" -> listOf(
            Triple(
                "http://$ip/api/net/wlan/basic",
                "POST",
                "{\"Channel\":$newChannel}"
            )
        )
        else -> listOf(
            Triple("http://$ip/wireless_settings.cgi", "POST", "channel=$newChannel"),
            Triple("http://$ip/goform/setWireless", "POST", "channel=$newChannel"),
            Triple("http://$ip/admin/wireless.asp", "POST", "channel=$newChannel")
        )
    }
    
    // ✅ ✅ ✅ امتحان هر روش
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
            
            // ✅ اگر مودم پاسخ موفق داد
            if (code in 200..299) {
                return@withContext true
            }
        } catch (e: Exception) {
            // ادامه با روش بعدی
        }
    }
    
    false
}
