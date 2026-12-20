package com.ali.internetdoctor2.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.ali.internetdoctor2.data.DiagnosisResult
import com.ali.internetdoctor2.data.LineQuality
import java.io.File
import java.io.FileOutputStream

object ResultImageGenerator {

    private const val WIDTH = 1080
    private const val HEIGHT = 1350

    /**
     * ✅ ✅ ✅ ساخت تصویر زیبا از نتایج تست (مناسب اینستاگرام)
     */
    fun generateResultImage(context: Context, result: DiagnosisResult): File? {
        return try {
            val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val quality = result.quality
            val score = calculateScore(quality)
            val isHealthy = result.isHealthy

            // ✅ پس‌زمینه گرادیان
            drawBackground(canvas, isHealthy)

            // ✅ هدر
            drawHeader(canvas)

            // ✅ گیج امتیاز
            drawScoreGauge(canvas, score, isHealthy)

            // ✅ کارت‌های آماری
            if (quality != null) {
                drawMetricCards(canvas, quality)
            }

            // ✅ وضعیت اتصال
            drawConnectionStatus(canvas, result)

            // ✅ فوتر
            drawFooter(canvas)

            // ✅ ذخیره در cache
            val file = File(context.cacheDir, "internet_doctor_result_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bitmap.recycle()
            file
        } catch (e: Exception) {
            null
        }
    }

    /**
     * ✅ اشتراک‌گذاری تصویر
     */
    fun shareImage(context: Context, file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "نتایج تست اینترنت")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "📊 نتایج تست اینترنت من با دکتر اینترنت\n\n" +
                    "🔗 این اپلیکیشن را دانلود کنید"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری در:"))
        } catch (e: Exception) {
            // fallback: ذخیره در گالری
            saveToGallery(context, file)
        }
    }

    private fun saveToGallery(context: Context, file: File) {
        try {
            val values = android.content.ContentValues().apply {
                put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, file.name)
                put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(android.provider.MediaStore.Images.Media.RELATIVE_PATH, "Pictures/InternetDoctor")
            }
            val uri = context.contentResolver.insert(
                android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values
            )
            uri?.let {
                context.contentResolver.openOutputStream(it)?.use { out ->
                    file.inputStream().copyTo(out)
                }
            }
        } catch (e: Exception) { }
    }

    // ✅ ✅ ✅ پس‌زمینه گرادیان
    private fun drawBackground(canvas: Canvas, isHealthy: Boolean) {
        val paint = Paint()
        val colors: IntArray
        val positions: FloatArray

        if (isHealthy) {
            colors = intArrayOf(
                Color.parseColor("#00C853"),
                Color.parseColor("#009688"),
                Color.parseColor("#0066CC")
            )
            positions = floatArrayOf(0f, 0.5f, 1f)
        } else {
            colors = intArrayOf(
                Color.parseColor("#FF5252"),
                Color.parseColor("#FF7043"),
                Color.parseColor("#D32F2F")
            )
            positions = floatArrayOf(0f, 0.5f, 1f)
        }

        paint.shader = LinearGradient(
            0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(),
            colors, positions, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), paint)

        // ✅ الگوی دایره‌ای تزئینی
        val decorPaint = Paint().apply {
            color = Color.argb(20, 255, 255, 255)
            style = Paint.Style.FILL
        }
        canvas.drawCircle(WIDTH.toFloat(), 0f, 300f, decorPaint)
        canvas.drawCircle(0f, HEIGHT.toFloat(), 250f, decorPaint)
        canvas.drawCircle(WIDTH.toFloat(), HEIGHT.toFloat(), 180f, decorPaint)
    }

    // ✅ ✅ ✅ هدر
    private fun drawHeader(canvas: Canvas) {
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 52f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("🌐 دکتر اینترنت", WIDTH / 2f, 100f, titlePaint)

        val subtitlePaint = Paint().apply {
            color = Color.argb(220, 255, 255, 255)
            textSize = 28f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("نتایج تست سرعت اینترنت", WIDTH / 2f, 150f, subtitlePaint)

        val datePaint = Paint().apply {
            color = Color.argb(180, 255, 255, 255)
            textSize = 22f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        val dateFormat = java.text.SimpleDateFormat("yyyy/MM/dd HH:mm", java.util.Locale.getDefault())
        canvas.drawText(dateFormat.format(System.currentTimeMillis()), WIDTH / 2f, 195f, datePaint)
    }

    // ✅ ✅ ✅ گیج امتیاز
    private fun drawScoreGauge(canvas: Canvas, score: Int, isHealthy: Boolean) {
        val centerX = WIDTH / 2f
        val centerY = 420f
        val radius = 180f

        // دایره پس‌زمینه
        val bgPaint = Paint().apply {
            color = Color.argb(60, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 28f
            isAntiAlias = true
        }
        canvas.drawCircle(centerX, centerY, radius, bgPaint)

        // قوس امتیاز
        val arcPaint = Paint().apply {
            color = if (isHealthy) Color.parseColor("#00E676") else Color.parseColor("#FFEB3B")
            style = Paint.Style.STROKE
            strokeWidth = 28f
            strokeCap = Paint.Cap.ROUND
            isAntiAlias = true
        }
        val rect = RectF(centerX - radius, centerY - radius, centerX + radius, centerY + radius)
        val sweepAngle = (score / 100f) * 360f
        canvas.drawArc(rect, -90f, sweepAngle, false, arcPaint)

        // عدد امتیاز
        val scorePaint = Paint().apply {
            color = Color.WHITE
            textSize = 110f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("$score", centerX, centerY + 30f, scorePaint)

        // /100
        val outOfPaint = Paint().apply {
            color = Color.argb(200, 255, 255, 255)
            textSize = 32f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("/100", centerX, centerY + 80f, outOfPaint)

        // برچسب کیفیت
        val labelPaint = Paint().apply {
            color = Color.WHITE
            textSize = 36f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val label = when {
            score >= 80 -> "🏆 عالی"
            score >= 60 -> "👍 خوب"
            score >= 40 -> "⚠️ متوسط"
            else -> "❌ ضعیف"
        }
        canvas.drawText(label, centerX, centerY + radius + 60f, labelPaint)
    }

    // ✅ ✅ ✅ کارت‌های آماری
    private fun drawMetricCards(canvas: Canvas, quality: LineQuality) {
        val metrics = listOf(
            Triple("⏱", "پینگ", "${quality.pingMs} ms"),
            Triple("📥", "دانلود", "${String.format("%.1f", quality.downloadSpeedMbps)} Mbps"),
            Triple("📤", "آپلود", if (quality.uploadSpeedMbps > 0) "${String.format("%.1f", quality.uploadSpeedMbps)} Mbps" else "-"),
            Triple("📶", "سیگنال", "${quality.signalStrengthDbm} dBm"),
            Triple("📉", "افت بسته", "${String.format("%.1f", quality.packetLossPercent)}%"),
            Triple("📊", "جیتر", "${quality.jitterMs} ms")
        )

        val cardWidth = 480f
        val cardHeight = 180f
        val gap = 40f
        val startX = (WIDTH - (cardWidth * 2 + gap)) / 2f
        val startY = 700f

        metrics.forEachIndexed { index, (icon, label, value) ->
            val col = index % 2
            val row = index / 2
            val left = startX + col * (cardWidth + gap)
            val top = startY + row * (cardHeight + 30f)

            // کارت
            val cardPaint = Paint().apply {
                color = Color.argb(70, 255, 255, 255)
                isAntiAlias = true
            }
            canvas.drawRoundRect(RectF(left, top, left + cardWidth, top + cardHeight), 24f, 24f, cardPaint)

            // آیکون + برچسب
            val labelPaint = Paint().apply {
                color = Color.argb(220, 255, 255, 255)
                textSize = 30f
                isAntiAlias = true
            }
            canvas.drawText("$icon $label", left + 24f, top + 55f, labelPaint)

            // مقدار
            val valuePaint = Paint().apply {
                color = Color.WHITE
                textSize = 48f
                isAntiAlias = true
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(value, left + 24f, top + 130f, valuePaint)
        }
    }

    // ✅ ✅ ✅ وضعیت اتصال
    private fun drawConnectionStatus(canvas: Canvas, result: DiagnosisResult) {
        val y = 1230f
        val paint = Paint().apply {
            color = Color.argb(200, 255, 255, 255)
            textSize = 26f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        // استخراج نوع اتصال از summary
        val firstLine = result.summary.lineSequence().firstOrNull { it.contains("نوع اتصال") } ?: ""
        val status = firstLine.substringAfter("•", "").trim()
        canvas.drawText(if (status.isNotEmpty()) status else "📡 وضعیت اتصال", WIDTH / 2f, y, paint)
    }

    // ✅ ✅ ✅ فوتر
    private fun drawFooter(canvas: Canvas) {
        val paint = Paint().apply {
            color = Color.argb(180, 255, 255, 255)
            textSize = 24f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Internet Doctor 2 • دکتر اینترنت", WIDTH / 2f, HEIGHT - 30f, paint)
    }

    private fun calculateScore(q: LineQuality?): Int {
        if (q == null) return 0
        var score = 100
        score -= when {
            q.pingMs <= 50 -> 0
            q.pingMs <= 100 -> 10
            q.pingMs <= 200 -> 25
            q.pingMs <= 300 -> 40
            else -> 60
        }
        score -= when {
            q.downloadSpeedMbps >= 20 -> 0
            q.downloadSpeedMbps >= 10 -> 10
            q.downloadSpeedMbps >= 5 -> 20
            q.downloadSpeedMbps >= 1 -> 35
            else -> 50
        }
        score -= when {
            q.packetLossPercent <= 1 -> 0
            q.packetLossPercent <= 5 -> 15
            q.packetLossPercent <= 10 -> 30
            else -> 50
        }
        return score.coerceIn(0, 100)
    }
}
