package com.ali.internetdoctor2.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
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
                        "پینگ: ${quality.pingMs} ms",
                        "جیتر: ${quality.jitterMs} ms",
                        "سرعت دانلود: ${quality.downloadSpeedMbps} Mbps",
                        "سرعت آپلود: ${quality.uploadSpeedMbps} Mbps",
                        "افت بسته: ${quality.packetLossPercent}%",
                        "سیگنال: ${quality.signalStrengthDbm} dBm"
                    )
                } else {
                    listOf(
                        "Ping: ${quality.pingMs} ms",
                        "Jitter: ${quality.jitterMs} ms",
                        "Download Speed: ${quality.downloadSpeedMbps} Mbps",
                        "Upload Speed: ${quality.uploadSpeedMbps} Mbps",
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
            val statusTitle = if (language == "fa") "وضعیت:" else "Status:"
            val statusText = if (language == "fa") {
                if (result.isHealthy) "✅ سالم" else "⚠️ مشکل detected"
            } else {
                if (result.isHealthy) "✅ Healthy" else "⚠️ Issues Detected"
            }
            canvas.drawText("$statusTitle $statusText", margin, yPosition, paint)
            yPosition += 40f

            // خلاصه
            val summaryTitle = if (language == "fa") "خلاصه:" else "Summary:"
            canvas.drawText(summaryTitle, margin, yPosition, headerPaint)
            yPosition += 25f

            // تقسیم متن خلاصه به خطوط
            val summaryLines = result.summary.split("\n")
            summaryLines.forEach { line ->
                canvas.drawText(line, margin + 10f, yPosition, paint)
                yPosition += lineHeight
            }

            yPosition += 30f

            // تاریخچه (۵ تست آخر)
            if (history.isNotEmpty()) {
                val historyTitle = if (language == "fa") "تاریخچه (۵ تست آخر):" else "History (Last 5 Tests):"
                canvas.drawText(historyTitle, margin, yPosition, headerPaint)
                yPosition += 30f

                val recentHistory = history.take(5)
                recentHistory.forEachIndexed { index, item ->
                    val historyText = if (language == "fa") {
                        "${index + 1}. پینگ: ${item.pingMs}ms | دانلود: ${item.downloadSpeed}Mbps | ${dateFormat.format(Date(item.timestamp))}"
                    } else {
                        "${index + 1}. Ping: ${item.pingMs}ms | Download: ${item.downloadSpeed}Mbps | ${dateFormat.format(Date(item.timestamp))}"
                    }
                    canvas.drawText(historyText, margin + 10f, yPosition, paint)
                    yPosition += lineHeight
                }
            }

            // فوتر
            yPosition = 800f
            val footerText = if (language == "fa") "Internet Doctor 2 - گزارش تست اینترنت" else "Internet Doctor 2 - Network Test Report"
            val footerPaint = Paint().apply {
                color = Color.GRAY
                textSize = 10f
                isAntiAlias = true
            }
            canvas.drawText(footerText, margin, yPosition, footerPaint)

            pdfDocument.finishPage(page)

            // ذخیره فایل
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val fileName = "InternetDoctor_Report_${System.currentTimeMillis()}.pdf"
            val file = File(downloadsDir, fileName)

            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()

            file
        } catch (e: Exception) {
            null
        }
    }
}
