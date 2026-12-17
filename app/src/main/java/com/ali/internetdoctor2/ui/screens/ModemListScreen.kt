package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ali.internetdoctor2.data.ModemIp
import com.ali.internetdoctor2.network.NetworkInfoProvider
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModemListScreen(navController: NavController) {
    val context = LocalContext.current
    val networkInfoProvider = remember { NetworkInfoProvider(context) }
    val gatewayIp = remember { networkInfoProvider.getGatewayIp() }
    
    val modemIps = listOf(
        ModemIp("آی‌پی پیش‌فرض مودم شما", gatewayIp ?: "192.168.1.1"),
        ModemIp("D-Link / Tenda", "192.168.1.1"),
        ModemIp("TP-Link", "192.168.0.1"),
        ModemIp("Huawei", "192.168.100.1"),
        ModemIp("Zyxel", "192.168.1.1"),
        ModemIp("Cisco", "192.168.1.1"),
        ModemIp("Netgear", "192.168.0.1"),
        ModemIp("Linksys", "192.168.1.1"),
        ModemIp("Asus", "192.168.1.1"),
        ModemIp("مقدار سفارشی", "custom")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("انتخاب مودم") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(modemIps) { modem ->
                Card(
                    onClick = {
                        val url = if (modem.ip == "custom") {
                            "http://192.168.1.1"
                        } else {
                            "http://${modem.ip}"
                        }
                        navController.navigate("modem_panel/$url")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Language,
                            null,
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(
                                modem.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                modem.ip,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
