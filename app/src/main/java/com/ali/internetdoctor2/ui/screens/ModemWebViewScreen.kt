package com.ali.internetdoctor2.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.ali.internetdoctor2.ui.theme.*

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModemWebViewScreen(gatewayUrl: String, navController: NavController) {
    var isLoading by remember { mutableStateOf(true) }
    var currentUrl by remember { mutableStateOf(gatewayUrl) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var showAuthFailed by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf(false) }
    var showIpDialog by remember { mutableStateOf(false) }
    var customIp by remember { mutableStateOf("192.168.1.1") }
    var showLoginDialog by remember { mutableStateOf(false) }
    var loginUsername by remember { mutableStateOf("admin") }
    var loginPassword by remember { mutableStateOf("admin") }
    var pendingAuthHost by remember { mutableStateOf("") }
    var pendingAuthRealm by remember { mutableStateOf("") }
    var pendingAuthHandler by remember { mutableStateOf<android.webkit.HttpAuthHandler?>(null) }

    // ✅ ✅ ✅ تبدیل دامنه به IP
    val resolvedUrl = remember(gatewayUrl) {
        when {
            gatewayUrl.contains("tendawifi.com") -> "http://192.168.1.1"
            gatewayUrl.contains("tplogin") || gatewayUrl.contains("tplinkwifi") -> "http://192.168.1.1"
            gatewayUrl.contains("dlink") -> "http://192.168.1.1"
            gatewayUrl.contains("zyxel") -> "http://192.168.1.1"
            gatewayUrl.contains("huawei") -> "http://192.168.1.1"
            gatewayUrl.contains("192.168") || gatewayUrl.contains("10.") -> gatewayUrl
            else -> "http://192.168.1.1"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("پنل مودم", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        loadError = false
                        webView?.loadUrl(currentUrl)
                    }) {
                        Icon(Icons.Default.Refresh, "بارگذاری مجدد")
                    }
                    IconButton(onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(currentUrl))
                            ContextCompat.startActivity(webView?.context ?: return@IconButton, intent, null)
                        } catch (e: Exception) { }
                    }) {
                        Icon(Icons.Default.Share, "باز کردن در مرورگر")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) {
            // ✅ ✅ ✅ نوار URL
            Card(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Language, null, tint = AppColors.Primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(currentUrl, fontSize = 12.sp, modifier = Modifier.weight(1f), maxLines = 1)
                    IconButton(onClick = { showIpDialog = true }) {
                        Icon(Icons.Default.Edit, "تغییر آدرس", tint = AppColors.Primary)
                    }
                }
            }

            // ✅ ✅ ✅ راهنمای خطای بارگذاری
            if (loadError) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, null, tint = Color(0xFF856404), modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("صفحه مودم باز نشد", fontWeight = FontWeight.Bold, color = Color(0xFF856404))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("💡 راه‌حل‌ها:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF856404))
                        Text("1. مطمئن شوید به WiFi مودم وصل هستید", fontSize = 12.sp, color = Color(0xFF856404))
                        Text("2. IP مودم را تغییر دهید", fontSize = 12.sp, color = Color(0xFF856404))
                        Text("3. از دکمه 🌐 بالا برای Chrome استفاده کنید", fontSize = 12.sp, color = Color(0xFF856404))
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { showIpDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = AppShapes.ButtonShape,
                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
                            ) { Text("تغییر IP", color = Color.White, fontSize = 12.sp) }
                            OutlinedButton(
                                onClick = {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(currentUrl))
                                        ContextCompat.startActivity(webView?.context ?: return@OutlinedButton, intent, null)
                                    } catch (e: Exception) { }
                                },
                                modifier = Modifier.weight(1f),
                                shape = AppShapes.ButtonShape
                            ) { Text("Chrome", fontSize = 12.sp) }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("IP های رایج:", fontSize = 11.sp, color = Color(0xFF856404))
                        Spacer(Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("192.168.1.1", "192.168.0.1", "192.168.100.1").forEach { ip ->
                                SuggestionChip(
                                    onClick = {
                                        loadError = false
                                        currentUrl = "http://$ip"
                                        webView?.loadUrl("http://$ip")
                                    },
                                    label = { Text(ip, fontSize = 10.sp) }
                                )
                            }
                        }
                    }
                }
            }

            // ✅ ✅ ✅ راهنمای Authorization Failed
            if (showAuthFailed && !loadError) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("💡", fontSize = 20.sp)
                            Spacer(Modifier.width(8.dp))
                            Text("راهنمای ورود به مودم", fontWeight = FontWeight.Bold, color = Color(0xFF856404))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("• رمز پیش‌فرض معمولاً admin/admin است", fontSize = 12.sp, color = Color(0xFF856404))
                        Text("• رمز پشت مودم نوشته شده است", fontSize = 12.sp, color = Color(0xFF856404))
                        Text("• اگر رمز را تغییر داده‌اید، آن را وارد کنید", fontSize = 12.sp, color = Color(0xFF856404))
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                showLoginDialog = true
                                showAuthFailed = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapes.ButtonShape,
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
                        ) {
                            Icon(Icons.Default.Login, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("ورود با نام کاربری و رمز", color = Color.White, fontSize = 13.sp)
                        }
                    }
                }
            }

            if (isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = AppColors.Primary)
            }

            // ✅ ✅ ✅ WebView با HttpAuthHandler
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.databaseEnabled = true
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.setSupportZoom(true)
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        settings.allowFileAccess = true
                        settings.allowContentAccess = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                        settings.userAgentString = "Mozilla/5.0 (Linux; Android 12) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"

                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                isLoading = true
                                currentUrl = url ?: resolvedUrl
                                showAuthFailed = false
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                                currentUrl = url ?: resolvedUrl
                                view?.title?.let { title ->
                                    if (title.contains("Authorization Failed", ignoreCase = true)) {
                                        showAuthFailed = true
                                    }
                                }
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) {
                                    isLoading = false
                                    loadError = true
                                }
                            }

                            // ✅ ✅ ✅ HttpAuthHandler - نمایش دیالوگ ورود
                            override fun onReceivedHttpAuthRequest(
                                view: WebView?,
                                handler: android.webkit.HttpAuthHandler?,
                                host: String?,
                                realm: String?
                            ) {
                                pendingAuthHandler = handler
                                pendingAuthHost = host ?: ""
                                pendingAuthRealm = realm ?: ""
                                showLoginDialog = true
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean = false
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                if (newProgress == 100) isLoading = false
                            }
                            override fun onReceivedTitle(view: WebView?, title: String?) {
                                if (title?.contains("Authorization Failed", ignoreCase = true) == true) {
                                    showAuthFailed = true
                                }
                            }
                        }

                        loadUrl(resolvedUrl)
                    }
                },
                update = { web -> webView = web },
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    // ✅ ✅ ✅ دیالوگ ورود به مودم
    if (showLoginDialog) {
        AlertDialog(
            onDismissRequest = { 
                showLoginDialog = false
                pendingAuthHandler?.cancel()
            },
            icon = { Icon(Icons.Default.Login, null, tint = AppColors.Primary, modifier = Modifier.size(40.dp)) },
            title = { Text("ورود به مودم", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    if (pendingAuthHost.isNotEmpty()) {
                        Text("هاست: $pendingAuthHost", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                    }
                    Text("نام کاربری و رمز مودم را وارد کنید:")
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = loginUsername,
                        onValueChange = { loginUsername = it },
                        label = { Text("نام کاربری") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = loginPassword,
                        onValueChange = { loginPassword = it },
                        label = { Text("رمز عبور") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "💡 رمز پیش‌فرض: admin/admin\nرمز پشت مودم نوشته شده است",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pendingAuthHandler != null) {
                            pendingAuthHandler?.proceed(loginUsername, loginPassword)
                            pendingAuthHandler = null
                        } else {
                            // ✅ ✅ ✅ اگر handler نبود، URL را با auth reload کن
                            val authUrl = "http://$loginUsername:$loginPassword@$pendingAuthHost"
                            webView?.loadUrl(authUrl)
                        }
                        showLoginDialog = false
                        showAuthFailed = false
                        loadError = false
                    },
                    shape = AppShapes.ButtonShape
                ) { Text("ورود") }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showLoginDialog = false
                    pendingAuthHandler?.cancel()
                }) { Text("انصراف") }
            }
        )
    }

    // ✅ ✅ ✅ دیالوگ تغییر IP
    if (showIpDialog) {
        AlertDialog(
            onDismissRequest = { showIpDialog = false },
            icon = { Icon(Icons.Default.Language, null, tint = AppColors.Primary, modifier = Modifier.size(40.dp)) },
            title = { Text("تغییر آدرس مودم", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("IP مودم خود را وارد کنید:")
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = customIp,
                        onValueChange = { customIp = it },
                        label = { Text("مثال: 192.168.1.1") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("IP های رایج:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("192.168.1.1", "192.168.0.1", "192.168.100.1").forEach { ip ->
                            SuggestionChip(
                                onClick = { customIp = ip },
                                label = { Text(ip, fontSize = 10.sp) }
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "💡 برای پیدا کردن IP مودم:\n" +
                        "• پشت مودم را چک کنید\n" +
                        "• یا تنظیمات WiFi → جزئیات → Gateway",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ip = if (customIp.contains("http")) customIp else "http://$customIp"
                        loadError = false
                        currentUrl = ip
                        webView?.loadUrl(ip)
                        showIpDialog = false
                    },
                    shape = AppShapes.ButtonShape
                ) { Text("باز کردن") }
            },
            dismissButton = {
                TextButton(onClick = { showIpDialog = false }) { Text("انصراف") }
            }
        )
    }
}
