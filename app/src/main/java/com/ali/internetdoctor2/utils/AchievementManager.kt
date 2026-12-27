package com.ali.internetdoctor2.utils

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.achDataStore by preferencesDataStore(name = "achievements_prefs")

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val unlocked: Boolean,
    val unlockDate: Long? = null
)

object AchievementManager {

    private val KEY_UNLOCKED = stringPreferencesKey("unlocked_achievements")

    private val allAchievements = listOf(
        Achievement("first_test", "اولین تست", "اولین تست سرعت خود را انجام دادید", "🎯", false),
        Achievement("ten_tests", "۱۰ تست", "۱۰ بار تست سرعت انجام دادید", "🔟", false),
        Achievement("fifty_tests", "۵۰ تست", "۵۰ بار تست سرعت انجام دادید", "🏅", false),
        Achievement("hundred_tests", "۱۰۰ تست", "۱۰۰ بار تست سرعت انجام دادید", "💯", false),
        Achievement("speed_demon", "سرعت‌مار", "سرعت دانلود بالای ۵۰ Mbps", "⚡", false),
        Achievement("low_ping", "پینگ طلایی", "پینگ زیر ۲۰ms", "🎮", false),
        Achievement("week_streak", "یک هفته پیوسته", "۷ روز متوالی تست انجام دادید", "🔥", false),
        Achievement("month_streak", "یک ماه پیوسته", "۳۰ روز متوالی تست انجام دادید", "🌟", false),
        Achievement("night_owl", "جغد شب", "در ساعت ۲ تا ۵ صبح تست انجام دادید", "🦉", false),
        Achievement("early_bird", "سحرخیز", "در ساعت ۵ تا ۷ صبح تست انجام دادید", "🐦", false),
        Achievement("healthy_streak", "سلامت ۷ روز", "۷ روز متوالی اینترنت سالم", "💚", false),
        Achievement("dns_master", "استاد DNS", "DNS را تغییر دادید", "🔧", false),
        Achievement("gamer_mode", "گیمر حرفه‌ای", "حالت گیمر را فعال کردید", "🎮", false),
        Achievement("modem_optimizer", "بهینه‌ساز مودم", "مودم را بهینه کردید", "📡", false),
        Achievement("device_controller", "کنترل‌گر", "دستگاه‌های دیگر را قطع کردید", "🚫", false)
    )

    // ✅ ✅ ✅ خواندن achievements با وضعیت unlock
    suspend fun getAchievements(context: Context): List<Achievement> {
        val unlockedIds = try {
            val json = context.achDataStore.data.map { prefs ->
                prefs[KEY_UNLOCKED] ?: "[]"
            }.let { flow -> kotlinx.coroutines.flow.first(flow) }
            
            val list = org.json.JSONArray(json)
            val result = mutableListOf<String>()
            for (i in 0 until list.length()) {
                result.add(list.getString(i))
            }
            result
        } catch (e: Exception) {
            emptyList()
        }

        return allAchievements.map { ach ->
            ach.copy(unlocked = unlockedIds.contains(ach.id))
        }
    }

    // ✅ ✅ ✅ unlock کردن یک achievement
    suspend fun unlock(context: Context, achievementId: String): Achievement? {
        val current = getAchievements(context)
        val achievement = current.find { it.id == achievementId } ?: return null

        if (achievement.unlocked) return null  // قبلاً unlock شده

        val unlockedIds = current.filter { it.unlocked }.map { it.id }.toMutableList()
        unlockedIds.add(achievementId)

        val json = org.json.JSONArray(unlockedIds).toString()
        context.achDataStore.edit { prefs ->
            prefs[KEY_UNLOCKED] = json
        }

        return achievement.copy(unlocked = true, unlockDate = System.currentTimeMillis())
    }

    // ✅ ✅ ✅ بررسی achievements بر اساس نتیجه تست
    suspend fun checkTestAchievements(
        context: Context,
        pingMs: Long,
        downloadMbps: Double,
        totalTests: Int
    ): List<Achievement> {
        val unlocked = mutableListOf<Achievement>()

        if (totalTests >= 1) {
            unlock(context, "first_test")?.let { unlocked.add(it) }
        }
        if (totalTests >= 10) {
            unlock(context, "ten_tests")?.let { unlocked.add(it) }
        }
        if (totalTests >= 50) {
            unlock(context, "fifty_tests")?.let { unlocked.add(it) }
        }
        if (totalTests >= 100) {
            unlock(context, "hundred_tests")?.let { unlocked.add(it) }
        }
        if (downloadMbps >= 50) {
            unlock(context, "speed_demon")?.let { unlocked.add(it) }
        }
        if (pingMs in 1..20) {
            unlock(context, "low_ping")?.let { unlocked.add(it) }
        }

        // ✅ achievements زمانی
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        if (hour in 2..4) {
            unlock(context, "night_owl")?.let { unlocked.add(it) }
        }
        if (hour in 5..6) {
            unlock(context, "early_bird")?.let { unlocked.add(it) }
        }

        return unlocked
    }

    // ✅ ✅ ✅ محاسبه درصد پیشرفت
    suspend fun getProgressPercentage(context: Context): Int {
        val achievements = getAchievements(context)
        val unlockedCount = achievements.count { it.unlocked }
        return if (achievements.isNotEmpty()) (unlockedCount * 100) / achievements.size else 0
    }
}
