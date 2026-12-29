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
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IspComparisonScreen(viewModel: MainViewModel, navController: NavController) {
    val ipInfo by viewModel.ipInfo.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Compare, null, tint = AppColors.Primary)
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
            // ✅ ✅ ✅ استفاده از org به جای isp
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.CardShape,
                colors = CardDefaults.cardColors(containerColor = AppColors.Primary.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("📡 ISP فعلی شما", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AppColors.Primary)
                    Spacer(Modifier.height(12.dp))
                    
                    // ✅ ✅ ✅ استفاده از org به جای isp
                    Text(
                        ipInfo?.org ?: "نامشخص",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "IP: ${ipInfo?.ip ?: "نامشخص"}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // ✅ اطلاعات بیشتر
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.CardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("📊 جزئیات ISP", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(12.dp))
                    
                    InfoRow("نام ISP", ipInfo?.org ?: "نامشخص")
                    InfoRow("شهر", ipInfo?.city ?: "نامشخص")
                    InfoRow("کشور", ipInfo?.country ?: "نامشخص")
                    InfoRow("Timezone", ipInfo?.timezone ?: "نامشخص")
                }
            }

            // ✅ راهنما
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.CardShape,
                colors = CardDefaults.cardColors(containerColor = AppColors.Warning.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("💡 راهنما", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AppColors.Warning)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "• برای مقایسه دقیق‌تر، تست سرعت را در ساعات مختلف انجام دهید\n" +
                        "• نتایج را با دوستان خود در همان منطقه مقایسه کنید\n" +
                        "• اگر سرعت کمتر از advertised speed است، با ISP تماس بگیرید",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}
