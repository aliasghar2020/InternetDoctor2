package com.ali.internetdoctor2.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ali.internetdoctor2.network.VpnDetector
import com.ali.internetdoctor2.ui.theme.AppShapes

/**
 * کارت هشدار VPN - در هر صفحه‌ای که VPN نباید روشن باشد استفاده می‌شود
 */
@Composable
fun VpnWarningCard(
    modifier: Modifier = Modifier,
    customMessage: String? = null
) {
    val context = LocalContext.current
    val isVpnActive = remember { VpnDetector.isVpnActive(context) }

    if (isVpnActive) {
        Card(
            modifier = modifier,
            shape = AppShapes.CardShape,
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = Color(0xFF856404),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "⚠️ VPN روشن است!",
                        color = Color(0xFF856404),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        customMessage ?: "برای عملکرد صحیح این بخش، لطفاً VPN را خاموش کنید.",
                        color = Color(0xFF856404),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

/**
 * بررسی سریع VPN - برای استفاده در LaunchedEffect
 */
@Composable
fun rememberVpnStatus(): Boolean {
    val context = LocalContext.current
    return remember { VpnDetector.isVpnActive(context) }
}
