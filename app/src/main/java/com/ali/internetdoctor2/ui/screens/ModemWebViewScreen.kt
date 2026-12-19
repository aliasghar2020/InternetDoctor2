package com.ali.internetdoctor2.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import android.webkit.CookieManager
import android.webkit.HttpAuthHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ModemWebViewScreen(
    gatewayUrl: String,
    navController: NavController
) {
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isVpnActive by remember { mutableStateOf(false) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var reloadTrigger by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        isVpnActive = isVpnConnected(context)
    }

    LaunchedEffect(reloadTrigger) {
        isLoading = true
        errorMessage = null
        webView?.loadUrl(gatewayUrl)
    }

    val timeoutHandler = remember { Handler(Looper.getMainLooper()) }
    val timeoutRunnable = remember {
        Runnable {
            if (isLoading) {
                isLoading = false
                errorMessage = if (isVpnActive) {
                    "⚠️ VPN فعال است و مانع اتصال به مودم می‌شود.\n\n✅ راه‌حل: VPN را خاموش کنید و دوباره تلاش کنید."
                } else {
                    "❌ مودم در ۱۵ ثانیه پاسخ نداد.\n\n" +
                    "دلایل احتمالی:\n" +
                    "• به وای‌فای مودم متصل نیستید\n" +
                    "• IP مودم اشتباه است\n" +
                    "• مودم خاموش یا ریست شده"
                }
            }
        }
    }

    LaunchedEffect(reloadTrigger) {
        timeoutHandler.removeCallbacks(timeoutRunnable)
        timeoutHandler.postDelayed(timeoutRunnable, 15000)
    }

    DisposableEffect(Unit) {
        onDispose {
            timeoutHandler.removeCallbacks(timeoutRunnable)
            webView?.destroy()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("پنل مودم") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        webView?.let { wv ->
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "پنل مودم: ${wv.url}")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "اشتراک‌گذاری"))
                        }
                    }) {
                        Icon(Icons.Default.Share, "اشتراک‌گذاری")
                    }
                    IconButton(onClick = {
                        webView?.let { wv ->
                            wv.clearCache(true)
                            wv.clearHistory()
                            CookieManager.getInstance().removeAllCookies(null)
                            reloadTrigger++
                        }
                    }) {
                        Icon(Icons.Default.Delete, "پاک کردن کش")
                    }
                    IconButton(onClick = { reloadTrigger++ }) {
                        Icon(Icons.Default.Refresh, "بارگذاری مجدد")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isVpnActive && errorMessage == null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color(0xFF856404)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "⚠️ VPN فعال است! برای دسترسی به مودم، VPN را خاموش کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF856404),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            loadWithOverviewMode = true
                            useWideViewPort = true
                            builtInZoomControls = true
                            displayZoomControls = false
                            cacheMode = WebSettings.LOAD_DEFAULT
                            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                            allowFileAccess = true
                            allowContentAccess = true
                        }

                        CookieManager.getInstance().setAcceptCookie(true)
                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                                errorMessage = null
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) {
                                    isLoading = false
                                    errorMessage = if (isVpnActive) {
                                        "⚠️ VPN مانع اتصال به مودم است.\n\n✅ VPN را خاموش کنید و دکمه بارگذاری مجدد را بزنید."
                                    } else {
                                        "❌ خطا در اتصال به مودم:\n${error?.description}\n\n" +
                                        "بررسی کنید:\n" +
                                        "• به وای‌فای مودم متصل هستید؟\n" +
                                        "• IP مودم درست است؟"
                                    }
                                }
                            }

                            // ✅ حل مشکل Authorization Failed - استفاده از proceed به جای useCredentials
                            override fun onReceivedHttpAuthRequest(
                                view: WebView?,
                                handler: HttpAuthHandler?,
                                host: String?,
                                realm: String?
                            ) {
                                // proceed در همه نسخه‌های API کار می‌کند
                                handler?.proceed("admin", "admin")
                            }

                            override fun onReceivedLoginRequest(
                                view: WebView?,
                                realm: String?,
                                account: String?,
                                args: String?
                            ) {
                                // برای مودم‌هایی که HTTP Login Request می‌فرستند
                            }
                        }

                        webView = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            if (isLoading && errorMessage == null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 60.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(16.dp))
                    Text("در حال بارگذاری پنل مودم...")
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "اگر بیش از ۱۵ ثانیه طول کشید، VPN را خاموش کنید",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            errorMessage?.let { error ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.Center),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            error,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { reloadTrigger++ }) {
                            Icon(Icons.Default.Refresh, null)
                            Spacer(Modifier.width(8.dp))
                            Text("تلاش مجدد")
                        }
                    }
                }
            }
        }
    }
}

private fun isVpnConnected(context: Context): Boolean {
    return try {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val networks = connectivityManager.allNetworks
        for (network in networks) {
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            if (capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true) {
                return true
            }
        }
        false
    } catch (e: Exception) {
        false
    }
}
