package com.ali.internetdoctor2.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.*

private val Context.statsDataStore: DataStore<Preferences> by preferencesDataStore(name = "stats_prefs")

data class DailyStats(
    val date: String,           // yyyy-MM-dd
    val testCount: Int,         // تعداد تست‌ها
    val avgPing: Long,          // میانگین پینگ
    val avgDownload: Double,    // میانگین دانلود
    val avgUpload: Double,      // میانگین آپلود
    val avgPacketLoss: Double,  // میانگین افت بسته
    val bestDownload: Double,   // بهترین دانلود
    val worstPing: Long,        // بدترین پینگ
    val healthyCount: Int,      // تعداد تست‌های سالم
    val unhealthyCount: Int     // تعداد تست‌های ناسالم
)

data class WeeklyStats(
    val days: List<DailyStats>,
    val totalTests: Int,
    val overallAvgPing: Long,
    val overallAvgDownload: Double,
    val overallAvgUpload: Double,
    val healthPercentage: Int,  // درصد تست‌های سالم
    val bestDay: DailyStats?,   // بهترین روز
    val worstDay: DailyStats?   // بدترین روز
)

class StatsRepository(private val context: Context) {

    private val KEY_STATS = stringPreferencesKey("daily_stats_json")
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // ✅ ذخیره نتیجه تست در آمار روزانه
    suspend fun recordTest(
        pingMs: Long,
        downloadMbps: Double,
        uploadMbps: Double,
        packetLoss: Double,
        isHealthy: Boolean
    ) {
        val today = dateFormat.format(Date())
        val statsMap = loadAllStats().toMutableMap()
        val existing = statsMap[today] ?: DailyStats(
            date = today,
            testCount = 0,
            avgPing = 0,
            avgDownload = 0.0,
            avgUpload = 0.0,
            avgPacketLoss = 0.0,
            bestDownload = 0.0,
            worstPing = 0,
            healthyCount = 0,
            unhealthyCount = 0
        )

        // ✅ محاسبه میانگین جدید
        val newCount = existing.testCount + 1
        val newAvgPing = ((existing.avgPing * existing.testCount) + pingMs) / newCount
        val newAvgDownload = ((existing.avgDownload * existing.testCount) + downloadMbps) / newCount
        val newAvgUpload = ((existing.avgUpload * existing.testCount) + uploadMbps) / newCount
        val newAvgPacketLoss = ((existing.avgPacketLoss * existing.testCount) + packetLoss) / newCount

        val updated = existing.copy(
            testCount = newCount,
            avgPing = newAvgPing,
            avgDownload = newAvgDownload,
            avgUpload = newAvgUpload,
            avgPacketLoss = newAvgPacketLoss,
            bestDownload = maxOf(existing.bestDownload, downloadMbps),
            worstPing = maxOf(existing.worstPing, pingMs),
            healthyCount = existing.healthyCount + if (isHealthy) 1 else 0,
            unhealthyCount = existing.unhealthyCount + if (!isHealthy) 1 else 0
        )

        statsMap[today] = updated
        saveAllStats(statsMap)
    }

    // ✅ خواندن آمار ۷ روز گذشته
    suspend fun getWeeklyStats(): WeeklyStats {
        val allStats = loadAllStats()
        val calendar = Calendar.getInstance()
        val days = mutableListOf<DailyStats>()

        for (i in 6 downTo 0) {
            val date = dateFormat.format(calendar.time)
            val stats = allStats[date] ?: DailyStats(
                date = date,
                testCount = 0,
                avgPing = 0,
                avgDownload = 0.0,
                avgUpload = 0.0,
                avgPacketLoss = 0.0,
                bestDownload = 0.0,
                worstPing = 0,
                healthyCount = 0,
                unhealthyCount = 0
            )
            days.add(stats)
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }

        val totalTests = days.sumOf { it.testCount }
        val healthyTests = days.sumOf { it.healthyCount }
        val healthPercentage = if (totalTests > 0) (healthyTests * 100) / totalTests else 0

        val overallAvgPing = if (totalTests > 0) {
            days.sumOf { it.avgPing * it.testCount } / totalTests
        } else 0L

        val overallAvgDownload = if (totalTests > 0) {
            days.sumOf { it.avgDownload * it.testCount } / totalTests
        } else 0.0

        val overallAvgUpload = if (totalTests > 0) {
            days.sumOf { it.avgUpload * it.testCount } / totalTests
        } else 0.0

        val bestDay = days.filter { it.testCount > 0 }.maxByOrNull { it.avgDownload }
        val worstDay = days.filter { it.testCount > 0 }.minByOrNull { it.avgDownload }

        return WeeklyStats(
            days = days,
            totalTests = totalTests,
            overallAvgPing = overallAvgPing,
            overallAvgDownload = overallAvgDownload,
            overallAvgUpload = overallAvgUpload,
            healthPercentage = healthPercentage,
            bestDay = bestDay,
            worstDay = worstDay
        )
    }

    // ✅ خواندن آمار امروز
    suspend fun getTodayStats(): DailyStats? {
        val today = dateFormat.format(Date())
        return loadAllStats()[today]
    }

    // ✅ محاسبه streak (روزهای متوالی تست)
    suspend fun getTestStreak(): Int {
        val allStats = loadAllStats()
        val calendar = Calendar.getInstance()
        var streak = 0

        for (i in 0..365) {
            val date = dateFormat.format(calendar.time)
            if (allStats.containsKey(date) && allStats[date]!!.testCount > 0) {
                streak++
                calendar.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }
        return streak
    }

    // ✅ خواندن همه آمارها
    private suspend fun loadAllStats(): Map<String, DailyStats> {
        return try {
            val json = context.statsDataStore.data.map { prefs ->
                prefs[KEY_STATS] ?: "{}"
            }.let { flow ->
                kotlinx.coroutines.flow.first(flow)
            }

            val result = mutableMapOf<String, DailyStats>()
            val obj = org.json.JSONObject(json)
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val item = obj.getJSONObject(key)
                result[key] = DailyStats(
                    date = key,
                    testCount = item.optInt("count", 0),
                    avgPing = item.optLong("ping", 0),
                    avgDownload = item.optDouble("download", 0.0),
                    avgUpload = item.optDouble("upload", 0.0),
                    avgPacketLoss = item.optDouble("loss", 0.0),
                    bestDownload = item.optDouble("best", 0.0),
                    worstPing = item.optLong("worst", 0),
                    healthyCount = item.optInt("healthy", 0),
                    unhealthyCount = item.optInt("unhealthy", 0)
                )
            }
            result
        } catch (e: Exception) {
            emptyMap()
        }
    }

    // ✅ ذخیره همه آمارها
    private suspend fun saveAllStats(stats: Map<String, DailyStats>) {
        try {
            val obj = org.json.JSONObject()
            stats.forEach { (date, s) ->
                val item = org.json.JSONObject().apply {
                    put("count", s.testCount)
                    put("ping", s.avgPing)
                    put("download", s.avgDownload)
                    put("upload", s.avgUpload)
                    put("loss", s.avgPacketLoss)
                    put("best", s.bestDownload)
                    put("worst", s.worstPing)
                    put("healthy", s.healthyCount)
                    put("unhealthy", s.unhealthyCount)
                }
                obj.put(date, item)
            }
            context.statsDataStore.edit { prefs ->
                prefs[KEY_STATS] = obj.toString()
            }
        } catch (e: Exception) { }
    }

    // ✅ پاک کردن آمار
    suspend fun clearStats() {
        context.statsDataStore.edit { prefs ->
            prefs.remove(KEY_STATS)
        }
    }
}
