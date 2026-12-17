package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

data class GuideItem(val title: String, val description: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideScreen(navController: NavController) {
    val guideItems = listOf(
        GuideItem(
            title = "پینگ (Ping) و جیتر (Jitter) چیست؟",
            description = "پینگ زمان رفت و برگشت داده به سرور است (هرچه کمتر، بهتر). جیتر میزان نوسان پینگ است. جیتر بالا باعث لگ در بازی‌ها و تماس‌های تصویری می‌شود.",
            icon = Icons.Default.Info
        ),
        GuideItem(
            title = "افت بسته (Packet Loss)",
            description = "زمانی رخ می‌دهد که داده‌ها در مسیر گم شوند. حتی ۱٪ افت بسته می‌تواند باعث قطعی لحظه‌ای اینترنت یا خش‌خش در تماس‌ها شود. معمولاً ناشی از نویز خط یا تداخل وای‌فای است.",
            icon = Icons.Default.Wifi
        ),
        GuideItem(
            title = "بهترین کانال وای‌فای (۲.۴ گیگاهرتز)",
            description = "در باند ۲.۴ گیگاهرتز، فقط کانال‌های ۱، ۶ و ۱۱ با هم تداخل ندارند. اگر سیگنال همسایه‌ها قوی است، مودم خود را روی یکی از این سه کانال تنظیم کنید.",
            icon = Icons.Default.Lightbulb
        ),
        GuideItem(
            title = "باند ۵ گیگاهرتز در مقابل ۲.۴ گیگاهرتز",
            description = "باند ۵ گیگاهرتز سرعت بالاتر و تداخل کمتری دارد، اما برد آن کوتاه‌تر است و از دیوارها به سختی عبور می‌کند. برای فواصل نزدیک، ۵ گیگاهرتز بهترین انتخاب است.",
            icon = Icons.Default.Lightbulb
        ),
        GuideItem(
            title = "نکات فیزیکی برای بهبود سیگنال",
            description = "مودم را در مرکز خانه، روی ارتفاع (مثلاً روی میز) و دور از وسایل الکترونیکی بزرگ (مثل یخچال، مایکروویو یا تلفن بی‌سیم) قرار دهید.",
            icon = Icons.Default.Info
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("راهنما و نکات مودم") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(guideItems) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            item {
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
