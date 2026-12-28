package com.ali.internetdoctor2.utils

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap

/**
 * ✅ ✅ ✅ Rate Limiter برای محدود کردن تعداد درخواست‌ها
 * جلوگیری از spam و ban شدن IP
 */
class RateLimiter(
    private val maxRequests: Int = 10,        // حداکثر تعداد درخواست
    private val windowMs: Long = 60_000L      // بازه زمانی (میلی‌ثانیه) - پیش‌فرض ۱ دقیقه
) {
    private val mutex = Mutex()
    private val timestamps = mutableListOf<Long>()
    
    /**
     * ✅ بررسی اجازه ارسال درخواست
     * @return true اگر اجازه دارد، false اگر rate limit شده
     */
    suspend fun tryAcquire(): Boolean = mutex.withLock {
        val now = System.currentTimeMillis()
        
        // حذف timestamp های قدیمی
        timestamps.removeAll { it < now - windowMs }
        
        return if (timestamps.size < maxRequests) {
            timestamps.add(now)
            true
        } else {
            false
        }
    }
    
    /**
     * ✅ زمان باقی‌مانده تا اجازه درخواست بعدی
     */
    suspend fun getWaitTimeMs(): Long = mutex.withLock {
        val now = System.currentTimeMillis()
        timestamps.removeAll { it < now - windowMs }
        
        if (timestamps.size < maxRequests) {
            0L
        } else {
            val oldest = timestamps.first()
            (oldest + windowMs) - now
        }
    }
    
    /**
     * ✅ وضعیت فعلی rate limiter
     */
    suspend fun getStatus(): RateLimitStatus = mutex.withLock {
        val now = System.currentTimeMillis()
        timestamps.removeAll { it < now - windowMs }
        
        RateLimitStatus(
            remainingRequests = maxRequests - timestamps.size,
            totalRequests = maxRequests,
            windowResetMs = if (timestamps.isEmpty()) 0L else (timestamps.first() + windowMs) - now,
            isLimited = timestamps.size >= maxRequests
        )
    }
    
    /**
     * ✅ ریست کردن rate limiter
     */
    suspend fun reset() = mutex.withLock {
        timestamps.clear()
    }
}

data class RateLimitStatus(
    val remainingRequests: Int,
    val totalRequests: Int,
    val windowResetMs: Long,
    val isLimited: Boolean
)
