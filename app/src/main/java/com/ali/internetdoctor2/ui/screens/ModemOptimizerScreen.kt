package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Wifi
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
import com.ali.internetdoctor2.data.ModemDataStore
import com.ali.internetdoctor2.network.ConnectedDevice
import com.ali.internetdoctor2.network.ModemConfig
import com.ali.internetdoctor2.network.ModemController
import com.ali.internetdoctor2.network.ModemDetector
import com.ali.internetdoctor2.network.ModemIpScanner
import com.ali.internetdoctor2.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModemOptimizerScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedBrand by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("admin") }
    var password by remember { mutableStateOf("") }
    var ipAddress by remember { mutableStateOf("192.168.1.1") }
    var isConnected by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var isScanningIp by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var macFilteringEnabled by remember { mutableStateOf(false) }
    var connectedDevices by remember { mutableStateOf<List<ConnectedDevice>>(emptyList()) }
    var foundIps by remember { mutableStateOf<List<String>>(emptyList()) }

    val brands = listOf("TP-Link", "D-Link", "Zyxel", "Tenda", "Huawei", "سایر (عمومی)")
    val modemController = remember { ModemController() }
    val modemDetector = remember { ModemDetector() }
    val modemDataStore = remember { ModemDataStore(context) }

    LaunchedEffect(Unit) {
        modemDataStore.getModemConfig().collect { config ->
            if (config != null) {
                selectedBrand = config.brand
                username = config.username
                password = config.password
                ipAddress = config.ipAddress
            }
        }
    }

    val config = remember(selectedBrand, username, password, ipAddress) {
        ModemConfig(brand = selectedBrand, username = username, password = password, ipAddress = ipAddress)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Router, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("بهینه‌ساز مودم", fontWeight = FontWeight.Bold)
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
            // ✅ کارت جدید: پیدا کردن خودکار IP مودم
            AnimatedCard(index = 0) {
                GradientCard(
                    gradient = AppGradients.PurpleGradient,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "🔍 پیدا کردن خودکار IP مودم",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "اگر نمی‌دانید IP مودم چیست، این دکمه را بزنید",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            isScanningIp = true
                            message = "⏳ در حال اسکن شبکه..."
                            scope.launch {
                                try {
                                    val gateway = ModemIpScanner.findGatewayIp()
                                    val candidates = ModemIpScanner.scanModemIps()

                                    val results = mutableListOf<String>()
                                    if (gateway != null) results.add("🌐 Gateway: $gateway")
                                    candidates.forEach { c ->
                                        val brand = if (c.detectedBrand.isNotEmpty() && c.detectedBrand != "نامشخص") " (${c.detectedBrand})" else ""
                                        results.add("✅ ${c.ip}$brand")
                                    }

                                    isScanningIp = false
                                    if (results.isNotEmpty()) {
                                        foundIps = candidates.map { it.ip }
                                        if (gateway != null) ipAddress = gateway
                                        message = "📡 IP های یافت شده:\n" + results.joinToString("\n") +
                                            "\n\n✅ روی یکی بزنید تا انتخاب شود"
                                    } else {
                                        message = "❌ هیچ مودمی در شبکه پیدا نشد!\n\n" +
                                            "💡 مطمئن شوید به وای‌فای مودم متصل هستید"
                                    }
                                } catch (e: Exception) {
                                    isScanningIp = false
                                    message = "❌ خطا: ${e.message}"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.ButtonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = AppColors.Purple
                        ),
                        enabled = !isScanningIp
                    ) {
                        if (isScanningIp) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = AppColors.Purple,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("در حال اسکن...", color = AppColors.Purple, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.Search, null, tint = AppColors.Purple)
                            Spacer(Modifier.width(8.dp))
                            Text("پیدا کردن IP مودم", color = AppColors.Purple, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (foundIps.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "IP های قابل انتخاب:",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        foundIps.forEach { ip ->
                            Button(
                                onClick = { ipAddress = ip },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                shape = AppShapes.ButtonShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (ipAddress == ip)
                                        AppColors.Success else Color.White.copy(alpha = 0.2f),
                                    contentColor = Color.White
                                )
                            ) {
                                Text(ip, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // کارت تشخیص خودکار برند
            AnimatedCard(index = 1) {
                GradientCard(
                    gradient = AppGradients.BlueGradient,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "🏷️ تشخیص خودکار برند",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = ipAddress,
                        onValueChange = { ipAddress = it },
                        label = { Text("IP مودم", color = Color.White.copy(alpha = 0.8f)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                            focusedLabelColor = Color.White,
                            unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
                            cursorColor = Color.White,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            isLoading = true
                            message = "⏳ در حال تشخیص..."
                            scope.launch {
                                try {
                                    val brand = modemDetector.detectBrand(ipAddress)
                                    isLoading = false
                                    if (brand != "Unknown") {
                                        selectedBrand = brand
                                        message = "✅ برند $brand تشخیص داده شد"
                                    } else {
                                        message = "⚠️ برند تشخیص داده نشد - از «سایر (عمومی)» استفاده کنید"
                                    }
                                } catch (e: Exception) {
                                    isLoading = false
                                    message = "❌ خطا: ${e.message}"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.ButtonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = AppColors.PrimaryDark
                        )
                    ) {
                        Icon(Icons.Default.AutoFixHigh, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("تشخیص خودکار برند", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // کارت انتخاب برند
            AnimatedCard(index = 2) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(
                                icon = Icons.Default.Wifi,
                                backgroundColor = AppColors.Primary,
                                iconColor = AppColors.Primary,
                                size = 40.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "📡 برند مودم",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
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
                                    onClick = { selectedBrand = brand },
                                    colors = RadioButtonDefaults.colors(selectedColor = AppColors.Primary)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(brand, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }

            // کارت اطلاعات ورود
            AnimatedCard(index = 3) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(
                                icon = Icons.Default.CheckCircle,
                                backgroundColor = AppColors.Success,
                                iconColor = AppColors.Success,
                                size = 40.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "🔑 اطلاعات ورود",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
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
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        try {
                                            modemDataStore.saveModemConfig(selectedBrand, username, password, ipAddress)
                                            message = "✅ اطلاعات ذخیره شد"
                                        } catch (e: Exception) {
                                            message = "❌ خطا: ${e.message}"
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = AppShapes.ButtonShape
                            ) {
                                Icon(Icons.Default.Save, null)
                                Spacer(Modifier.width(8.dp))
                                Text("ذخیره")
                            }
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        try {
                                            modemDataStore.clearModemConfig()
                                            message = "🗑️ اطلاعات پاک شد"
                                        } catch (e: Exception) {
                                            message = "❌ خطا: ${e.message}"
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = AppShapes.ButtonShape
                            ) {
                                Icon(Icons.Default.Delete, null)
                                Spacer(Modifier.width(8.dp))
                                Text("پاک کردن")
                            }
                        }
                    }
                }
            }

            // دکمه اتصال
            AnimatedCard(index = 4) {
                Button(
                    onClick = {
                        if (selectedBrand.isEmpty()) {
                            message = "⚠️ برند را انتخاب کنید"
                        } else if (password.isEmpty()) {
                            message = "⚠️ رمز عبور را وارد کنید"
                        } else {
                            isLoading = true
                            message = "⏳ در حال اتصال..."
                            scope.launch {
                                try {
                                    val result = withContext(Dispatchers.IO) {
                                        modemController.connect(config)
                                    }
                                    isLoading = false
                                    if (result.isSuccess) {
                                        isConnected = true
                                        message = "✅ ${result.getOrDefault("")}"
                                    } else {
                                        message = "❌ ${result.exceptionOrNull()?.message}"
                                    }
                                } catch (e: Exception) {
                                    isLoading = false
                                    message = "❌ خطا: ${e.message}"
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.Primary,
                        contentColor = Color.White,
                        disabledContainerColor = AppColors.Primary.copy(alpha = 0.5f),
                        disabledContentColor = Color.White.copy(alpha = 0.7f)
                    ),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("در حال اتصال...", color = Color.White, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Default.Router, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (isConnected) "متصل است ✅" else "اتصال به مودم",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // دکمه‌های کنترل
            if (isConnected) {
                AnimatedCard(index = 5) {
                    Button(
                        onClick = {
                            isLoading = true
                            message = "⏳ در حال بهینه‌سازی..."
                            scope.launch {
                                try {
                                    val result = withContext(Dispatchers.IO) {
                                        modemController.optimizeWifi(config)
                                    }
                                    isLoading = false
                                    if (result.isSuccess) {
                                        message = "✅ ${result.getOrDefault("")}"
                                    } else {
                                        message = "❌ ${result.exceptionOrNull()?.message}"
                                    }
                                } catch (e: Exception) {
                                    isLoading = false
                                    message = "❌ خطا: ${e.message}"
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = AppShapes.ButtonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.Success,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.Speed, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("بهینه‌سازی سرعت", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                AnimatedCard(index = 6) {
                    Button(
                        onClick = {
                            if (macFilteringEnabled) {
                                isLoading = true
                                message = "⏳ در حال بازگردانی..."
                                scope.launch {
                                    try {
                                        val result = withContext(Dispatchers.IO) {
                                            modemController.disableMacFiltering(config)
                                        }
                                        isLoading = false
                                        if (result.isSuccess) {
                                            macFilteringEnabled = false
                                            message = "✅ ${result.getOrDefault("")}"
                                        } else {
                                            message = "❌ ${result.exceptionOrNull()?.message}"
                                        }
                                    } catch (e: Exception) {
                                        isLoading = false
                                        message = "❌ خطا: ${e.message}"
                                    }
                                }
                            } else {
                                isLoading = true
                                message = "⏳ در حال دریافت لیست..."
                                scope.launch {
                                    try {
                                        val devicesResult = withContext(Dispatchers.IO) {
                                            modemController.getConnectedDevices(config)
                                        }
                                        if (devicesResult.isSuccess) {
                                            connectedDevices = devicesResult.getOrDefault(emptyList())
                                            val myMac = connectedDevices.firstOrNull()?.macAddress ?: ""
                                            if (myMac.isNotEmpty()) {
                                                message = "⏳ در حال قطع دستگاه‌ها..."
                                                val result = withContext(Dispatchers.IO) {
                                                    modemController.enableMacFiltering(config, myMac)
                                                }
                                                isLoading = false
                                                if (result.isSuccess) {
                                                    macFilteringEnabled = true
                                                    message = "✅ ${result.getOrDefault("")}"
                                                } else {
                                                    message = "❌ ${result.exceptionOrNull()?.message}"
                                                }
                                            } else {
                                                isLoading = false
                                                message = "❌ MAC Address پیدا نشد"
                                            }
                                        } else {
                                            isLoading = false
                                            message = "❌ ${devicesResult.exceptionOrNull()?.message}"
                                        }
                                    } catch (e: Exception) {
                                        isLoading = false
                                        message = "❌ خطا: ${e.message}"
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = AppShapes.ButtonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (macFilteringEnabled) AppColors.Error else AppColors.Purple,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.Block, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (macFilteringEnabled) "بازگردانی اتصال" else "قطع سایر دستگاه‌ها",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (connectedDevices.isNotEmpty()) {
                    AnimatedCard(index = 7) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapes.CardShape,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "📱 دستگاه‌های متصل (${connectedDevices.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(8.dp))
                                connectedDevices.forEach { device ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(device.deviceName, style = MaterialTheme.typography.bodySmall)
                                        Text(device.macAddress, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // پیام
            if (message.isNotEmpty()) {
                AnimatedCard(index = 8) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                message.startsWith("✅") -> MaterialTheme.colorScheme.primaryContainer
                                message.startsWith("⚠️") -> Color(0xFFFFF3CD)
                                message.startsWith("❌") -> MaterialTheme.colorScheme.errorContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                    ) {
                        Text(
                            message,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // راهنمای D-Link 2730U
            AnimatedCard(index = 9) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("💡 راهنمای D-Link DSL-2730U", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("• IP پیش‌فرض: 192.168.1.1 یا 192.168.0.1", style = MaterialTheme.typography.bodySmall)
                        Text("• Username/Password پیش‌فرض: admin/admin", style = MaterialTheme.typography.bodySmall)
                        Text("• اگر رمز عوض شده، پشت مودم را چک کنید", style = MaterialTheme.typography.bodySmall)
                        Text("• برای MAC Filtering: Wireless → Access Control", style = MaterialTheme.typography.bodySmall)
                        Text("• اگر اتصال نشد، از پنل مودم (دکمه پایین) استفاده کنید", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}
