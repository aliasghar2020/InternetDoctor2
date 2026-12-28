package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.network.SpeedTestServer
import com.ali.internetdoctor2.network.SpeedTestServers
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerMapScreen(viewModel: MainViewModel, navController: NavController) {
    val selectedServer by viewModel.selectedServer.collectAsState()
    val allServers = SpeedTestServers.allServers

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Map, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("نقشه سرورها", fontWeight = FontWeight.Bold)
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
            // ✅ هدر
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.CardShape,
                colors = CardDefaults.cardColors(
                    containerColor = AppColors.Primary.copy(alpha = 0.1f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Info,
                            null,
                            tint = AppColors.Primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "نقشه سرورهای تست سرعت",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = AppColors.Primary
                            )
                            Text(
                                "سرور فعلی: ${selectedServer.flag} ${selectedServer.nameFa}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // ✅ ✅ ✅ بخش سرورهای ایران
            SectionHeader(title = "🇮🇷 سرورهای ایران", color = AppColors.Success)
            
            allServers.filter { it.country == "Iran" }.forEach { server ->
                ServerMapCard(
                    server = server,
                    isSelected = server.id == selectedServer.id,
                    onClick = {
                        viewModel.selectServer(server)
                    }
                )
            }

            // ✅ ✅ ✅ بخش سرورهای اروپا
            SectionHeader(title = "🇪🇺 سرورهای اروپا", color = AppColors.Primary)
            
            allServers.filter { it.country in listOf("Turkey", "Germany", "UK") }.forEach { server ->
                ServerMapCard(
                    server = server,
                    isSelected = server.id == selectedServer.id,
                    onClick = {
                        viewModel.selectServer(server)
                    }
                )
            }

            // ✅ ✅ ✅ بخش سرورهای جهانی
            SectionHeader(title = "🌐 سرورهای جهانی", color = AppColors.Purple)
            
            allServers.filter { it.country == "Global" }.forEach { server ->
                ServerMapCard(
                    server = server,
                    isSelected = server.id == selectedServer.id,
                    onClick = {
                        viewModel.selectServer(server)
                    }
                )
            }

            // ✅ ✅ ✅ بخش سرورهای آمریکا
            SectionHeader(title = "🇺🇸 سرورهای آمریکا", color = AppColors.Error)
            
            allServers.filter { it.country == "USA" }.forEach { server ->
                ServerMapCard(
                    server = server,
                    isSelected = server.id == selectedServer.id,
                    onClick = {
                        viewModel.selectServer(server)
                    }
                )
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

// ✅ ✅ ✅ هدر بخش
@Composable
fun SectionHeader(title: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(4.dp),
            shape = CircleShape,
            color = color
        ) {}
        Spacer(Modifier.width(10.dp))
        Text(
            title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

// ✅ ✅ ✅ کارت سرور در نقشه
@Composable
fun ServerMapCard(
    server: SpeedTestServer,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) AppColors.Primary.copy(alpha = 0.12f)
                  else MaterialTheme.colorScheme.surfaceVariant

    val borderColor = if (isSelected) AppColors.Primary else Color.Transparent

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.CardShape,
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = CardDefaults.outlinedCardBorder().copy(
            width = if (isSelected) 2.dp else 0.dp,
            brush = Brush.horizontalGradient(listOf(borderColor, borderColor))
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // پرچم
            Text(
                server.flag,
                fontSize = 32.sp
            )

            Spacer(Modifier.width(12.dp))

            // اطلاعات
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    server.nameFa,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "${server.countryFa} • ${server.name}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // آیکون انتخاب
            if (isSelected) {
                Surface(
                    modifier = Modifier.size(28.dp),
                    shape = CircleShape,
                    color = AppColors.Primary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Check,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                Icon(
                    Icons.Default.ChevronRight,
                    null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
