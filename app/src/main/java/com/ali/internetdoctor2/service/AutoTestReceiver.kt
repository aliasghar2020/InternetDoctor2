package com.ali.internetdoctor2.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ali.internetdoctor2.data.HistoryItem
import com.ali.internetdoctor2.data.HistoryRepository
import com.ali.internetdoctor2.data.StatsRepository
import com.ali.internetdoctor2.data.TestServer
import com.ali.internetdoctor2.diagnosis.ProblemAnalyzer
import com.ali.internetdoctor2.utils.SmartNotifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AutoTestReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        val scope = CoroutineScope(Dispatchers.IO)
        scope.launch {
            try {
                val analyzer = ProblemAnalyzer(context)
                val historyRepo = HistoryRepository(context)
                val statsRepo = StatsRepository(context)
                
                // ✅ ✅ ✅ اضافه کردن پارامتر server
                val result = analyzer.analyzeNetwork(TestServer.GOOGLE_DNS)
                
                result.quality?.let { q ->
                    // ذخیره در تاریخچه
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
                    
                    // ذخیره آمار
                    statsRepo.recordTest(
                        pingMs = q.pingMs,
                        downloadMbps = q.downloadSpeedMbps,
                        uploadMbps = q.uploadSpeedMbps,
                        packetLoss = q.packetLossPercent,
                        isHealthy = result.isHealthy
                    )
                    
                    // اعلان در صورت افت کیفیت
                    if (!result.isHealthy) {
                        SmartNotifier.notifyQualityDrop(
                            context,
                            "افت کیفیت اینترنت در تست خودکار",
                            pingMs = q.pingMs,
                            downloadMbps = q.downloadSpeedMbps,
                            packetLoss = q.packetLossPercent
                        )
                    }
                }
            } catch (e: Exception) {
                // خطا را لاگ کن
                android.util.Log.e("AutoTestReceiver", "Error: ${e.message}")
            }
        }
    }
}
