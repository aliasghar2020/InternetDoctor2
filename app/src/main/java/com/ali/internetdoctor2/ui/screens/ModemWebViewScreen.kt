package com.ali.internetdoctor2.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("پنل مودم", fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                },
                actions = {
                    IconButton(onClick = { webView?.reload() }) {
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
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // ✅ ✅ ✅ راهنمای Authorization Failed
            if (showAuthFailed) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    webView?.reload()
                                    showAuthFailed = false
                                },
                                modifier = Modifier.weight(1f),
                                shape = AppShapes.ButtonShape,
                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
                            ) {
                                Icon(Icons.Default.Refresh, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("تلاش مجدد", color = Color.White, fontSize = 13.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(currentUrl))
                                        ContextCompat.startActivity(webView?.context ?: return@OutlinedButton, intent, null)
                                    } catch (e: Exception) { }
                                },
                                modifier = Modifier.weight(1f),
                                shape = AppShapes.ButtonShape
                            ) {
                                Icon(Icons.Default.OpenInBrowser, null, tint = AppColors.Primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("مرورگر", color = AppColors.Primary, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // نوار پیشرفت
            if (isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = AppColors.Primary
                )
            }

            // ✅ ✅ ✅ WebView با تنظیمات کامل
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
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
                                currentUrl = url ?: gatewayUrl
                                showAuthFailed = false
                            }
                            
                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                                currentUrl = url ?: gatewayUrl
                                
                                // ✅ ✅ ✅ تشخیص Authorization Failed
                                view?.title?.let { title ->
                                    if (title.contains("Authorization Failed", ignoreCase = true)) {
                                        showAuthFailed = true
                                    }
                                }
                                
                                // بررسی محتوای صفحه
                                view?.evaluateJavascript(
                                    "(function() { return document.body ? document.body.innerText : ''; })()"
                                ) { result ->
                                    if (result.contains("Authorization Failed")) {
                                        showAuthFailed = true
                                    }
                                }
                            }
                            
                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                return false
                            }
                            
                            override fun onReceivedHttpAuthRequest(
                                view: WebView?,
                                handler: android.webkit.HttpAuthHandler?,
                                host: String?,
                                realm: String?
                            ) {
                                // نمایش دیالوگ ورود
                                // (در نسخه بعدی پیاده‌سازی می‌شود)
                                handler?.cancel()
                            }
                        }
                        
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                if (newProgress == 100) {
                                    isLoading = false
                                }
                            }
                            
                            override fun onReceivedTitle(view: WebView?, title: String?) {
                                if (title?.contains("Authorization Failed", ignoreCase = true) == true) {
                                    showAuthFailed = true
                                }
                            }
                        }
                        
                        loadUrl(gatewayUrl)
                    }
                },
                update = { web ->
                    webView = web
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
