package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ali.internetdoctor2.viewmodel.MainViewModel

@Composable
fun MainScreen(viewModel: MainViewModel, navController: NavController) {
    Scaffold(topBar = { TopAppBar(title = { Text("دکتر اینترنت ۲") }) }) { paddingValues ->
        Box(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.BugReport, "Icon", modifier = Modifier.size(100.dp))
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { 
                        viewModel.diagnoseNetwork()
                        navController.navigate("result") 
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("شروع تشخیص خط و مودم")
                }
            }
        }
    }
}
