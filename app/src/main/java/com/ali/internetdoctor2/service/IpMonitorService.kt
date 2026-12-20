package com.ali.internetdoctor2.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.ali.internetdoctor2.MainActivity
import com.ali.internetdoctor2.R
import com.ali.internetdoctor2.network.IpInfoManager
import kotlinx.coroutines.*

class IpMonitorService : Service() {

    companion object {
        const val CHANNEL_ID = "ip_monitor_channel"
        const val NOTIFICATION_ID = 3001
        private var isRunning = false

        fun start(context: Context) {
            if (!isRunning) {
                val intent = Intent(context, IpMonitorService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, IpMonitorService::class.java)
            context.stopService(intent)
        }
    }

    private var job: Job? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        isRunning = true
        showNotification("مانیتورینگ IP فعال شد")

        job = CoroutineScope(Dispatchers.IO).launch {
            val ipInfoManager = IpInfoManager(this@IpMonitorService)
            var lastIp = ipInfoManager.getCachedIpInfo()?.ip

            while (isActive) {
                delay(60000) // هر ۱ دقیقه
                try {
                    val newIpInfo = ipInfoManager.getIpInfo()
                    if (lastIp != null && lastIp != newIpInfo.ip) {
                        showIpChangedNotification(lastIp, newIpInfo.ip)
                    }
                    lastIp = newIpInfo.ip
                } catch (e: Exception) {
                    // خطا را نادیده بگیر
                }
            }
        }

        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        job?.cancel()
        isRunning = false
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "مانیتورینگ IP",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "اعلان تغییر IP"
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private fun showNotification(message: String) {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("دکتر اینترنت")
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_launcher)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        startForeground(NOTIFICATION_ID, notification)
    }

    private fun showIpChangedNotification(oldIp: String, newIp: String) {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("⚠️ IP شما تغییر کرد!")
            .setContentText("از $oldIp به $newIp")
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID + 1, notification)
    }
}
