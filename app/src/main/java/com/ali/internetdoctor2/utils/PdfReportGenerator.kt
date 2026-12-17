package com.ali.internetdoctor2.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.ali.internetdoctor2.data.DiagnosisResult
import com.ali.internetdoctor2.data.HistoryItem
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object PdfReportGenerator {

    fun generateReport(
        context: Context,
        result: DiagnosisResult,
        history: List<HistoryItem>,
        language: String = "fa"
    ): File? {
        return try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val paint = Paint().apply {
                color = Color.BLACK
                textSize = 14f
                isAntiAlias = true
            }

            val titlePaint = Paint().apply {
                color = Color.parseColor("#0066CC")
                textSize = 22f
                isFakeBoldText = true
                isAntiAlias = true
            }

            val headerPaint = Paint().apply {
                color = Color.parseColor("#0066CC")
                textSize = 16f
                isFakeBoldText = true
                isAntiAlias = true
            }

            var yPosition = 50f
            val margin = 40f
            val lineHeight = 25f

            // عنوان
            val title = if (language == "fa") "گزارش تست اینترنت" else "Internet Test Report"
            canvas.drawText(title, margin, yPosition, titlePaint)
            yPosition += 40f

            // تاریخ
            val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale(language))
            val dateText = if (language == "fa") "تاریخ: ${dateFormat.format(Date())}" else "Date: ${dateFormat.format(Date())}"
            canvas.drawText(dateText, margin, yPosition, paint)
            yPosition += 40f

            // خط جداکننده
            canvas.drawLine(margin, yPosition, 555f, yPosition, Paint().apply {
                color = Color.GRAY
                strokeWidth = 2f
            })
            yPosition += 30f

            // نتایج تست فعلی
            val currentTestTitle = if (language == "fa") "نتایج تست فعلی:" else "Current Test Results:"
            canvas.drawText(currentTestTitle, margin, yPosition, headerPaint)
            yPosition += 30f

            result.quality?.let { quality ->
                val items = if (language == "fa") {
                    listOf(
                        "Ping: ${quality.pingMs} ms",
                        "Jitter: ${quality.jitterMs} ms",
                        "Download: ${quality.downloadSpeedMbps} Mbps",
                        "Upload: ${quality.uploadSpeedMbps} Mbps",
                        "Packet Loss: ${quality.packetLossPercent}%",
                        "Signal: ${quality.signalStrengthDbm} dBm"
                    )
                } else {
                    listOf(
                        "Ping: ${quality.pingMs} ms",
                        "Jitter: ${quality.jitterMs} ms",
                        "Download: ${quality.downloadSpeedMbps} Mbps",
                        "Upload: ${quality.uploadSpeedMbps} Mbps",
                        "Packet Loss: ${quality.packetLossPercent}%",
                        "Signal: ${quality.signalStrengthDbm} dBm"
                    )
                }

                items.forEach { item ->
                    canvas.drawText("• $item", margin + 10f, yPosition, paint)
                    yPosition += lineHeight
                }
            }

            yPosition += 20f

            // وضعیت سلامت
            val statusTitle = if (language == "fa") "Status:" else "Status:"
            val statusText = if (language == "fa") {
                if (result.isHealthy) "✅ سالم" else "⚠️ مشکل detected"
            } else {
                if (result.isHealthy) "✅ Healthy" else "⚠️ Issues Detected"
            }
            canvas.drawText("$statusTitle $statusText", margin, yPosition, paint)
            yPosition += 40f

            // خلاصه
            val summaryTitle = if (language == "fa") "Summary:" else "Summary:"
            canvas.drawText(summaryTitle, margin, yPosition, headerPaint)
            yPosition += 25f

            val summaryLines = result.summary.split("\n")
            summaryLines.forEach { line ->
                canvas.drawText(line, margin + 10f, yPosition, paint)
                yPosition += lineHeight
            }

            yPosition += 30f

            // تاریخچه (۵ تست آخر)
            if (history.isNotEmpty()) {
                val historyTitle = if (language == "fa") "History (Last 5):" else "History (Last 5):"
                canvas.drawText(historyTitle, margin, yPosition, headerPaint)
                yPosition += 30f

                val recentHistory = history.take(5)
                recentHistory.forEachIndexed { index, item ->
                    val historyText = "${index + 1}. Ping: ${item.pingMs}ms | DL: ${item.downloadSpeed}Mbps | ${dateFormat.format(Date(item.timestamp))}"
                    canvas.drawText(historyText, margin + 10f, yPosition, paint)
                    yPosition += lineHeight
                }
            }

            // فوتر
            yPosition = 800f
            val footerText = "Internet Doctor 2 - Network Test Report"
            val footerPaint = Paint().apply {
                color = Color.GRAY
                textSize = 10f
                isAntiAlias = true
            }
            canvas.drawText(footerText, margin, yPosition, footerPaint)

            pdfDocument.finishPage(page)

            // ✅ ذخیره در cacheDir (بدون نیاز به مجوز)
            val cacheDir = context.cacheDir
            val fileName = "InternetDoctor_Report_${System.currentTimeMillis()}.pdf"
            val file = File(cacheDir, fileName)

            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()

            file
        } catch (e: Exception) {
            null
        }
    }

    // ✅ متد جدید برای اشتراک‌گذاری PDF
    fun sharePdf(context: Context, file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری PDF"))
        } catch (e: Exception) {
            // اگر FileProvider کار نکرد، از روش ساده‌تر استفاده کن
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(
                    android.net.Uri.fromFile(file),
                    "application/pdf"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "مشاهده PDF"))
        }
    }
}
