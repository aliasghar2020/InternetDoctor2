package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.NetworkCell
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.data.IspComparison
import com.ali.internetdoctor2.data.IspRank
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IspComparisonScreen(viewModel: MainViewModel, navController: NavController) {
    val diagnosisResult by viewModel.diagnosisResult.collectAsState()
    val mobileInfo = remember { viewModel.getMobileNetworkInfo() }
    val userIsp = mobileInfo?.operatorName?.let { IspComparison.findUserIsp(it) }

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
                        "📊 مقایسه با ISP های ایرانی",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "سرعت اینترنت شما را با میانگین ISP های ایرانی مقایسه می‌کنیم",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                }
            }

            // کارت ISP کاربر
            if (userIsp != null && diagnosisResult?.quality != null) {
                val quality = diagnosisResult!!.quality!!
                val rank = IspComparison.calculateUserRank(
                    quality.downloadSpeedMbps,
                    quality.pingMs,
                    userIsp
                )

                AnimatedCard(index = 1) {
                    GradientCard(
                        gradient = AppGradients.SuccessGradient,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.NetworkCell,
                                null,
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "ISP شما: ${userIsp.name}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "رتبه شما: ${rank.emoji} ${rank.displayName}",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 13.sp
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ComparisonStat("دانلود شما", "${String.format("%.1f", quality.downloadSpeedMbps)} Mbps", Color.White)
                            ComparisonStat("میانگین ISP", "${userIsp.avgDownload} Mbps", Color.White.copy(alpha = 0.8f))
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ComparisonStat("پینگ شما", "${quality.pingMs}ms", Color.White)
                            ComparisonStat("میانگین ISP", "${userIsp.avgPing}ms", Color.White.copy(alpha = 0.8f))
                        }
                    }
                }
            } else if (diagnosisResult?.quality == null) {
                AnimatedCard(index = 1) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "⚠️ ابتدا تست سرعت انجام دهید",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "لطفاً از صفحه اصلی، دکمه «شروع تشخیص خط و مودم» را بزنید تا تست سرعت انجام شود.\n\n" +
                                "💡 نکته: برای شناسایی ISP، باید به اینترنت موبایل متصل باشید (نه WiFi).",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            } else {
                AnimatedCard(index = 1) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "⚠️ ISP شناسایی نشد",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "اپراتور شما شناسایی نشد. لطفاً مطمئن شوید به اینترنت موبایل متصل هستید (نه WiFi).\n\n" +
                                "💡 اگر به WiFi متصل هستید، این صفحه فقط لیست ISP ها را نشان می‌دهد.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            // لیست ISP ها
            AnimatedCard(index = 2) {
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
                                icon = Icons.Default.Speed,
                                backgroundColor = AppColors.Primary,
                                iconColor = AppColors.Primary,
                                size = 40.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "📶 میانگین سرعت ISP های ایرانی",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(16.dp))

                        IspComparison.iranIsps.forEachIndexed { index, isp ->
                            IspRow(
                                isp = isp,
                                isUserIsp = userIsp?.name == isp.name,
                                userDownload = diagnosisResult?.quality?.downloadSpeedMbps
                            )
                            if (index < IspComparison.iranIsps.size - 1) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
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

@Composable
fun ComparisonStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            color = color,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            label,
            color = color.copy(alpha = 0.8f),
            fontSize = 11.sp
        )
    }
}

@Composable
fun IspRow(isp: IspComparison.IspStats, isUserIsp: Boolean, userDownload: Double?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                if (isUserIsp) "👉 ${isp.name}" else isp.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isUserIsp) FontWeight.Bold else FontWeight.Normal,
                color = if (isUserIsp) AppColors.Primary else MaterialTheme.colorScheme.onSurface
            )
            Text(
                "${isp.coverage} • پینگ: ${isp.avgPing}ms",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "${isp.avgDownload} Mbps",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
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
