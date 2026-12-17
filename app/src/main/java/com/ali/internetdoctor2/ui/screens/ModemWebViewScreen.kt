package com.ali.internetdoctor2.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.HttpAuthHandler
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ModemWebViewScreen(gatewayUrl: String) {
    val context = LocalContext.current
    var showLoginDialog by remember { mutableStateOf(false) }
    var authHandler by remember { mutableStateOf<HttpAuthHandler?>(null) }
    var authHost by remember { mutableStateOf("مودم") }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var authFailed by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val commonCredentials = listOf(
        "admin" to "admin",
        "admin" to "1234",
        "admin" to "password",
        "admin" to "12345",
        "root" to "admin",
        "root" to "root",
        "user" to "user"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("پنل مودم") },
                actions = {
                    // ✅ دکمه باز کردن در مرورگر (راه‌حل جایگزین)
                    IconButton(onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(gatewayUrl))
                        context.startActivity(intent)
                    }) {
                        Icon(Icons.Default.OpenInBrowser, "باز کردن در مرورگر")
                    }
                    // ✅ دکمه پاک کردن کش
                    IconButton(onClick = {
                        CookieManager.getInstance().removeAllCookies(null)
                        webViewRef?.clearCache(true)
                        webViewRef?.clearHistory()
                        authFailed = false
                        loadError = null
                        isLoading = true
                        webViewRef?.loadUrl(gatewayUrl)
                    }) {
                        Icon(Icons.Default.Delete, "پاک کردن کش")
                    }
                    // ✅ دکمه تلاش مجدد
                    IconButton(onClick = {
                        authFailed = false
                        loadError = null
                        isLoading = true
                        webViewRef?.loadUrl(gatewayUrl)
                    }) {
                        Icon(Icons.Default.Refresh, "تلاش مجدد")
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
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(
                                view: WebView?, url: String?, favicon: Bitmap?
                            ) {
                                isLoading = true
                                loadError = null
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                            }

                            // ✅ مدیریت SSL errors (حل مشکل صفحه سفید)
                            override fun onReceivedSslError(
                                view: WebView?,
                                handler: SslErrorHandler?,
                                error: android.net.http.SslError?
                            ) {
                                handler?.proceed() // ادامه با وجود SSL error
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                isLoading = false
                                loadError = "❌ خطا در اتصال به مودم\n" +
                                        "• اطمینان حاصل کنید به وای‌فای مودم متصل هستید\n" +
                                        "• آدرس مودم را بررسی کنید\n" +
                                        "• یا از دکمه 'باز کردن در مرورگر' استفاده کنید"
                            }

                            override fun onReceivedHttpAuthRequest(
                                view: WebView?,
                                handler: HttpAuthHandler?,
                                host: String?,
                                realm: String?
                            ) {
                                authHandler = handler
                                authHost = host ?: "مودم"
                                isLoading = false
                                showLoginDialog = true
                            }
                        }
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.setSupportZoom(true)
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        loadUrl(gatewayUrl)
                        webViewRef = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(16.dp))
                        Text("در حال بارگذاری پنل مودم...")
                    }
                }
            }

            loadError?.let { error ->
                if (!showLoginDialog) {
                    Card(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp)
                            .fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                error,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(gatewayUrl))
                                    context.startActivity(intent)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.OpenInBrowser, null)
                                Spacer(Modifier.width(8.dp))
                                Text("باز کردن در مرورگر Chrome")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLoginDialog) {
        LoginDialog(
            host = authHost,
            failedAttempt = authFailed,
            commonCredentials = commonCredentials,
            onLogin = { username, password ->
                webViewRef?.setHttpAuthUsernamePassword(
                    authHost, "admin", username, password
                )
                authFailed = true
                authHandler?.proceed(username, password)
                showLoginDialog = false
                isLoading = true
            },
            onRetryWithDifferent = {
                webViewRef?.clearCache(true)
                authFailed = false
                showLoginDialog = true
            },
            onCancel = {
                authHandler?.cancel()
                showLoginDialog = false
                isLoading = false
                authFailed = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LoginDialog(
    host: String,
    failedAttempt: Boolean,
    commonCredentials: List<Pair<String, String>>,
    onLogin: (String, String) -> Unit,
    onRetryWithDifferent: () -> Unit,
    onCancel: () -> Unit
) {
    var username by remember { mutableStateOf("admin") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("ورود به پنل مودم") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (failedAttempt) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "❌ نام کاربری یا رمز عبور اشتباه بود",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(Modifier.height(8.dp))
                            TextButton(onClick = onRetryWithDifferent) {
                                Text("تلاش با رمز دیگر")
                            }
                        }
                    }
                } else {
                    Text(
                        "نام کاربری و رمز عبور مودم ($host) را وارد کنید:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("نام کاربری") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // ✅ فیلد رمز با دکمه چشم واضح
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("رمز عبور") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible)
                        VisualTransformation.None
                    else
                        PasswordVisualTransformation(),
                    trailingIcon = {
                        // ✅ دکمه چشم با پس‌زمینه و آیکون بزرگتر
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { passwordVisible = !passwordVisible }
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) 
                                    Icons.Default.VisibilityOff 
                                else 
                                    Icons.Default.Visibility,
                                contentDescription = if (passwordVisible) "مخفی کردن رمز" else "نمایش رمز",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    "⚡ ورود سریع با رمزهای رایج:",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    commonCredentials.forEach { (user, pass) ->
                        SuggestionChip(
                            onClick = { onLogin(user, pass) },
                            label = { Text("$user/$pass") }
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                Text(
                    "💡 اگر هیچ‌کدام کار نکرد:\n" +
                    "۱. برچسب پشت مودم را چک کنید\n" +
                    "۲. با پشتیبانی ISP تماس بگیرید\n" +
                    "۳. دکمه Reset پشت مودم را ۱۰ ثانیه نگه دارید",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onLogin(username, password) }) {
                Text("ورود")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text("انصراف")
            }
        }
    )
}
