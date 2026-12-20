package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Router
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
import com.ali.internetdoctor2.ui.theme.*

data class ModemGuideStep(
    val title: String,
    val description: String,
    val icon: String
)

data class ModemGuide(
    val brand: String,
    val defaultIp: String,
    val defaultUser: String,
    val defaultPass: String,
    val steps: List<ModemGuideStep>,
    val wifiPath: String,
    val macFilterPath: String
)

object ModemGuides {
    val guides = listOf(
        ModemGuide(
            brand = "TP-Link",
            defaultIp = "192.168.1.1",
            defaultUser = "admin",
            defaultPass = "admin",
            steps = listOf(
                ModemGuideStep("اتصال به مودم", "به WiFi مودم TP-Link متصل شوید", "📶"),
                ModemGuideStep("باز کردن مرورگر", "مرورگر را باز کنید و 192.168.1.1 را وارد کنید", "🌐"),
                ModemGuideStep("ورود", "نام کاربری و رمز عبور را وارد کنید (معمولاً admin/admin)", "🔑"),
                ModemGuideStep("تنظیمات WiFi", "به Wireless → Wireless Settings بروید", "📡"),
                ModemGuideStep("تغییر کانال", "Channel را روی 1, 6 یا 11 بگذارید", "🔧"),
                ModemGuideStep("ذخیره", "Save را بزنید و مودم را ریستارت کنید", "💾")
            ),
            wifiPath = "Wireless → Wireless Settings",
            macFilterPath = "Wireless → MAC Filtering"
        ),
        ModemGuide(
            brand = "D-Link",
            defaultIp = "192.168.1.1",
            defaultUser = "admin",
            defaultPass = "admin",
            steps = listOf(
                ModemGuideStep("اتصال به مودم", "به WiFi مودم D-Link متصل شوید", "📶"),
                ModemGuideStep("باز کردن مرورگر", "192.168.1.1 را در مرورگر باز کنید", "🌐"),
                ModemGuideStep("ورود", "admin / admin (یا رمز پشت مودم)", "🔑"),
                ModemGuideStep("تنظیمات WiFi", "Setup → Wireless Settings", "📡"),
                ModemGuideStep("تغییر کانال", "Channel را تغییر دهید", "🔧"),
                ModemGuideStep("ذخیره", "Apply Settings را بزنید", "💾")
            ),
            wifiPath = "Setup → Wireless Settings",
            macFilterPath = "Advanced → MAC Filter"
        ),
        ModemGuide(
            brand = "Zyxel",
            defaultIp = "192.168.1.1",
            defaultUser = "admin",
            defaultPass = "1234",
            steps = listOf(
                ModemGuideStep("اتصال", "به WiFi مودم Zyxel وصل شوید", "📶"),
                ModemGuideStep("مرورگر", "192.168.1.1 را باز کنید", "🌐"),
                ModemGuideStep("ورود", "admin / 1234", "🔑"),
                ModemGuideStep("WiFi", "Network → Wireless", "📡"),
                ModemGuideStep("کانال", "Channel را تغییر دهید", "🔧"),
                ModemGuideStep("ذخیره", "Apply را بزنید", "💾")
            ),
            wifiPath = "Network → Wireless",
            macFilterPath = "Network → MAC Filter"
        ),
        ModemGuide(
            brand = "Tenda",
            defaultIp = "192.168.0.1",
            defaultUser = "admin",
            defaultPass = "",
            steps = listOf(
                ModemGuideStep("اتصال", "به WiFi Tenda وصل شوید", "📶"),
                ModemGuideStep("مرورگر", "tendawifi.com یا 192.168.0.1", "🌐"),
                ModemGuideStep("ورود", "فقط رمز (معمولاً خالی یا admin)", "🔑"),
                ModemGuideStep("WiFi", "Wireless Settings", "📡"),
                ModemGuideStep("کانال", "Channel را تغییر دهید", "🔧"),
                ModemGuideStep("ذخیره", "OK را بزنید", "💾")
            ),
            wifiPath = "Wireless Settings",
            macFilterPath = "Advanced → MAC Filter"
        ),
        ModemGuide(
            brand = "Huawei",
            defaultIp = "192.168.8.1",
            defaultUser = "admin",
            defaultPass = "admin",
            steps = listOf(
                ModemGuideStep("اتصال", "به WiFi Huawei وصل شوید", "📶"),
                ModemGuideStep("مرورگر", "192.168.8.1 را باز کنید", "🌐"),
                ModemGuideStep("ورود", "admin / admin", "🔑"),
                ModemGuideStep("WiFi", "Settings → WLAN", "📡"),
                ModemGuideStep("کانال", "Channel را تغییر دهید", "🔧"),
                ModemGuideStep("ذخیره", "Save را بزنید", "💾")
            ),
            wifiPath = "Settings → WLAN",
            macFilterPath = "Security → MAC Filter"
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModemGuideScreen(navController: NavController) {
    var selectedBrand by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Help, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("راهنمای مودم", fontWeight = FontWeight.Bold)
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
            // هدر
            AnimatedCard(index = 0) {
                GradientCard(
                    gradient = AppGradients.BlueGradient,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "📖 راهنمای ورود به پنل مودم",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "برند مودم خود را انتخاب کنید تا راهنمای گام‌به‌گام ببینید",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                }
            }

            if (selectedBrand == null) {
                // لیست برندها
                ModemGuides.guides.forEachIndexed { index, guide ->
                    AnimatedCard(index = index + 1) {
                        Surface(
                            onClick = { selectedBrand = guide.brand },
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapes.CardShape,
                            shadowElevation = 4.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(AppGradients.BlueGradient)
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Router,
                                    null,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        guide.brand,
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "IP: ${guide.defaultIp}",
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 12.sp
                                    )
                                }
                                Text("←", color = Color.White, fontSize = 20.sp)
                            }
                        }
                    }
                }
            } else {
                // نمایش راهنمای برند انتخابی
                val guide = ModemGuides.guides.first { it.brand == selectedBrand }

                AnimatedCard(index = 1) {
                    GradientCard(
                        gradient = AppGradients.SuccessGradient,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Router, null, tint = Color.White, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("مودم ${guide.brand}", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text("IP: ${guide.defaultIp}", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        GuideInfoRow("نام کاربری پیش‌فرض", guide.defaultUser)
                        GuideInfoRow("رمز عبور پیش‌فرض", guide.defaultPass.ifEmpty { "(خالی)" })
                        GuideInfoRow("مسیر WiFi", guide.wifiPath)
                        GuideInfoRow("مسیر MAC Filter", guide.macFilterPath)
                    }
                }

                // مراحل
                Text("📝 مراحل ورود به پنل مودم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                guide.steps.forEachIndexed { index, step ->
                    AnimatedCard(index = index + 2) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapes.CardShape,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(AppColors.Primary, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${index + 1}",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${step.icon} ${step.title}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(step.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                // دکمه بازگشت
                Button(
                    onClick = { selectedBrand = null },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = AppShapes.ButtonShape
                ) {
                    Icon(Icons.Default.ArrowBack, null)
                    Spacer(Modifier.width(8.dp))
                    Text("بازگشت به لیست برندها")
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun GuideInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

private val CircleShape = androidx.compose.foundation.shape.CircleShape
