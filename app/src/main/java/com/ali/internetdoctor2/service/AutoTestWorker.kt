package com.ali.internetdoctor2.service

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Constraints
import androidx.work.NetworkType
import com.ali.internetdoctor2.data.HistoryItem
import com.ali.internetdoctor2.data.HistoryRepository
import com.ali.internetdoctor2.data.StatsRepository
import com.ali.internetdoctor2.data.TestServer
import com.ali.internetdoctor2.diagnosis.ProblemAnalyzer
import com.ali.internetdoctor2.utils.SmartNotifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class AutoTestWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        return@withContext try {
            val analyzer = ProblemAnalyzer(applicationContext)
            val historyRepo = HistoryRepository(applicationContext)
            val statsRepo = StatsRepository(applicationContext)

            // ✅ اجرای تست
            val result = analyzer.analyzeNetwork(TestServer.GOOGLE_DNS)

            // ✅ ذخیره در تاریخچه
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

                // ✅ ذخیره آمار
                statsRepo.recordTest(
                    pingMs = q.pingMs,
                    downloadMbps = q.downloadSpeedMbps,
                    uploadMbps = q.uploadSpeedMbps,
                    packetLoss = q.packetLossPercent,
                    isHealthy = result.isHealthy
                )

                // ✅ اعلان در صورت افت کیفیت
                if (!result.isHealthy) {
                    SmartNotifier.notifyQualityDrop(
                        applicationContext,
                        "افت کیفیت اینترنت در تست خودکار",
                        pingMs = q.pingMs,
                        downloadMbps = q.downloadSpeedMbps,
                        packetLoss = q.packetLossPercent
                    )
                }
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val WORK_NAME = "auto_test_worker"

        // ✅ ✅ ✅ شروع تست خودکار با WorkManager
        fun startAutoTest(context: Context, intervalMinutes: Int = 30) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val workRequest = PeriodicWorkRequestBuilder<AutoTestWorker>(
                intervalMinutes.toLong(), TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .setInitialDelay(5, TimeUnit.MINUTES)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                workRequest
            )
        }

        // ✅ ✅ ✅ توقف تست خودکار
        fun stopAutoTest(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }

        // ✅ بررسی وضعیت
        fun isAutoTestEnabled(context: Context): Boolean {
            val workInfos = WorkManager.getInstance(context)
                .getWorkInfosForUniqueWork(WORK_NAME)
                .get()
            return workInfos.any { it.state == androidx.work.WorkInfo.State.ENQUEUED || 
                                   it.state == androidx.work.WorkInfo.State.RUNNING }
        }
    }
}
