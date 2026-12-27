package com.ali.internetdoctor2.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.ui.theme.*

data class ModemInfo(
    val brand: String,
    val url: String,
    val defaultUser: String,
    val defaultPass: String,
    val icon: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModemListScreen(navController: NavController) {
    // ✅ ✅ ✅ همه از IP استفاده می‌کنند (نه دامنه)
    val modems = listOf(
        ModemInfo("TP-Link", "http://192.168.1.1", "admin", "admin", "🔵"),
        ModemInfo("D-Link", "http://192.168.1.1", "admin", "admin", "🟢"),
        ModemInfo("Zyxel", "http://192.168.1.1", "admin", "1234", "🟡"),
        ModemInfo("Tenda", "http://192.168.1.1", "admin", "admin", "🔴"),
        ModemInfo("Huawei", "http://192.168.1.1", "admin", "admin", "🟣"),
        ModemInfo("IRANCELL", "http://192.168.1.1", "admin", "admin", "⚪"),
        ModemInfo("پیش‌فرض", "http://192.168.1.1", "admin", "admin", "📡")
    )

    var showCustomDialog by remember { mutableStateOf(false) }
    var customIp by remember { mutableStateOf("192.168.1.1") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Router, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("پنل مودم", fontWeight = FontWeight.Bold)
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnimatedCard(index = 0) {
                GradientCard(
                    gradient = AppGradients.BlueGradient,
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 12.dp
                ) {
                    Text("🌐 پنل مودم", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("برند مودم خود را انتخاب کنید", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                }
            }

            // ✅ ✅ ✅ راهنمای بالا
            AnimatedCard(index = 1) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("💡 نکته مهم", fontWeight = FontWeight.Bold, color = Color(0xFF856404), fontSize = 14.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("• باید به WiFi مودم وصل باشید", fontSize = 12.sp, color = Color(0xFF856404))
                        Text("• VPN را خاموش کنید", fontSize = 12.sp, color = Color(0xFF856404))
                        Text("• اگر IP کار نکرد، از دکمه «IP دلخواه» استفاده کنید", fontSize = 12.sp, color = Color(0xFF856404))
                    }
                }
            }

            // ✅ ✅ ✅ دکمه IP دلخواه
            AnimatedCard(index = 2) {
                Button(
                    onClick = { showCustomDialog = true },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Purple, contentColor = Color.White)
                ) {
                    Icon(Icons.Default.Search, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("IP دلخواه مودم", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Text("📋 لیست برندها", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            modems.forEachIndexed { index, modem ->
                AnimatedCard(index = index + 3) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(modem.icon, fontSize = 32.sp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(modem.brand, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(modem.url, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("👤 ${modem.defaultUser}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("🔑 ${modem.defaultPass}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    val encoded = android.net.Uri.encode(modem.url)
                                    navController.navigate("modem_panel/$encoded")
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = AppShapes.ButtonShape,
                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary, contentColor = Color.White)
                            ) {
                                Icon(Icons.Default.OpenInBrowser, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("باز کردن پنل ${modem.brand}", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }

    if (showCustomDialog) {
        AlertDialog(
            onDismissRequest = { showCustomDialog = false },
            icon = { Icon(Icons.Default.Search, null, tint = AppColors.Purple, modifier = Modifier.size(40.dp)) },
            title = { Text("IP مودم خود را وارد کنید", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = customIp,
                        onValueChange = { customIp = it },
                        label = { Text("مثال: 192.168.1.1") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("IP های رایج:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("192.168.1.1", "192.168.0.1", "192.168.100.1").forEach { ip ->
                            SuggestionChip(
                                onClick = { customIp = ip },
                                label = { Text(ip, fontSize = 10.sp) }
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "💡 برای پیدا کردن IP مودم:\n" +
                        "• پشت مودم را چک کنید\n" +
                        "• یا تنظیمات WiFi → جزئیات → Gateway",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val url = if (customIp.contains("http")) customIp else "http://$customIp"
                        val encoded = android.net.Uri.encode(url)
                        showCustomDialog = false
                        navController.navigate("modem_panel/$encoded")
                    },
                    shape = AppShapes.ButtonShape
                ) { Text("باز کردن") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDialog = false }) { Text("انصراف") }
            }
        )
    }
}
