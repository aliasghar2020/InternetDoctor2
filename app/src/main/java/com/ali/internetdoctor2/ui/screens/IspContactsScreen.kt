package com.ali.internetdoctor2.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ali.internetdoctor2.ui.theme.*

data class IspContact(
    val name: String,
    val phone: String,
    val support: String,
    val website: String,
    val type: String
)

object IspContactsList {
    val contacts = listOf(
        IspContact("همراه اول (MCI)", "9990", "09901000000", "https://mci.ir", "موبایل"),
        IspContact("ایرانسل (Irancell)", "700", "09377000000", "https://irancell.ir", "موبایل"),
        IspContact("رایتل (Rightel)", "200", "09202000000", "https://rightel.ir", "موبایل"),
        IspContact("شاتل (Shatel)", "91000000", "021-91000000", "https://shatel.ir", "ADSL/VDSL/فیبر"),
        IspContact("آسیاتک (Asiatech)", "1544", "021-1544", "https://asiatech.ir", "ADSL/VDSL"),
        IspContact("پارس آنلاین", "1525", "021-1525", "https://parsonline.com", "ADSL/VDSL"),
        IspContact("های‌وب (HiWeb)", "1580", "021-1580", "https://hiweb.ir", "ADSL/VDSL/فیبر"),
        IspContact("مبین‌نت (Mobinnet)", "1555", "021-1555", "https://mobinnet.ir", "TD-LTE"),
        IspContact("ایرانسل TD-LTE", "700", "09377000000", "https://irancell.ir", "TD-LTE"),
        IspContact("پیشگامان", "1545", "021-1545", "https://pishgaman.net", "ADSL"),
        IspContact("فرست‌نت", "1578", "021-1578", "https://firstnet.ir", "ADSL/VDSL"),
        IspContact("زرین‌نت", "1579", "021-1579", "https://zarinnet.com", "ADSL/VDSL")
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IspContactsScreen(navController: NavController) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }

    val filteredContacts = IspContactsList.contacts.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
        it.type.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Phone, null, tint = AppColors.Primary)
                        Spacer(Modifier.width(8.dp))
                        Text("تماس با ISP", fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // هدر
            AnimatedCard(index = 0) {
                GradientCard(
                    gradient = AppGradients.SuccessGradient,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "📞 شماره تماس ISP ها",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "برای گزارش مشکل اینترنت با اپراتور خود تماس بگیرید",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                }
            }

            // جستجو
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("جستجوی ISP...") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Call, null) }
            )

            // لیست ISP ها
            filteredContacts.forEachIndexed { index, contact ->
                AnimatedCard(index = index + 1) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconBadge(
                                    icon = Icons.Default.Phone,
                                    backgroundColor = AppColors.Primary,
                                    iconColor = AppColors.Primary,
                                    size = 40.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        contact.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        contact.type,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            
                            // دکمه تماس
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_DIAL).apply {
                                            data = Uri.parse("tel:${contact.phone}")
                                        }
                                        context.startActivity(intent)
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = AppShapes.ButtonShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Success)
                                ) {
                                    Icon(Icons.Default.Call, null, tint = Color.White)
                                    Spacer(Modifier.width(4.dp))
                                    Text(contact.phone, color = Color.White)
                                }

                                OutlinedButton(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_VIEW).apply {
                                            data = Uri.parse(contact.website)
                                        }
                                        context.startActivity(intent)
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = AppShapes.ButtonShape
                                ) {
                                    Icon(Icons.Default.Language, null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("سایت")
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}
