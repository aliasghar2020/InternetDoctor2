package com.ali.internetdoctor2.utils

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import com.ali.internetdoctor2.data.DiagnosisResult
import com.ali.internetdoctor2.data.HistoryItem
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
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

            val paint = Paint().apply { color = Color.BLACK; textSize = 14f; isAntiAlias = true }
            val titlePaint = Paint().apply { color = Color.parseColor("#0066CC"); textSize = 22f; isFakeBoldText = true; isAntiAlias = true }
            val headerPaint = Paint().apply { color = Color.parseColor("#0066CC"); textSize = 16f; isFakeBoldText = true; isAntiAlias = true }

            var y = 50f
            val margin = 40f
            val lineH = 25f

            canvas.drawText("Internet Test Report", margin, y, titlePaint)
            y += 40f
            val df = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.ENGLISH)
            canvas.drawText("Date: ${df.format(Date())}", margin, y, paint)
            y += 40f
            canvas.drawLine(margin, y, 555f, y, Paint().apply { color = Color.GRAY; strokeWidth = 2f })
            y += 30f

            canvas.drawText("Current Test Results:", margin, y, headerPaint)
            y += 30f
            result.quality?.let { q ->
                listOf(
                    "Ping: ${q.pingMs} ms",
                    "Jitter: ${q.jitterMs} ms",
                    "Download: ${q.downloadSpeedMbps} Mbps",
                    "Upload: ${q.uploadSpeedMbps} Mbps",
                    "Packet Loss: ${q.packetLossPercent}%",
                    "Signal: ${q.signalStrengthDbm} dBm"
                ).forEach {
                    canvas.drawText("  - $it", margin + 10f, y, paint); y += lineH
                }
            }
            y += 20f
            val status = if (result.isHealthy) "Status: HEALTHY" else "Status: ISSUES DETECTED"
            canvas.drawText(status, margin, y, paint); y += 40f

            canvas.drawText("Summary:", margin, y, headerPaint); y += 25f
            result.summary.split("\n").forEach {
                canvas.drawText(it, margin + 10f, y, paint); y += lineH
            }
            y += 30f

            if (history.isNotEmpty()) {
                canvas.drawText("History (Last 5):", margin, y, headerPaint); y += 30f
                history.take(5).forEachIndexed { i, item ->
                    canvas.drawText("${i + 1}. Ping: ${item.pingMs}ms | DL: ${item.downloadSpeed}Mbps | ${df.format(Date(item.timestamp))}", margin + 10f, y, paint)
                    y += lineH
                }
            }

            canvas.drawText("Internet Doctor - Network Test Report", margin, 800f, Paint().apply { color = Color.GRAY; textSize = 10f; isAntiAlias = true })
            pdfDocument.finishPage(page)

            val file = File(context.cacheDir, "InternetDoctor_Report_${System.currentTimeMillis()}.pdf")
            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()
            file
        } catch (e: Exception) {
            null
        }
    }

    // ✅ ذخیره در پوشه Downloads (بدون نیاز به مجوز در اندروید 10+)
    fun saveToDownloads(context: Context, sourceFile: File): Boolean {
        return try {
            val fileName = "InternetDoctor_Report_${System.currentTimeMillis()}.pdf"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return false
                resolver.openOutputStream(uri)?.use { out: OutputStream ->
                    sourceFile.inputStream().use { it.copyTo(out) }
                }
            } else {
                val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                sourceFile.copyTo(File(dir, fileName), overwrite = true)
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    fun sharePdf(context: Context, file: File) {
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share PDF"))
        } catch (e: Exception) {
            Toast.makeText(context, "Share error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
