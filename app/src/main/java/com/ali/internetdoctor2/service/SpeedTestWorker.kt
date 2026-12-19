package com.ali.internetdoctor2.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ali.internetdoctor2.MainActivity
import com.ali.internetdoctor2.R
import com.ali.internetdoctor2.data.HistoryItem
import com.ali.internetdoctor2.data.HistoryRepository
import com.ali.internetdoctor2.diagnosis.ProblemAnalyzer

class SpeedTestWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        const val WORK_NAME = "speed_test_worker"
        const val CHANNEL_ID = "speed_test_channel"
        const val NOTIFICATION_ID = 2001
    }

    override suspend fun doWork(): Result {
        return try {
            val analyzer = ProblemAnalyzer(applicationContext)
            val historyRepo = HistoryRepository(applicationContext)

            // اجرای تست
            val result = analyzer.analyzeNetwork()

            // ذخیره در تاریخچه
            result.quality?.let { q ->
                historyRepo.addItem(
                    HistoryItem(
                        id = System.currentTimeMillis(),
                        pingMs = q.pingMs,
                        downloadSpeed = q.downloadSpeedMbps,
                        uploadSpeed = q.uploadSpeedMbps,
                        packetLoss = q.packetLossPercent,
                        signalDbm = q.signalStrengthDbm,
                        jitterMs = q.jitterMs,
                        isHealthy = result.isHealthy,
                        timestamp = result.timestamp
                    )
                )
            }

            // ارسال نوتیفیکیشن
            showNotification(result)

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private fun showNotification(result: com.ali.internetdoctor2.data.DiagnosisResult) {
        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // ایجاد کانال
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "تست خودکار سرعت",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "اعلام نتایج تست خودکار اینترنت"
                enableVibration(false)
                setSound(null, null)
            }
            nm.createNotificationChannel(channel)
        }

        // محتوای نوتیفیکیشن
        val quality = result.quality
        val title = if (result.isHealthy) "✅ اینترنت سالم است" else "⚠️ مشکل اینترنت شناسایی شد"
        val text = buildString {
            if (quality != null) {
                append("📊 پینگ: ${quality.pingMs}ms\n")
                append("⬇️ دانلود: ${quality.downloadSpeedMbps} Mbps\n")
                if (quality.uploadSpeedMbps > 0) {
                    append("⬆️ آپلود: ${quality.uploadSpeedMbps} Mbps\n")
                }
                append("📶 سیگنال: ${quality.signalStrengthDbm} dBm\n")
                append("📉 افت بسته: ${quality.packetLossPercent}%")
                if (!result.isHealthy) {
                    append("\n\n⚠️ نیاز به بررسی - برنامه را باز کنید")
                }
            }
        }

        // Intent برای باز کردن برنامه
        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // ساخت نوتیفیکیشن
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        nm.notify(NOTIFICATION_ID, notification)
    }
}
