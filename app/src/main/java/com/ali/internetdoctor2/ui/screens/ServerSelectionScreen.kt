package com.ali.internetdoctor2.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.network.ServerSelector
import com.ali.internetdoctor2.network.SpeedTestServer
import com.ali.internetdoctor2.network.SpeedTestServers
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerSelectionScreen(viewModel: MainViewModel, navController: NavController) {
    val scope = rememberCoroutineScope()
    val selectedServer by viewModel.selectedServer.collectAsState()
    
    var servers by remember { mutableStateOf(SpeedTestServers.allServers) }
    var pingResults by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var isPinging by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("all") }
    var bestServerId by remember { mutableStateOf<String?>(null) }
    
    // ✅ ✅ ✅ فیلتر سرورها
    val filteredServers = when (selectedFilter) {
        "iran" -> SpeedTestServers.iranServers
        "europe" -> SpeedTestServers.europeServers
        "global" -> SpeedTestServers.globalServers
        else -> SpeedTestServers.allServers
    }
    
    LaunchedEffect(Unit) {
        // ✅ پینگ خودکار به همه سرورها
        isPinging = true
        val results = mutableMapOf<String, Long>()
        
        filteredServers.forEach { server ->
            val result = ServerSelector.pingServer(server)
            if (result.isReachable) {
                results[server.id] = result.pingMs
            }
        }
        
        pingResults = results
        isPinging = false
        
        // ✅ پیدا کردن بهترین سرور
        if (results.isNotEmpty()) {
            bestServerId = results.minByOrNull { it.value }?.key
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Dns, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("انتخاب سرور تست", fontWeight = FontWeight.Bold)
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
                .background(MaterialTheme.colorScheme.background)
        ) {
            // ✅ ✅ ✅ هدر با اطلاعات
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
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
                                "انتخاب سرور تست سرعت",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = AppColors.Primary
                            )
                            Text(
                                "سرور نزدیک‌تر = نتیجه دقیق‌تر",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    
                    if (bestServerId != null) {
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = AppColors.Success.copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Star,
                                    null,
                                    tint = AppColors.Success,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "بهترین سرور: ${pingResults[bestServerId]}ms",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = AppColors.Success
                                )
                            }
                        }
                    }
                }
            }
            
            // ✅ ✅ ✅ فیلترها
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == "all",
                    onClick = { 
                        selectedFilter = "all"
                        servers = SpeedTestServers.allServers
                    },
                    label = { Text("همه", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Public, null, modifier = Modifier.size(16.dp)) }
                )
                FilterChip(
                    selected = selectedFilter == "iran",
                    onClick = { 
                        selectedFilter = "iran"
                        servers = SpeedTestServers.iranServers
                    },
                    label = { Text("ایران", fontSize = 12.sp) },
                    leadingIcon = { Text("🇮🇷", fontSize = 14.sp) }
                )
                FilterChip(
                    selected = selectedFilter == "europe",
                    onClick = { 
                        selectedFilter = "europe"
                        servers = SpeedTestServers.europeServers
                    },
                    label = { Text("اروپا", fontSize = 12.sp) },
                    leadingIcon = { Text("🇪🇺", fontSize = 14.sp) }
                )
                FilterChip(
                    selected = selectedFilter == "global",
                    onClick = { 
                        selectedFilter = "global"
                        servers = SpeedTestServers.globalServers
                    },
                    label = { Text("جهانی", fontSize = 12.sp) },
                    leadingIcon = { Text("🌐", fontSize = 14.sp) }
                )
            }
            
            Spacer(Modifier.height(12.dp))
            
            // ✅ ✅ ✅ لیست سرورها
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredServers) { server ->
                    ServerCard(
                        server = server,
                        pingMs = pingResults[server.id],
                        isBest = server.id == bestServerId,
                        isSelected = server.id == selectedServer.id,
                        isPinging = isPinging,
                        onClick = {
                            viewModel.selectServer(server)
                            navController.popBackStack()
                        }
                    )
                }
                
                item {
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

// ✅ ✅ ✅ کارت سرور
@Composable
fun ServerCard(
    server: SpeedTestServer,
    pingMs: Long?,
    isBest: Boolean,
    isSelected: Boolean,
    isPinging: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressedState = interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressedState.value) 0.97f else 1f,
        animationSpec = tween(150)
    )
    
    val bgColor = when {
        isSelected -> AppColors.Primary.copy(alpha = 0.15f)
        isBest -> AppColors.Success.copy(alpha = 0.10f)
        else -> MaterialTheme.colorScheme.surface
    }
    
    val borderColor = when {
        isSelected -> AppColors.Primary
        isBest -> AppColors.Success
        else -> Color.Transparent
    }
    
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale),
        shape = AppShapes.CardShape,
        color = bgColor,
        border = androidx.compose.foundation.BorderStroke(
            if (isSelected || isBest) 2.dp else 1.dp,
            borderColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // پرچم کشور
            Text(
                server.flag,
                fontSize = 32.sp
            )
            
            Spacer(Modifier.width(12.dp))
            
            // اطلاعات سرور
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
            
            // وضعیت پینگ
            Column(horizontalAlignment = Alignment.End) {
                if (isPinging) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = AppColors.Primary
                    )
                } else if (pingMs != null) {
                    val pingColor = when {
                        pingMs < 50 -> AppColors.Success
                        pingMs < 100 -> AppColors.Warning
                        else -> AppColors.Error
                    }
                    Text(
                        "${pingMs}ms",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = pingColor
                    )
                    if (isBest) {
                        Text(
                            "بهترین",
                            fontSize = 10.sp,
                            color = AppColors.Success,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Text(
                        "—",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Spacer(Modifier.width(8.dp))
            
            // آیکون انتخاب
            if (isSelected) {
                Surface(
                    modifier = Modifier.size(24.dp),
                    shape = CircleShape,
                    color = AppColors.Primary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Check,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
