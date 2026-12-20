package com.ali.internetdoctor2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ali.internetdoctor2.diagnosis.AiDiagnosis
import com.ali.internetdoctor2.diagnosis.Severity
import com.ali.internetdoctor2.ui.theme.*

@Composable
fun AiDiagnosisCard(diagnosis: AiDiagnosis, index: Int) {
    var expanded by remember { mutableStateOf(false) }

    val (containerColor, iconColor, icon) = when (diagnosis.severity) {
        Severity.CRITICAL -> Triple(Color(0xFFFFEBEE), Color(0xFFD32F2F), Icons.Default.PublishedWithChanges)
        Severity.HIGH -> Triple(Color(0xFFFFF3E0), Color(0xFFE65100), Icons.Default.Warning)
        Severity.MEDIUM -> Triple(Color(0xFFFFF9C4), Color(0xFF856404), Icons.Default.Info)
        Severity.LOW -> Triple(Color(0xFFE3F2FD), Color(0xFF1976D2), Icons.Default.Lightbulb)
        Severity.NONE -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), Icons.Default.CheckCircle)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.CardShape,
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = iconColor, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    diagnosis.problem,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = iconColor,
                    modifier = Modifier.weight(1f)
                )
                // Badge اطمینان
                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .height(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "${diagnosis.confidence}%",
                        color = iconColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                "🔍 علت: ${diagnosis.cause}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { expanded = !expanded }) {
                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    null,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    if (expanded) "بستن راه‌حل‌ها" else "نمایش ${diagnosis.solutions.size} راه‌حل",
                    color = iconColor,
                    fontSize = 13.sp
                )
            }

            if (expanded) {
                Spacer(Modifier.height(4.dp))
                diagnosis.solutions.forEachIndexed { i, solution ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            "${i + 1}.",
                            color = iconColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.width(24.dp)
                        )
                        Text(
                            solution,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
