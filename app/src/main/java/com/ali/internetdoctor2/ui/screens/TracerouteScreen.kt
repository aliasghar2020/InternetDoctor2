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
import com.ali.internetdoctor2.network.Traceroute
import com.ali.internetdoctor2.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TracerouteScreen(navController: NavController) {
    val scope = rememberCoroutineScope()
    var targetHost by remember { mutableStateOf("google.com") }
    var isTracing by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<com.ali.internetdoctor2.network.TracerouteResult?>(null) }
    val traceroute = remember { Traceroute() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Map, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Traceroute", fontWeight = FontWeight.Bold)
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
            AnimatedCard(index = 0) {
                GradientCard(
                    gradient = AppGradients.TealGradient,
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 12.dp
                ) {
                    Text("🗺️ Traceroute", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("مسیریابی تا سرور مقصد", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                }
            }

            AnimatedCard(index = 1) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.CardShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = targetHost,
                            onValueChange = { targetHost = it },
                            label = { Text("آدرس مقصد") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                isTracing = true
                                result = null
                                scope.launch {
                                    result = traceroute.trace(targetHost)
                                    isTracing = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapes.ButtonShape,
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                            enabled = !isTracing
                        ) {
                            if (isTracing) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White)
                                Spacer(Modifier.width(10.dp))
                                Text("در حال ردیابی...", color = Color.White)
                            } else {
                                Icon(Icons.Default.Map, null, tint = Color.White)
                                Spacer(Modifier.width(8.dp))
                                Text("شروع Traceroute", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            result?.let { res ->
                AnimatedCard(index = 2) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(
                            containerColor = if (res.finalReachable) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("📍 نتیجه", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text("مقصد: ${res.destination}")
                            Text("تعداد Hop: ${res.totalHops}")
                            Text("دسترسی: ${if (res.finalReachable) "✅ بله" else "❌ خیر"}")
                            Text("کل تأخیر: ${res.totalRtt}ms")
                        }
                    }
                }

                AnimatedCard(index = 3) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("🛤️ مسیر Hop ها", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(12.dp))
                            res.hops.forEach { hop ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        if (hop.isTimeout) "⏱️" else "✅",
                                        fontSize = 16.sp
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Hop ${hop.hopNumber}: ${hop.ipAddress}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        if (hop.hostName != "*") {
                                            Text(hop.hostName, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Text("${hop.avgRtt}ms", fontSize = 12.sp)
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
