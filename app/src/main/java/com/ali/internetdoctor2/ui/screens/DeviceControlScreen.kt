package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MobileOff
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SignalWifiConnected
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.network.ConnectedDevice
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceControlScreen(viewModel: MainViewModel, navController: NavController) {
    val deviceList by viewModel.deviceList.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val isBlocking by viewModel.isBlocking.collectAsState()
    val myMacAddress by viewModel.myMacAddress.collectAsState()
    val controlMessage by viewModel.controlMessage.collectAsState()
    val modemConfig by viewModel.modemConfig.collectAsState()

    var showBlockDialog by remember { mutableStateOf(false) }
    var showRestoreDialog by remember { mutableStateOf(false) }
    var showLoginDialog by remember { mutableStateOf(false) }
    var inputBrand by remember { mutableStateOf("") }
    var inputUser by remember { mutableStateOf("admin") }
    var inputPass by remember { mutableStateOf("") }
    var inputIp by remember { mutableStateOf("192.168.1.1") }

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
            // ========== هدر توضیحی ==========
            AnimatedCard(index = 0) {
                GradientCard(
                    gradient = AppGradients.ErrorGradient,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.People,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "قطع اینترنت بقیه",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "فقط شما به اینترنت دسترسی داشته باشید",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 12.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "💡 این قابلیت با MAC Filtering روی مودم شما کار می‌کند. " +
                        "برای استفاده، باید رمز مودم را داشته باشید و به همان وای‌فای متصل باشید.",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            // ========== ✅ کارت هشدار VPN ==========
            VpnWarningCard(
                modifier = Modifier.fillMaxWidth(),
                customMessage = "برای قطع اینترنت بقیه، VPN باید خاموش باشد تا بتوانیم به مودم متصل شویم."
            )

            // ========== کارت وضعیت اتصال گوشی ==========
            AnimatedCard(index = 1) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(
                                icon = Icons.Default.SignalWifiConnected,
                                backgroundColor = AppColors.Teal,
                                iconColor = AppColors.Teal,
                                size = 40.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "📱 وضعیت شما",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        StatusRow(
                            "مودم ذخیره‌شده",
                            if (modemConfig != null) "✅ ${modemConfig?.brand} (${modemConfig?.ipAddress})"
                            else "❌ ذخیره نشده"
                        )
                        StatusRow(
                            "MAC گوشی شما",
                            if (myMacAddress.isNotEmpty()) "✅ $myMacAddress"
                            else "⏳ شناسایی نشده"
                        )
                        StatusRow(
                            "حالت فعلی",
                            if (isBlocking) "🔴 اینترنت بقیه قطع است"
                            else "🟢 همه متصل هستند"
                        )
                    }
                }
            }

            // ========== دکمه اسکن دستگاه‌ها ==========
            AnimatedCard(index = 2) {
                Button(
                    onClick = {
                        if (modemConfig == null) {
                            showLoginDialog = true
                        } else {
                            viewModel.scanDevices()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.Primary,
                        contentColor = Color.White
                    ),
                    enabled = !isScanning
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("در حال اسکن...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Default.Search, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("خواندن لیست دستگاه‌های متصل", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // ========== لیست دستگاه‌ها ==========
            if (deviceList.isNotEmpty()) {
                AnimatedCard(index = 3) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconBadge(
                                    icon = Icons.Default.People,
                                    backgroundColor = AppColors.Purple,
                                    iconColor = AppColors.Purple,
                                    size = 40.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    "👥 دستگاه‌های متصل (${deviceList.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            deviceList.forEachIndexed { i, device ->
                                val isMe = myMacAddress.isNotEmpty() &&
                                        device.macAddress.replace(":", "").uppercase() ==
                                        myMacAddress.replace(":", "").uppercase()
                                DeviceRow(device = device, isMe = isMe)
                                if (i < deviceList.size - 1) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ========== دکمه قطع اینترنت بقیه ==========
            if (myMacAddress.isNotEmpty()) {
                AnimatedCard(index = 4) {
                    if (!isBlocking) {
                        Button(
                            onClick = { showBlockDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp),
                            shape = AppShapes.ButtonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppColors.Error,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                Icons.Default.MobileOff,
                                null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "قطع اینترنت همه به جز من",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    } else {
                        Button(
                            onClick = { showRestoreDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp),
                            shape = AppShapes.ButtonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppColors.Success,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "بازگردانی اینترنت همه",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            // ========== پیام نتیجه ==========
            if (controlMessage != null) {
                AnimatedCard(index = 5) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(
                            containerColor = if (controlMessage!!.startsWith("✅"))
                                MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                if (controlMessage!!.startsWith("✅"))
                                    Icons.Default.CheckCircle else Icons.Default.Warning,
                                null,
                                tint = if (controlMessage!!.startsWith("✅"))
                                    AppColors.Success else AppColors.Error
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                controlMessage!!,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { viewModel.clearControlMessage() }) {
                                Icon(Icons.Default.Info, null, tint = AppColors.Primary)
                            }
                        }
                    }
                }
            }

            // ========== اگر MAC پیدا نشد، راهنمایی ==========
            if (myMacAddress.isEmpty() && !isScanning && modemConfig != null) {
                AnimatedCard(index = 6) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFF3CD)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "⚠️ MAC گوشی شما شناسایی نشده",
                                color = Color(0xFF856404),
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "دلیل‌های احتمالی:\n" +
                                "• به وای‌فای مودم متصل نیستید\n" +
                                "• VPN روشن است\n" +
                                "• مودم از روش دیگری لاگین می‌کند\n\n" +
                                "دکمه «خواندن لیست دستگاه‌ها» را دوباره بزنید.",
                                color = Color(0xFF856404),
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            // ========== دکمه تغییر اطلاعات مودم ==========
            AnimatedCard(index = 7) {
                OutlinedButton(
                    onClick = {
                        inputBrand = modemConfig?.brand ?: ""
                        inputUser = modemConfig?.username ?: "admin"
                        inputPass = modemConfig?.password ?: ""
                        inputIp = modemConfig?.ipAddress ?: "192.168.1.1"
                        showLoginDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = AppColors.Primary
                    ),
                    border = BorderStroke(2.dp, AppColors.Primary.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Default.Settings, null, tint = AppColors.Primary)
                    Spacer(Modifier.width(8.dp))
                    Text("تغییر اطلاعات مودم", color = AppColors.Primary, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }

    // ========== دیالوگ تأیید قطع اینترنت ==========
    if (showBlockDialog) {
        AlertDialog(
            onDismissRequest = { showBlockDialog = false },
            icon = {
                Icon(
                    Icons.Default.MobileOff,
                    null,
                    tint = AppColors.Error,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = { Text("قطع اینترنت بقیه؟", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("با این کار:")
                    Spacer(Modifier.height(8.dp))
                    Text("• ${deviceList.size - 1} دستگاه دیگر قطع می‌شوند", fontSize = 13.sp)
                    Text("• فقط شما (${myMacAddress}) متصل می‌مانید", fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "⚠️ اگر از صفحه خارج شوید، تنظیمات اعمال‌شده باقی می‌ماند. " +
                        "برای بازگردانی باید دوباره به این صفحه برگردید.",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showBlockDialog = false
                        viewModel.blockAllOtherDevices()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.Error,
                        contentColor = Color.White
                    )
                ) { Text("بله، قطع کن", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                OutlinedButton(onClick = { showBlockDialog = false }) { Text("انصراف") }
            }
        )
    }

    // ========== دیالوگ تأیید بازگردانی ==========
    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            icon = {
                Icon(
                    Icons.Default.CheckCircle,
                    null,
                    tint = AppColors.Success,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = { Text("بازگردانی اینترنت همه؟", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "MAC Filtering غیرفعال می‌شود و همه دستگاه‌ها " +
                    "دوباره می‌توانند به اینترنت متصل شوند."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRestoreDialog = false
                        viewModel.restoreAllDevices()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.Success,
                        contentColor = Color.White
                    )
                ) { Text("بله، بازگردان", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                OutlinedButton(onClick = { showRestoreDialog = false }) { Text("انصراف") }
            }
        )
    }

    // ========== دیالوگ ورود اطلاعات مودم ==========
    if (showLoginDialog) {
        AlertDialog(
            onDismissRequest = { showLoginDialog = false },
            icon = {
                Icon(
                    Icons.Default.Router,
                    null,
                    tint = AppColors.Primary,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = { Text("اطلاعات مودم", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = inputBrand,
                        onValueChange = { inputBrand = it },
                        label = { Text("برند (TP-Link/D-Link/Zyxel/Tenda)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputUser,
                        onValueChange = { inputUser = it },
                        label = { Text("نام کاربری") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputPass,
                        onValueChange = { inputPass = it },
                        label = { Text("رمز عبور") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputIp,
                        onValueChange = { inputIp = it },
                        label = { Text("IP مودم") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (inputBrand.isNotEmpty() && inputPass.isNotEmpty()) {
                            viewModel.setModemConfig(inputBrand, inputUser, inputPass, inputIp)
                            showLoginDialog = false
                            viewModel.scanDevices()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.Primary,
                        contentColor = Color.White
                    )
                ) { Text("ذخیره و اسکن", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                OutlinedButton(onClick = { showLoginDialog = false }) { Text("انصراف") }
            }
        )
    }
}

// ========== ردیف وضعیت ==========
@Composable
fun StatusRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

// ========== ردیف دستگاه ==========
@Composable
fun DeviceRow(device: ConnectedDevice, isMe: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (isMe) Icons.Default.CheckCircle else Icons.Default.Router,
            null,
            tint = if (isMe) AppColors.Success else AppColors.Purple,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                device.deviceName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                "${device.ipAddress} • ${device.macAddress}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }
        if (isMe) {
            Text(
                "شما",
                color = AppColors.Success,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
