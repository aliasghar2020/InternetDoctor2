package com.ali.internetdoctor2.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ali.internetdoctor2.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(viewModel: MainViewModel, navController: NavController) {
    val result by viewModel.diagnosisResult.collectAsState()
    val context = LocalContext.current
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }

    Scaffold(
        topBar = { TopAppBar(title = { Text("نتایج آنالیز") }) }
    ) { paddingValues ->
        result?.let { diagnosis ->
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn() + slideInVertically { -it },
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        if (diagnosis.isHealthy) Icons.Default.CheckCircle else Icons.Default.Warning,
                        null,
                        tint = if (diagnosis.isHealthy) Color(0xFF4CAF50) else Color(0xFFF44336),
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        diagnosis.summary,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge
                    )

                    diagnosis.suggestedSettings?.let { settings ->
                        Spacer(Modifier.height(24.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "پیشنهاد بهینه‌سازی مودم:",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(Modifier.height(8.dp))
                                Text("• کانال WiFi: ${settings.channel}")
                                Text("• عرض باند: ${settings.channelWidth}")
                                Text("• حالت MIMO: ${settings.mimoMode}")
                                Text("• حالت بی‌سیم: ${settings.wirelessMode}")
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = {
                            val shareText = buildString {
                                append("نتایج تست اینترنت:\n\n")
                                append(diagnosis.summary)
                                diagnosis.suggestedSettings?.let {
                                    append("\n\nپیشنهاد مودم:\n")
                                    append("کانال: ${it.channel}\n")
                                    append("عرض باند: ${it.channelWidth}\n")
                                    append("MIMO: ${it.mimoMode}\n")
                                    append("حالت: ${it.wirelessMode}")
                                }
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Share, null)
                        Spacer(Modifier.width(8.dp))
                        Text("اشتراک‌گذاری نتایج")
                    }

                    Spacer(Modifier.weight(1f))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier.weight(1f)
                        ) { Text("بازگشت") }
                        // ✅ اصلاح: هدایت به صفحه لیست مودم (نه مستقیم به WebView)
                        Button(
                            onClick = { navController.navigate("modem_list") },
                            modifier = Modifier.weight(1f)
                        ) { Text("پنل مودم") }
                    }
                }
            }
        } ?: Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}
