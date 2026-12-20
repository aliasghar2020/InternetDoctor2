package com.ali.internetdoctor2.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MobileOff
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.network.IpInfoManager
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel, navController: NavController) {
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    val isAutoTestEnabled by viewModel.isAutoTestEnabled.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(AppGradients.BlueGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Shield, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Text("دکتر اینترنت", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                actions = {
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(Icons.Default.Settings, "تنظیمات", tint = AppColors.Primary)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ========== هدر گرادیانی ==========
            AnimatedCard(index = 0) {
                GradientCard(
                    gradient = AppGradients.HeroGradient,
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 12.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("🔍 آنالیز هوشمند", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                            Text("تشخیص مشکلات شبکه", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Text("پینگ، سرعت، DNS و NAT", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                        }
                        Box(
                            modifier = Modifier.size(80.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            val infiniteTransition = rememberInfiniteTransition(label = "icon")
                            val rotation by infiniteTransition.animateFloat(
                                initialValue = 0f, targetValue = 360f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(3000, easing = LinearEasing),
                                    repeatMode = RepeatMode.Restart
                                ),
                                label = "rotation"
                            )
                            val pulse by infiniteTransition.animateFloat(
                                initialValue = 0.9f, targetValue = 1.1f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(1200, easing = FastOutSlowInEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "pulse"
                            )
                            Icon(
                                Icons.Default.Build,
                                null,
                                tint = Color.White,
                                modifier = Modifier
                                    .size(48.dp)
                                    .scale(pulse)
                                    .rotate(if (isAnalyzing) rotation else 0f)
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = {
                            viewModel.diagnoseNetwork()
                            navController.navigate("result")
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = AppShapes.ButtonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = AppColors.PrimaryDark
                        ),
                        enabled = !isAnalyzing
                    ) {
                        if (isAnalyzing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = AppColors.Primary,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("در حال آنالیز...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.Speed, null, tint = AppColors.Primary)
                            Spacer(Modifier.width(8.dp))
                            Text("شروع تشخیص خط و مودم", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // ========== کارت IP عمومی ==========
            AnimatedCard(index = 1) {
                IpInfoCard(viewModel = viewModel, navController = navController)
            }

            // ========== هشدار VPN ==========
            VpnWarningCard(
                modifier = Modifier.fillMaxWidth(),
                customMessage = "VPN نتایج تست سرعت را خراب می‌کند و دسترسی به مودم را مسدود می‌کند."
            )

            // ========== تست خودکار ==========
            if (isAutoTestEnabled) {
                AnimatedCard(index = 2) {
                    GradientCard(gradient = AppGradients.SuccessGradient, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Schedule, null, tint = Color.White, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("⏰ تست خودکار فعال است", color = Color.White, fontWeight = FontWeight.Bold)
                                Text(
                                    "هر ${viewModel.autoTestInterval.value} دقیقه تست انجام می‌شود",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // ========== قطع اینترنت بقیه ==========
            AnimatedCard(index = 3) {
                Surface(
                    onClick = { navController.navigate("device_control") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, AppShapes.CardShape),
                    shape = AppShapes.CardShape,
                    color = Color.Transparent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AppGradients.ErrorGradient)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.MobileOff, null, tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("قطع اینترنت بقیه", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(
                                "فقط شما به اینترنت دسترسی داشته باشید",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 12.sp
                            )
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = Color.White)
                    }
                }
            }

            // ========== دسترسی سریع - ردیف ۱ ==========
            AnimatedCard(index = 4) {
                Text("⚡ دسترسی سریع", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        icon = Icons.Default.SportsEsports,
                        title = "حالت گیمر",
                        subtitle = "پینگ بازی",
                        gradient = AppGradients.PurpleGradient,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("gamer") }
                    )
                    QuickActionCard(
                        icon = Icons.Default.Info,
                        title = "تست پیشرفته",
                        subtitle = "ISP و DNS",
                        gradient = AppGradients.TealGradient,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("advanced") }
                    )
                }
            }

            // ========== دسترسی سریع - ردیف ۲ ==========
            AnimatedCard(index = 5) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        icon = Icons.Default.Settings,
                        title = "بهینه‌ساز",
                        subtitle = "تنظیمات مودم",
                        gradient = AppGradients.BlueGradient,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("modem_optimizer") }
                    )
                    QuickActionCard(
                        icon = Icons.Default.ShowChart,
                        title = "نمودار",
                        subtitle = "روند کیفیت",
                        gradient = AppGradients.SuccessGradient,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("chart") }
                    )
                }
            }

            // ========== دسترسی سریع - ردیف ۳ ==========
            AnimatedCard(index = 6) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        icon = Icons.Default.History,
                        title = "تاریخچه",
                        subtitle = "تست‌های قبلی",
                        gradient = AppGradients.WarningGradient,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("history") }
                    )
                    QuickActionCard(
                        icon = Icons.Default.LocationOn,
                        title = "سرورها",
                        subtitle = "انتخاب تست",
                        gradient = AppGradients.PinkGradient,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("server_map") }
                    )
                }
            }

            // ========== دسترسی سریع - ردیف ۴ ==========
            AnimatedCard(index = 7) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        icon = Icons.Default.CompareArrows,
                        title = "مقایسه ISP",
                        subtitle = "مقایسه با دیگران",
                        gradient = AppGradients.PurpleGradient,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("isp_comparison") }
                    )
                    QuickActionCard(
                        icon = Icons.Default.Map,
                        title = "نقشه کیفیت",
                        subtitle = "موقعیت تست‌ها",
                        gradient = AppGradients.TealGradient,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("quality_map") }
                    )
                }
            }

            // ========== دسترسی سریع - ردیف ۵ ==========
            AnimatedCard(index = 8) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        icon = Icons.Default.Shield,
                        title = "تست امنیت",
                        subtitle = "بررسی امنیت شبکه",
                        gradient = AppGradients.ErrorGradient,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("security_test") }
                    )
                    QuickActionCard(
                        icon = Icons.Default.Star,
                        title = "نسخه Pro",
                        subtitle = "ویژگی‌های پیشرفته",
                        gradient = AppGradients.WarningGradient,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("pro_features") }
                    )
                }
            }

            // ========== ✅ قابلیت‌های جدید - ردیف ۶ ==========
            AnimatedCard(index = 9) {
                Text("🆕 قابلیت‌های جدید", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        icon = Icons.Default.Dns,
                        title = "تغییر DNS",
                        subtitle = "سرعت و امنیت",
                        gradient = AppGradients.TealGradient,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("dns_changer") }
                    )
                    QuickActionCard(
                        icon = Icons.Default.Wifi,
                        title = "اسکن کانال",
                        subtitle = "بهترین کانال WiFi",
                        gradient = AppGradients.PurpleGradient,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("wifi_scanner") }
                    )
                }
            }

            // ========== قابلیت‌های جدید - ردیف ۷ ==========
            AnimatedCard(index = 10) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        icon = Icons.Default.HelpOutline,
                        title = "راهنمای مودم",
                        subtitle = "گام‌به‌گام",
                        gradient = AppGradients.BlueGradient,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("modem_guide") }
                    )
                    QuickActionCard(
                        icon = Icons.Default.Phone,
                        title = "تماس ISP",
                        subtitle = "شماره پشتیبانی",
                        gradient = AppGradients.SuccessGradient,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("isp_contacts") }
                    )
                }
            }

            // ========== مقایسه قبل و بعد ==========
            AnimatedCard(index = 11) {
                Surface(
                    onClick = { navController.navigate("before_after") },
                    modifier = Modifier.fillMaxWidth().shadow(8.dp, AppShapes.CardShape),
                    shape = AppShapes.CardShape,
                    color = Color.Transparent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AppGradients.WarningGradient)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CompareArrows, null, tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("مقایسه قبل و بعد", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("تأثیر تغییرات را ببینید", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = Color.White)
                    }
                }
            }

            // ========== پنل مودم ==========
            AnimatedCard(index = 12) {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { navController.navigate("modem_list") },
                    shape = AppShapes.CardShape,
                    border = BorderStroke(2.dp, AppColors.Primary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconBadge(
                            icon = Icons.Default.Language,
                            backgroundColor = AppColors.Primary,
                            iconColor = AppColors.Primary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("پنل مودم", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(
                                "دسترسی سریع به تنظیمات مودم",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // ========== راهنما ==========
            AnimatedCard(index = 13) {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { navController.navigate("guide") },
                    shape = AppShapes.CardShape
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconBadge(
                            icon = Icons.Default.HelpOutline,
                            backgroundColor = AppColors.Warning,
                            iconColor = AppColors.Warning
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("راهنمای برنامه", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(
                                "آموزش مفاهیم شبکه",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

// ========== کارت IP عمومی ==========
@Composable
fun IpInfoCard(viewModel: MainViewModel, navController: NavController) {
    val context = LocalContext.current
    val ipInfoManager = remember { IpInfoManager(context) }
    var ipInfo by remember { mutableStateOf(ipInfoManager.getCachedIpInfo()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (ipInfo == null) {
            scope.launch {
                try {
                    ipInfo = ipInfoManager.getIpInfo()
                } catch (e: Exception) { }
            }
        }
    }

    Surface(
        onClick = { navController.navigate("ip_info") },
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, AppShapes.CardShape),
        shape = AppShapes.CardShape,
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppGradients.TealGradient)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Public, null, tint = Color.White, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("🌐 IP من", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    ipInfo?.ip ?: "در حال دریافت...",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                if (ipInfo?.isp != null && ipInfo!!.isp != "نامشخص") {
                    Text(
                        "${ipInfo!!.isp} • ${ipInfo!!.city}",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp
                    )
                }
            }
            IconButton(
                onClick = {
                    ipInfo?.let { info ->
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("IP", info.ip)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "✅ IP کپی شد: ${info.ip}", Toast.LENGTH_SHORT).show()
                    }
                }
            ) {
                Icon(
                    Icons.Default.ContentCopy,
                    null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Icon(Icons.Default.ChevronRight, null, tint = Color.White)
        }
    }
}

// ========== کارت دسترسی سریع ==========
@Composable
fun QuickActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    gradient: Brush,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.shadow(6.dp, AppShapes.CardShape),
        shape = AppShapes.CardShape,
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient)
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
        }
    }
}
