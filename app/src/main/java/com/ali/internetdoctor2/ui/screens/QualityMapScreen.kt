package com.ali.internetdoctor2.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocation
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.ali.internetdoctor2.data.LocationTestRepository
import com.ali.internetdoctor2.data.LocationTestResult
import com.ali.internetdoctor2.ui.theme.*
import com.ali.internetdoctor2.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QualityMapScreen(viewModel: MainViewModel, navController: NavController) {
    val context = LocalContext.current
    val locationTestRepo = remember { LocationTestRepository(context) }
    val locationTests by locationTestRepo.locationTestsFlow.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var hasLocationPermission by remember { mutableStateOf(false) }
    var saveMessage by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        hasLocationPermission = checkLocationPermission(context)
        if (!hasLocationPermission) {
            try {
                ActivityCompat.requestPermissions(
                    context as android.app.Activity,
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                    200
                )
            } catch (e: Exception) { }
            delay(2000)
            hasLocationPermission = checkLocationPermission(context)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Map, null, tint = AppColors.Success)
                        Spacer(Modifier.width(8.dp))
                        Text("نقشه کیفیت", fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                },
                actions = {
                    if (locationTests.isNotEmpty()) {
                        IconButton(onClick = { scope.launch { locationTestRepo.clearTests() } }) {
                            Icon(Icons.Default.Delete, "پاک کردن", tint = AppColors.Error)
                        }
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
                GradientCard(gradient = AppGradients.SuccessGradient, modifier = Modifier.fillMaxWidth()) {
                    Text("🗺️ نقشه کیفیت اینترنت", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("نتایج تست‌های شما بر اساس موقعیت جغرافیایی", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                }
            }

            if (!hasLocationPermission) {
                AnimatedCard(index = 1) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("⚠️ دسترسی Location لازم است", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF856404))
                            Spacer(Modifier.height(8.dp))
                            Text("برای ثبت موقعیت GPS، دسترسی Location را فعال کنید.", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF856404))
                        }
                    }
                }
            }

            AnimatedCard(index = 2) {
                Button(
                    onClick = {
                        scope.launch {
                            try {
                                val lastResult = viewModel.diagnosisResult.value
                                if (lastResult?.quality == null) {
                                    saveMessage = "❌ ابتدا یک تست سرعت انجام دهید"
                                    return@launch
                                }
                                val q = lastResult.quality!!

                                var loc: Location? = null
                                val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

                                if (hasLocationPermission) {
                                    loc = try { lm.getLastKnownLocation(LocationManager.GPS_PROVIDER) } catch (e: Exception) { null }
                                        ?: try { lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) } catch (e: Exception) { null }
                                        ?: try { lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER) } catch (e: Exception) { null }
                                }

                                if (loc == null && hasLocationPermission) {
                                    val providers = lm.getProviders(true)
                                    for (provider in providers) {
                                        try {
                                            lm.requestSingleUpdate(provider, object : LocationListener {
                                                override fun onLocationChanged(location: Location) { }
                                                override fun onStatusChanged(p: String?, s: Int, b: Bundle?) { }
                                                override fun onProviderEnabled(p: String) { }
                                                override fun onProviderDisabled(p: String) { }
                                            }, null)
                                        } catch (e: Exception) { }
                                    }
                                    delay(2000)
                                    loc = try { lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) } catch (e: Exception) { null }
                                        ?: try { lm.getLastKnownLocation(LocationManager.GPS_PROVIDER) } catch (e: Exception) { null }
                                }

                                val lat = loc?.latitude ?: 0.0
                                val lng = loc?.longitude ?: 0.0
                                val locName = if (loc != null) "📍 موقعیت GPS" else "📍 بدون موقعیت"

                                locationTestRepo.addTest(
                                    LocationTestResult(
                                        id = System.currentTimeMillis(),
                                        latitude = lat,
                                        longitude = lng,
                                        pingMs = q.pingMs,
                                        downloadSpeed = q.downloadSpeedMbps,
                                        uploadSpeed = q.uploadSpeedMbps,
                                        signalDbm = q.signalStrengthDbm,
                                        isHealthy = lastResult.isHealthy,
                                        timestamp = lastResult.timestamp,
                                        locationName = locName
                                    )
                                )
                                saveMessage = if (loc != null) "✅ تست با موقعیت GPS ثبت شد" else "⚠️ تست ثبت شد ولی GPS در دسترس نبود"
                            } catch (e: Exception) {
                                saveMessage = "❌ خطا: ${e.message}"
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = AppShapes.ButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary, contentColor = Color.White)
                ) {
                    Icon(Icons.Default.AddLocation, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("ثبت آخرین تست در نقشه", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            if (saveMessage.isNotEmpty()) {
                AnimatedCard(index = 3) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(
                            containerColor = if (saveMessage.startsWith("✅")) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(saveMessage, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (locationTests.isNotEmpty()) {
                AnimatedCard(index = 4) {
                    GradientCard(gradient = AppGradients.BlueGradient, modifier = Modifier.fillMaxWidth()) {
                        Text("📊 آمار تست‌ها", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            MapStat("تعداد", "${locationTests.size}", Icons.Default.LocationOn)
                            MapStat("سالم", "${locationTests.count { it.isHealthy }}", Icons.Default.CheckCircle)
                            MapStat("مشکل", "${locationTests.count { !it.isHealthy }}", Icons.Default.Warning)
                        }
                    }
                }
            }

            if (locationTests.isEmpty()) {
                AnimatedCard(index = 5) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.LocationOn, null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f), modifier = Modifier.size(64.dp))
                            Spacer(Modifier.height(16.dp))
                            Text("هنوز تستی ثبت نشده است", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            Text("ابتدا تست سرعت انجام دهید، سپس «ثبت آخرین تست» را بزنید", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                locationTests.reversed().forEachIndexed { index, test ->
                    AnimatedCard(index = index + 6) {
                        LocationTestCard(
                            test = test,
                            onClick = {
                                if (test.latitude != 0.0 && test.longitude != 0.0) {
                                    openMap(context, test.latitude, test.longitude)
                                } else {
                                    saveMessage = "⚠️ موقعیت GPS برای این تست ثبت نشده است"
                                }
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

private fun openMap(context: Context, latitude: Double, longitude: Double) {
    try {
        val uri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        intent.setPackage("com.google.android.apps.maps")
        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
        } else {
            val webUri = Uri.parse("https://www.google.com/maps/@$latitude,$longitude,15z")
            val webIntent = Intent(Intent.ACTION_VIEW, webUri)
            context.startActivity(webIntent)
        }
    } catch (e: Exception) {
        val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$latitude,$longitude")
        val webIntent = Intent(Intent.ACTION_VIEW, webUri)
        context.startActivity(webIntent)
    }
}

@Composable
fun MapStat(label: String, value: String, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(4.dp))
        Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
    }
}

// ✅ ✅ ✅ کامپوننت کارت تست با shadow و background درست
@Composable
fun LocationTestCard(test: LocationTestResult, onClick: () -> Unit) {
    val gradient = if (test.isHealthy) AppGradients.SuccessGradient else AppGradients.ErrorGradient
    val dateFormat = remember { SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()) }

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, AppShapes.CardShape),
        shape = AppShapes.CardShape,
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(test.locationName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                if (test.latitude != 0.0) {
                    Text("${String.format("%.4f", test.latitude)}, ${String.format("%.4f", test.longitude)}", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                }
                Text(dateFormat.format(Date(test.timestamp)), color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${test.pingMs}ms", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("${String.format("%.1f", test.downloadSpeed)} Mbps", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
            }
        }
    }
}

private fun checkLocationPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
           ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
}
