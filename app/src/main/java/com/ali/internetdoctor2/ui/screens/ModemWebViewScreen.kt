package com.ali.internetdoctor2.ui.screens

import android.webkit.HttpAuthHandler
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModemWebViewScreen(gatewayUrl: String) {
    var showLoginDialog by remember { mutableStateOf(false) }
    var authHandler by remember { mutableStateOf<HttpAuthHandler?>(null) }
    var authHost by remember { mutableStateOf("مودم") }

    Scaffold(topBar = { TopAppBar(title = { Text("پنل مودم") }) }) { paddingValues ->
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    webViewClient = object : WebViewClient() {
                        override fun onReceivedHttpAuthRequest(
                            view: WebView?,
                            handler: HttpAuthHandler?,
                            host: String?,
                            realm: String?
                        ) {
                            authHandler = handler
                            authHost = host ?: "مودم"
                            showLoginDialog = true
                        }
                    }
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    loadUrl(gatewayUrl)
                }
            },
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        )
    }

    if (showLoginDialog) {
        LoginDialog(
            host = authHost,
            onLogin = { username, password ->
                authHandler?.proceed(username, password)
                showLoginDialog = false
            },
            onCancel = {
                authHandler?.cancel()
                showLoginDialog = false
            }
        )
    }
}

@Composable
fun LoginDialog(
    host: String,
    onLogin: (String, String) -> Unit,
    onCancel: () -> Unit
) {
    var username by remember { mutableStateOf("admin") }
    var password by remember { mutableStateOf("admin") }

    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("ورود به پنل مودم") },
        text = {
            Column {
                Text("نام کاربری و رمز عبور مودم ($host) را وارد کنید:")
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("نام کاربری") },
                    singleLine = true,
                    modifier = Modifier.fillMaxSize()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("رمز عبور") },
                    singleLine = true,
                    modifier = Modifier.fillMaxSize()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onLogin(username, password) }
            ) {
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
