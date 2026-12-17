package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ali.internetdoctor2.viewmodel.MainViewModel
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottomAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStartAxis
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChartScreen(viewModel: MainViewModel, navController: NavController) {
    val history by viewModel.history.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("نمودار روند کیفیت") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("هنوز داده‌ای برای نمایش وجود ندارد")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                // --- نمودار پینگ ---
                Text("روند پینگ (ms)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                
                val pingModelProducer = remember { CartesianChartModelProducer() }
                LaunchedEffect(history) {
                    pingModelProducer.runTransaction {
                        lineSeries {
                            series(history.reversed().mapIndexed { index, item -> 
                                index.toFloat() to item.pingMs.toFloat() 
                            })
                        }
                    }
                }
                
                CartesianChartHost(
                    chart = rememberCartesianChart(
                        rememberLineCartesianLayer(lines = listOf(rememberLine())),
                        startAxis = rememberStartAxis(),
                        bottomAxis = rememberBottomAxis()
                    ),
                    modelProducer = pingModelProducer,
                    modifier = Modifier.fillMaxWidth().height(200.dp)
                )

                Spacer(Modifier.height(24.dp))
                
                // --- نمودار جیتر ---
                Text("روند جیتر (ms)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                
                val jitterModelProducer = remember { CartesianChartModelProducer() }
                LaunchedEffect(history) {
                    jitterModelProducer.runTransaction {
                        lineSeries {
                            series(history.reversed().mapIndexed { index, item -> 
                                index.toFloat() to item.jitterMs.toFloat() 
                            })
                        }
                    }
                }
                
                CartesianChartHost(
                    chart = rememberCartesianChart(
                        rememberLineCartesianLayer(lines = listOf(rememberLine())),
                        startAxis = rememberStartAxis(),
                        bottomAxis = rememberBottomAxis()
                    ),
                    modelProducer = jitterModelProducer,
                    modifier = Modifier.fillMaxWidth().height(200.dp)
                )

                Spacer(Modifier.height(24.dp))
                
                // --- نمودار سرعت ---
                Text("روند سرعت دانلود (Mbps)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                
                val speedModelProducer = remember { CartesianChartModelProducer() }
                LaunchedEffect(history) {
                    speedModelProducer.runTransaction {
                        lineSeries {
                            series(history.reversed().mapIndexed { index, item -> 
                                index.toFloat() to item.downloadSpeed.toFloat() 
                            })
                        }
                    }
                }
                
                CartesianChartHost(
                    chart = rememberCartesianChart(
                        rememberLineCartesianLayer(lines = listOf(rememberLine())),
                        startAxis = rememberStartAxis(),
                        bottomAxis = rememberBottomAxis()
                    ),
                    modelProducer = speedModelProducer,
                    modifier = Modifier.fillMaxWidth().height(200.dp)
                )
            }
        }
    }
}
