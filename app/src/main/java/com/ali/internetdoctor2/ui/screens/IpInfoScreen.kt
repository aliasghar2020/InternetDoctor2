package com.ali.internetdoctor2.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import com.ali.internetdoctor2.network.IpInfo
import com.ali.internetdoctor2.network.IpInfoManager
import com.ali.internetdoctor2.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IpInfoScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ipInfoManager = remember { IpInfoManager(context) }

    var ipInfo by remember { mutableStateOf<IpInfo?>(ipInfoManager.getCachedIpInfo()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (ipInfo == null) {
            isLoading = true
            try {
                ipInfo = ipInfoManager.getIpInfo()
            } catch (e: Exception) {
                errorMessage = "❌ خطا در دریافت IP: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Public, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("IP من", fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            isLoading = true
                            errorMessage = null
                            try {
                                ipInfo = ipInfoManager.getIpInfo()
                                Toast.makeText(context, "✅ IP به‌روز شد", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                errorMessage = "❌ خطا: ${e.message}"
                            } finally {
                                isLoading = false
                            }
                        }
                    }) {
                        Icon(Icons.Default.Refresh, "بروزرسانی", tint = AppColors.Primary)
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
                    gradient = AppGradients.BlueGradient,
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 12.dp  // ✅ ✅ ✅ اصلاح شد
                ) {
                    Text(
                        "🌐 اطلاعات IP شما",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "IP عمومی اینترنت شما و اطلاعات مرتبط",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = AppColors.Primary)
                        Spacer(Modifier.height(16.dp))
                        Text("در حال دریافت IP...")
                    }
                }
            }

            errorMessage?.let { error ->
                AnimatedCard(index = 1) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Text(error, modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            ipInfo?.let { info ->
                val ipType = if (info.ip.contains(":")) "IPv6" else "IPv4"
                AnimatedCard(index = 1) {
                    GradientCard(
                        gradient = if (ipType == "IPv6") AppGradients.PurpleGradient else AppGradients.SuccessGradient,
                        modifier = Modifier.fillMaxWidth(),
                        elevation = 12.dp  // ✅ ✅ ✅ اصلاح شد
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "IP عمومی شما ($ipType)",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 13.sp
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    info.ip,
                                    color = Color.White,
                                    fontSize = if (ipType == "IPv6") 16.sp else 28.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("IP", info.ip)
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "✅ IP کپی شد", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Icon(Icons.Default.ContentCopy, null, tint = Color.White, modifier = Modifier.size(32.dp))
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
                                IconBadge(
                                    icon = Icons.Default.NetworkCell,
                                    backgroundColor = AppColors.Primary,
                                    iconColor = AppColors.Primary,
                                    size = 40.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    "📡 اطلاعات ISP",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            InfoRow("اپراتور", info.isp)
                            InfoRow("سازمان", info.org)
                            InfoRow("شهر", info.city)
                            InfoRow("کشور", info.country)
                        }
                    }
                }

                if (info.latitude != 0.0 && info.longitude != 0.0) {
                    AnimatedCard(index = 3) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapes.CardShape,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconBadge(
                                        icon = Icons.Default.LocationOn,
                                        backgroundColor = AppColors.Error,
                                        iconColor = AppColors.Error,
                                        size = 40.dp
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        "📍 مختصات جغرافیایی",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.height(16.dp))
                                InfoRow("عرض جغرافیایی", String.format("%.4f", info.latitude))
                                InfoRow("طول جغرافیایی", String.format("%.4f", info.longitude))
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        val uri = android.net.Uri.parse("geo:${info.latitude},${info.longitude}")
                                        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, uri)
                                        context.startActivity(intent)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = AppShapes.ButtonShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Error, contentColor = Color.White)
                                ) {
                                    Icon(Icons.Default.Map, null, tint = Color.White)
                                    Spacer(Modifier.width(8.dp))
                                    Text("نمایش روی نقشه", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                AnimatedCard(index = 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    isLoading = true
                                    try {
                                        ipInfo = ipInfoManager.getIpInfo()
                                        Toast.makeText(context, "✅ IP به‌روز شد", Toast.LENGTH_SHORT).show()
                                    } catch (e: Exception) {
                                        errorMessage = "❌ خطا: ${e.message}"
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = AppShapes.ButtonShape,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.Primary)
                        ) {
                            Icon(Icons.Default.Refresh, null, tint = AppColors.Primary)
                            Spacer(Modifier.width(8.dp))
                            Text("بروزرسانی", color = AppColors.Primary, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val shareText = "🌐 IP من: ${info.ip}\n📡 ISP: ${info.isp}\n📍 ${info.city}, ${info.country}"
                                val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(android.content.Intent.createChooser(intent, "اشتراک‌گذاری IP"))
                            },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = AppShapes.ButtonShape,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.Primary)
                        ) {
                            Icon(Icons.Default.Share, null, tint = AppColors.Primary)
                            Spacer(Modifier.width(8.dp))
                            Text("اشتراک‌گذاری", color = AppColors.Primary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}
