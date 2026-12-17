package com.ali.internetdoctor2.ui.screens

import android.graphics.Bitmap
import android.webkit.CookieManager
import android.webkit.HttpAuthHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ModemWebViewScreen(gatewayUrl: String) {
    var showLoginDialog by remember { mutableStateOf(false) }
    var authHandler by remember { mutableStateOf<HttpAuthHandler?>(null) }
    var authHost by remember { mutableStateOf("مودم") }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var authFailed by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    // ✅ لیست رمزهای رایج مودم‌های ایرانی
    val commonCredentials = listOf(
        "admin" to "admin",
        "admin" to "1234",
        "admin" to "password",
        "admin" to "12345",
        "root" to "admin",
        "root" to "root",
        "user" to "user",
        "admin" to "irancell",
        "admin" to "mci",
        "admin" to "tn"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("پنل مودم") },
                actions = {
                    // ✅ دکمه پاک کردن کش (حل مشکل ۳)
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
                    // ✅ دکمه تلاش مجدد (حل مشکل ۳)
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
                            // ✅ حل مشکل ۱: نمایش لودینگ
                            override fun onPageStarted(
                                view: WebView?, url: String?, favicon: Bitmap?
                            ) {
                                isLoading = true
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                isLoading = false
                                loadError = "❌ خطا در اتصال به مودم\n" +
                                        "اطمینان حاصل کنید به وای‌فای مودم متصل هستید"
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
                    CircularProgressIndicator()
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
                        Text(
                            error,
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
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
                // ✅ حل مشکل ۳: ذخیره credentials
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
    // ✅ حل مشکل ۴: دکمه نمایش رمز
    var passwordVisible by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("ورود به پنل مودم") },
        text = {
            // ✅ حل مشکل ۲: fillMaxWidth + scroll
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
                    modifier = Modifier.fillMaxWidth() // ✅ اصلاح شد
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("رمز عبور") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible)
                        VisualTransformation.None
                    else
                        PasswordVisualTransformation(), // ✅ ستاره‌ای
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Default.VisibilityOff
                                else Icons.Default.Visibility, // ✅ دکمه 👁️
                                contentDescription = if (passwordVisible) "مخفی" else "نمایش"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth() // ✅ اصلاح شد
                )

                // ✅ چیپ‌های رمزهای رایج (حل مشکل ۳)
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
