package com.ali.internetdoctor2.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.ali.internetdoctor2.MainActivity
import com.ali.internetdoctor2.R
import com.ali.internetdoctor2.data.HistoryItem
import com.ali.internetdoctor2.data.HistoryRepository
import com.ali.internetdoctor2.diagnosis.ProblemAnalyzer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AutoTestReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID = "auto_test_channel"
        const val NOTIFICATION_ID = 2001
    }

    override fun onReceive(context: Context, intent: Intent) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val analyzer = ProblemAnalyzer(context)
                val historyRepo = HistoryRepository(context)

                val result = analyzer.analyzeNetwork()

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

                showNotification(context, result)
            } catch (e: Exception) {
                // خطا را نادیده بگیر
            }
        }
    }

    private fun showNotification(context: Context, result: com.ali.internetdoctor2.data.DiagnosisResult) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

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

        val quality = result.quality
        val title = if (result.isHealthy) "✅ اینترنت سالم است" else "⚠️ مشکل اینترنت شناسایی شد"
        val text = buildString {
            if (quality != null) {
                append("📊 پینگ: ${quality.pingMs}ms\n")
                append("⬇️ دانلود: ${quality.downloadSpeedMbps} Mbps\n")
                if (quality.uploadSpeedMbps > 0) {
                    append("⬆️ آپلود: ${quality.uploadSpeedMbps} Mbps\n")
                }
                append("📶 سیگنال: ${quality.signalStrengthDbm} dBm")
                if (!result.isHealthy) {
                    append("\n\n⚠️ نیاز به بررسی")
                }
            }
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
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
