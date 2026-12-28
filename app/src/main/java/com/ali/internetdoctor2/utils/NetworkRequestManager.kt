package com.ali.internetdoctor2.utils

import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap

/**
 * ✅ ✅ ✅ مدیریت درخواست‌های شبکه با Rate Limiting و Caching
 */
object NetworkRequestManager {
    
    // ✅ Rate limiters برای API های مختلف
    private val speedTestLimiter = RateLimiter(maxRequests = 5, windowMs = 60_000L)  // ۵ درخواست در دقیقه
    private val ipInfoLimiter = RateLimiter(maxRequests = 10, windowMs = 60_000L)   // ۱۰ درخواست در دقیقه
    private val dnsLimiter = RateLimiter(maxRequests = 15, windowMs = 60_000L)      // ۱۵ درخواست در دقیقه
    private val pingLimiter = RateLimiter(maxRequests = 20, windowMs = 60_000L)     // ۲۰ درخواست در دقیقه
    
    // ✅ کش برای نتایج
    private val cache = ConcurrentHashMap<String, CacheEntry>()
    private val cacheMutex = Mutex()
    
    data class CacheEntry(
        val data: Any,
        val timestamp: Long,
        val ttlMs: Long
    ) {
        fun isExpired(): Boolean = System.currentTimeMillis() - timestamp > ttlMs
    }
    
    /**
     * ✅ ✅ ✅ اجرای درخواست با rate limit و کش
     * @param key کلید منحصر به فرد برای کش
     * @param ttlMs زمان اعتبار کش (پیش‌فرض ۵ دقیقه)
     * @param limiter rate limiter مورد استفاده
     * @param maxRetries حداکثر تعداد تلاش مجدد
     * @param request تابع درخواست واقعی
     */
    suspend fun <T> executeWithRateLimit(
        key: String,
        ttlMs: Long = 5 * 60_000L,  // ۵ دقیقه
        limiter: RateLimiter,
        maxRetries: Int = 3,
        request: suspend () -> T
    ): NetworkResult<T> {
        // ✅ بررسی کش
        cacheMutex.withLock {
            val cached = cache[key]
            if (cached != null && !cached.isExpired()) {
                @Suppress("UNCHECKED_CAST")
                return NetworkResult.Success(cached.data as T, fromCache = true)
            }
        }
        
        // ✅ تلاش با rate limit و retry
        var lastError: Exception? = null
        
        for (attempt in 1..maxRetries) {
            val allowed = limiter.tryAcquire()
            
            if (allowed) {
                try {
                    val result = request()
                    
                    // ✅ ذخیره در کش
                    cacheMutex.withLock {
                        cache[key] = CacheEntry(
                            data = result,
                            timestamp = System.currentTimeMillis(),
                            ttlMs = ttlMs
                        )
                    }
                    
                    return NetworkResult.Success(result, fromCache = false)
                } catch (e: Exception) {
                    lastError = e
                    if (attempt < maxRetries) {
                        // ✅ Exponential backoff
                        delay(1000L * attempt)
                    }
                }
            } else {
                // ✅ Rate limited - صبر کن
                val waitTime = limiter.getWaitTimeMs()
                if (waitTime > 0) {
                    delay(waitTime + 1000L)  // ۱ ثانیه اضافه برای اطمینان
                }
            }
        }
        
        return NetworkResult.Error(lastError ?: Exception("Unknown error"))
    }
    
    /**
     * ✅ پاک کردن کش
     */
    suspend fun clearCache() = cacheMutex.withLock {
        cache.clear()
    }
    
    /**
     * ✅ پاک کردن یک آیتم از کش
     */
    suspend fun clearCacheEntry(key: String) = cacheMutex.withLock {
        cache.remove(key)
    }
    
    /**
     * ✅ وضعیت کش
     */
    suspend fun getCacheSize(): Int = cacheMutex.withLock {
        cache.size
    }
}

sealed class NetworkResult<out T> {
    data class Success<T>(val data: T, val fromCache: Boolean) : NetworkResult<T>()
    data class Error(val exception: Exception) : NetworkResult<Nothing>()
}
