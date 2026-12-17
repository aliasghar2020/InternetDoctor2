package com.ali.internetdoctor2.ui.screens

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModemWebViewScreen(gatewayUrl: String) {
    Scaffold(topBar = { TopAppBar(title = { Text("پنل مودم") }) }) { paddingValues ->
        AndroidView(
            factory = { ctx -> 
                WebView(ctx).apply { 
                    webViewClient = WebViewClient()
                    settings.javaScriptEnabled = true
                    loadUrl(gatewayUrl) 
                } 
            }, 
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        )
    }
}
