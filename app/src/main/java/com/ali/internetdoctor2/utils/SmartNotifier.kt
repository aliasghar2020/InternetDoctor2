package com.ali.internetdoctor2.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.ali.internetdoctor2.MainActivity
import com.ali.internetdoctor2.R

object SmartNotifier {

    private const val CHANNEL_QUALITY = "quality_alerts"
    private const val CHANNEL_GENERAL = "general_alerts"
    private const val CHANNEL_STATS = "stats_reports"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // ✅ کانال هشدار کیفیت
            val qualityChannel = NotificationChannel(
                CHANNEL_QUALITY,
                "هشدارهای کیفیت",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "اعلان در صورت افت کیفیت اینترنت"
                enableLights(true)
                enableVibration(true)
                setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), null)
            }
            manager.createNotificationChannel(qualityChannel)

            // ✅ کانال عمومی
            val generalChannel = NotificationChannel(
                CHANNEL_GENERAL,
                "اعلان‌های عمومی",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "اعلان‌های عمومی برنامه"
            }
            manager.createNotificationChannel(generalChannel)

            // ✅ کانال گزارش
            val statsChannel = NotificationChannel(
                CHANNEL_STATS,
                "گزارش‌های هفتگی",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "گزارش‌های هفتگی عملکرد"
            }
            manager.createNotificationChannel(statsChannel)
        }
    }

    // ✅ اعلان افت کیفیت
    fun notifyQualityDrop(
        context: Context,
        reason: String,
        pingMs: Long = 0,
        downloadMbps: Double = 0.0,
        packetLoss: Double = 0.0
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
                PendingIntent.FLAG_IMMUTABLE else PendingIntent.FLAG_UPDATE_CURRENT
        )

        val message = buildString {
            append(reason)
            if (pingMs > 0) append("\n⏱️ پینگ: ${pingMs}ms")
            if (downloadMbps > 0) append("\n📥 دانلود: ${String.format("%.1f", downloadMbps)} Mbps")
            if (packetLoss > 0) append("\n📉 افت بسته: ${String.format("%.1f", packetLoss)}%")
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_QUALITY)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("⚠️ افت کیفیت اینترنت!")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(1001, notification)
    }

    // ✅ اعلان بازگشت به حالت عادی
    fun notifyQualityRestored(context: Context) {
        val notification = NotificationCompat.Builder(context, CHANNEL_QUALITY)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("✅ اینترنت به حالت عادی برگشت")
            .setContentText("کیفیت اتصال شما بهبود یافت")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(1002, notification)
    }

    // ✅ اعلان گزارش هفتگی
    fun notifyWeeklyReport(
        context: Context,
        totalTests: Int,
        healthPercentage: Int,
        avgDownload: Double
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_dashboard", true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
                PendingIntent.FLAG_IMMUTABLE else PendingIntent.FLAG_UPDATE_CURRENT
        )

        val message = buildString {
            append("📊 گزارش هفتگی شما:\n")
            append("• تعداد تست: $totalTests\n")
            append("• سلامت: $healthPercentage%\n")
            append("• میانگین دانلود: ${String.format("%.1f", avgDownload)} Mbps")
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_STATS)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("📈 گزارش هفتگی اینترنت")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(1003, notification)
    }

    // ✅ اعلان achievement
    fun notifyAchievement(
        context: Context,
        title: String,
        description: String,
        emoji: String
    ) {
        val notification = NotificationCompat.Builder(context, CHANNEL_GENERAL)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("$emoji $title")
            .setContentText(description)
            .setStyle(NotificationCompat.BigTextStyle().bigText(description))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(1004, notification)
    }
}
