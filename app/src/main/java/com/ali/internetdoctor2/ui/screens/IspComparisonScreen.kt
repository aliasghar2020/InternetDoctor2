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
import com.ali.internetdoctor2.data.ConnectionType
import com.ali.internetdoctor2.data.IspComparison
import com.ali.internetdoctor2.network.NetworkInfoProvider
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IspComparisonScreen(viewModel: MainViewModel, navController: NavController) {
    val context = LocalContext.current
    val diagnosisResult by viewModel.diagnosisResult.collectAsState()
    val ispInfo by viewModel.ispInfo.collectAsState()
    val scope = rememberCoroutineScope()

    // ✅ ✅ ✅ تشخیص نوع اتصال
    val networkInfoProvider = remember { NetworkInfoProvider(context) }
    val connectionType = remember { networkInfoProvider.getConnectionType() }
    val mobileInfo = remember { networkInfoProvider.getMobileNetworkInfo() }

    // ✅ ✅ ✅ پیدا کردن ISP: اول از موبایل، بعد از ISPInfo (WiFi)
    var userIsp by remember { mutableStateOf<IspComparison.IspStats?>(null) }

    LaunchedEffect(connectionType, mobileInfo, ispInfo) {
        userIsp = when {
            // روش ۱: از اپراتور موبایل
            mobileInfo?.operatorName != null ->
                IspComparison.findUserIsp(mobileInfo!!.operatorName)
            // روش ۲: از ISPInfo (برای WiFi - نام ISP را از ipinfo.io می‌خوانیم)
            ispInfo?.isp != null -> {
                val ispName = ispInfo!!.isp
                when {
                    ispName.contains("mci", ignoreCase = true) || ispName.contains("hamrah", ignoreCase = true) ->
                        IspComparison.findUserIsp("MCI")
                    ispName.contains("irancell", ignoreCase = true) ->
                        IspComparison.findUserIsp("Irancell")
                    ispName.contains("rightel", ignoreCase = true) ->
                        IspComparison.findUserIsp("Rightel")
                    ispName.contains("shatel", ignoreCase = true) ->
                        IspComparison.findUserIsp("Shatel")
                    ispName.contains("asiatech", ignoreCase = true) ->
                        IspComparison.findUserIsp("Asiatek")
                    ispName.contains("pars", ignoreCase = true) ->
                        IspComparison.findUserIsp("Pars Online")
                    ispName.contains("hiweb", ignoreCase = true) ->
                        IspComparison.findUserIsp("HiWeb")
                    ispName.contains("mobin", ignoreCase = true) ->
                        IspComparison.findUserIsp("Mobinnet")
                    else -> null
                }
            }
            else -> null
        }
    }

    // ✅ اگر ISPInfo خالی است، بگیر
    LaunchedEffect(Unit) {
        if (ispInfo == null) {
            scope.launch { viewModel.runAdvancedTests() }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CompareArrows, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("مقایسه ISP", fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        scope.launch { viewModel.runAdvancedTests() }
                    }) {
                        Icon(Icons.Default.Refresh, "بروزرسانی", tint = AppColors.Primary)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedCard(index = 0) {
                GradientCard(gradient = AppGradients.BlueGradient, modifier = Modifier.fillMaxWidth()) {
                    Text("📊 مقایسه با ISP های ایرانی", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("سرعت اینترنت شما را با میانگین ISP های ایرانی مقایسه می‌کنیم", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                }
            }

            // ✅ ✅ ✅ اگر ISP شناسایی شد
            if (userIsp != null && diagnosisResult?.quality != null) {
                val quality = diagnosisResult!!.quality!!
                val rank = IspComparison.calculateUserRank(quality.downloadSpeedMbps, quality.pingMs, userIsp!!)
                AnimatedCard(index = 1) {
                    GradientCard(gradient = AppGradients.SuccessGradient, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NetworkCell, null, tint = Color.White, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("ISP شما: ${userIsp!!.name}", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("رتبه شما: ${rank.emoji} ${rank.displayName}", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            ComparisonStat("دانلود شما", "${String.format("%.1f", quality.downloadSpeedMbps)} Mbps", Color.White)
                            ComparisonStat("میانگین", "${userIsp!!.avgDownload} Mbps", Color.White.copy(alpha = 0.8f))
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            ComparisonStat("پینگ شما", "${quality.pingMs}ms", Color.White)
                            ComparisonStat("میانگین", "${userIsp!!.avgPing}ms", Color.White.copy(alpha = 0.8f))
                        }
                    }
                }
            } else if (diagnosisResult?.quality == null) {
                AnimatedCard(index = 1) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("⚠️ ابتدا تست سرعت انجام دهید", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.height(8.dp))
                            Text("از صفحه اصلی، دکمه «شروع تشخیص خط و مودم» را بزنید.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            } else {
                // ✅ ✅ ✅ ISP شناسایی نشد - توضیح بهتر
                AnimatedCard(index = 1) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("📡 ISP شما شناسایی نشد", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF856404))
                            Spacer(Modifier.height(8.dp))
                            Text(
                                when {
                                    connectionType == ConnectionType.WIFI ->
                                        "شما به WiFi متصل هستید.\n\n" +
                                        "💡 برای شناسایی ISP:\n" +
                                        "• ISP خود را از فاکتور یا پنل کاربری بدانید\n" +
                                        "• یا به اینترنت موبایل متصل شوید\n\n" +
                                        "در زیر لیست ISP های ایرانی نمایش داده شده."
                                    else ->
                                        "اپراتور موبایل شناسایی نشد.\n\n" +
                                        "💡 مطمئن شوید:\n" +
                                        "• سیم‌کارت فعال است\n" +
                                        "• دسترسی Phone State داده شده\n" +
                                        "• به اینترنت موبایل متصل هستید"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF856404)
                            )
                            Spacer(Modifier.height(8.dp))
                            if (ispInfo != null && ispInfo!!.isp.isNotEmpty()) {
                                Text("📶 ISP تشخیص داده‌شده: ${ispInfo!!.isp}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF856404), fontWeight = FontWeight.Bold)
                            }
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
                            IconBadge(icon = Icons.Default.Speed, backgroundColor = AppColors.Primary, iconColor = AppColors.Primary, size = 40.dp)
                            Spacer(Modifier.width(12.dp))
                            Text("📶 میانگین سرعت ISP های ایرانی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(16.dp))
                        IspComparison.iranIsps.forEachIndexed { index, isp ->
                            IspRow(isp = isp, isUserIsp = userIsp?.name == isp.name, userDownload = diagnosisResult?.quality?.downloadSpeedMbps)
                            if (index < IspComparison.iranIsps.size - 1) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun ComparisonStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(label, color = color.copy(alpha = 0.8f), fontSize = 11.sp)
    }
}

@Composable
fun IspRow(isp: IspComparison.IspStats, isUserIsp: Boolean, userDownload: Double?) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                if (isUserIsp) "👉 ${isp.name}" else isp.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isUserIsp) FontWeight.Bold else FontWeight.Normal,
                color = if (isUserIsp) AppColors.Primary else MaterialTheme.colorScheme.onSurface
            )
            Text("${isp.coverage} • پینگ: ${isp.avgPing}ms", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("${isp.avgDownload} Mbps", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            if (isUserIsp && userDownload != null) {
                val ratio = userDownload / isp.avgDownload
                Text(
                    if (ratio >= 1.2) "✅ +${String.format("%.0f", (ratio - 1) * 100)}%"
                    else if (ratio >= 0.8) "😐 ${String.format("%.0f", ratio * 100)}%"
                    else "❌ -${String.format("%.0f", (1 - ratio) * 100)}%",
                    fontSize = 11.sp,
                    color = if (ratio >= 1) AppColors.Success else AppColors.Error
                )
            }
        }
    }
}
