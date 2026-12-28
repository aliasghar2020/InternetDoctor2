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
    
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var ipInfoManager: IpInfoManager? = null
    private var monitorJob: Job? = null
    private var lastIp: String? = null
    
    companion object {
        private const val CHANNEL_ID = "ip_monitor_channel"
        private const val NOTIFICATION_ID = 2001
        
        fun start(context: Context) {
            val intent = Intent(context, IpMonitorService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
        
        fun stop(context: Context) {
            val intent = Intent(context, IpMonitorService::class.java)
            context.stopService(intent)
        }
    }
    
    override fun onCreate() {
        super.onCreate()
        ipInfoManager = IpInfoManager(this)
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification("در حال مانیتورینگ IP..."))
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        monitorJob = serviceScope.launch {
            while (isActive) {
                try {
                    val ipInfo = ipInfoManager?.getCachedIpInfo()
                    val currentIp = ipInfo?.ip ?: "نامشخص"
                    
                    if (lastIp == null) {
                        lastIp = currentIp
                    } else if (lastIp != currentIp) {
                        // ✅ IP تغییر کرد - اعلان ارسال کن
                        sendIpChangedNotification(currentIp, lastIp ?: "")
                        lastIp = currentIp
                    }
                } catch (e: Exception) {
                    // خطا را نادیده بگیر
                }
                
                delay(60_000L) // بررسی هر ۱ دقیقه
            }
        }
        
        return START_STICKY
    }
    
    private fun sendIpChangedNotification(newIp: String, oldIp: String) {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("🔄 IP شما تغییر کرد!")
            .setContentText("IP قبلی: $oldIp\nIP جدید: $newIp")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID + 1, notification)
    }
    
    private fun createNotification(text: String): android.app.Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("مانیتورینگ IP")
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "مانیتورینگ IP",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "اعلان تغییر IP"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onDestroy() {
        super.onDestroy()
        monitorJob?.cancel()
        serviceScope.cancel()
    }
}
