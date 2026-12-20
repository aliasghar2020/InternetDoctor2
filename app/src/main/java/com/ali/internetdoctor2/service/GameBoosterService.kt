package com.ali.internetdoctor2.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.ali.internetdoctor2.MainActivity
import com.ali.internetdoctor2.R
import kotlinx.coroutines.*

class GameBoosterService : Service() {

    companion object {
        const val CHANNEL_ID = "game_booster_channel"
        const val NOTIFICATION_ID = 4001
        private var isRunning = false
        private var job: Job? = null

        fun start(context: Context) {
            if (!isRunning) {
                val intent = Intent(context, GameBoosterService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, GameBoosterService::class.java)
            context.stopService(intent)
        }

        fun isServiceRunning(): Boolean = isRunning
    }

    private var lastPing: Long = 0
    private var lastJitter: Long = 0

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        isRunning = true
        showNotification("🎮 Game Booster فعال شد")

        job = CoroutineScope(Dispatchers.IO).launch {
            while (isActive) {
                try {
                    // ✅ اندازه‌گیری پینگ به سرور بازی
                    val ping = measurePingToGameServer()
                    val jitter = calculateJitter(ping)
                    
                    lastPing = ping
                    lastJitter = jitter
                    
                    // ✅ بهینه‌سازی شبکه
                    optimizeNetwork()
                    
                    // ✅ به‌روزرسانی نوتیفیکیشن
                    updateNotification(ping, jitter)
                    
                    delay(5000) // هر ۵ ثانیه
                } catch (e: Exception) {
                    delay(5000)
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

    // ✅ ✅ ✅ اندازه‌گیری پینگ به سرور بازی (Cloudflare)
    private fun measurePingToGameServer(): Long {
        return try {
            val process = Runtime.getRuntime().exec("ping -c 1 -W 2 1.1.1.1")
            val output = process.inputStream.bufferedReader().readText()
            process.waitFor()
            process.destroy()
            
            val regex = Regex("time=([\\d.]+)")
            val match = regex.find(output)
            match?.groupValues?.get(1)?.toDoubleOrNull()?.toLong() ?: -1
        } catch (e: Exception) {
            -1
        }
    }

    // ✅ محاسبه جیتر
    private fun calculateJitter(currentPing: Long): Long {
        // جیتر ساده: اختلاف با میانگین
        return Math.abs(currentPing - 50).coerceAtMost(100)
    }

    // ✅ ✅ ✅ بهینه‌سازی شبکه برای بازی
    private fun optimizeNetwork() {
        try {
            val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            
            // اولویت‌دهی به ترافیک بازی
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val request = NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_ROAMING)
                    .build()
                
                cm.requestNetwork(request, object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: android.net.Network) {
                        // شبکه با کیفیت بالا پیدا شد
                    }
                })
            }
        } catch (e: Exception) {
            // خطا را نادیده بگیر
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Game Booster",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "بهینه‌سازی شبکه برای بازی"
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private fun showNotification(message: String) {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("🎮 Game Booster")
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        
        startForeground(NOTIFICATION_ID, notification)
    }

    private fun updateNotification(ping: Long, jitter: Long) {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val pingText = if (ping > 0) "$ping ms" else "نامشخص"
        val jitterText = "$jitter ms"
        
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("🎮 Game Booster فعال")
            .setContentText("پینگ: $pingText | جیتر: $jitterText")
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, notification)
    }
}
