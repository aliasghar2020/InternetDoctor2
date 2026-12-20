package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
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
import com.ali.internetdoctor2.network.WifiChannelScanner
import com.ali.internetdoctor2.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WifiScannerScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var analysis by remember { mutableStateOf<com.ali.internetdoctor2.network.ChannelAnalysis?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoading = true
        analysis = WifiChannelScanner.analyzeChannels(context)
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Wifi, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("اسکن کانال WiFi", fontWeight = FontWeight.Bold)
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
                            analysis = WifiChannelScanner.analyzeChannels(context)
                            isLoading = false
                        }
                    }) {
                        Icon(Icons.Default.Refresh, "بروزرسانی")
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
                GradientCard(gradient = AppGradients.PurpleGradient, modifier = Modifier.fillMaxWidth()) {
                    Text("📶 اسکن کانال‌های WiFi", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("بهترین کانال WiFi را برای مودم خود پیدا کنید", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(16.dp))
                        Text("در حال اسکن شبکه‌های WiFi...")
                    }
                }
            }

            analysis?.let { a ->
                AnimatedCard(index = 1) {
                    GradientCard(
                        gradient = AppGradients.SuccessGradient,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("✅ پیشنهاد", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text(a.recommendation, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("کانال فعلی", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                                Text("${a.currentChannel}", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("بهترین کانال", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                                Text("${a.bestChannel}", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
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
                            Text("📊 کانال‌های شلوغ (اجتناب کنید)", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            if (a.crowdedChannels.isEmpty()) {
                                Text("✅ هیچ کانال شلوغی یافت نشد")
                            } else {
                                a.crowdedChannels.forEach { ch ->
                                    Text("• کانال $ch", color = MaterialTheme.colorScheme.error)
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text("✅ کانال‌های آزاد", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            if (a.freeChannels.isEmpty()) {
                                Text("⚠️ همه کانال‌ها شلوغ هستند")
                            } else {
                                a.freeChannels.forEach { ch ->
                                    Text("• کانال $ch", color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}
