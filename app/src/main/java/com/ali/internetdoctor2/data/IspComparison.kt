package com.ali.internetdoctor2.data

/**
 * داده‌های میانگین سرعت ISP های ایرانی (بر اساس آمار عمومی ۱۴۰۳)
 */
object IspComparison {

    data class IspStats(
        val name: String,
        val avgDownload: Double,
        val avgUpload: Double,
        val avgPing: Long,
        val coverage: String
    )

    // آمار تقریبی ISP های ایرانی (Mbps)
    val iranIsps = listOf(
        IspStats("همراه اول (MCI)", 25.0, 8.0, 45, "4G/5G"),
        IspStats("ایرانسل (Irancell)", 22.0, 7.0, 50, "4G/5G"),
        IspStats("رایتل (Rightel)", 18.0, 5.0, 55, "4G"),
        IspStats("شاتل (Shatel)", 35.0, 12.0, 35, "ADSL/VDSL/Fiber"),
        IspStats("آسیاتک (Asiatech)", 30.0, 10.0, 40, "ADSL/VDSL"),
        IspStats("پارس آنلاین (Pars Online)", 28.0, 9.0, 42, "ADSL/VDSL"),
        IspStats("های‌وب (HiWeb)", 32.0, 11.0, 38, "ADSL/VDSL/Fiber"),
        IspStats("مبین‌نت (Mobinnet)", 20.0, 6.0, 60, "TD-LTE"),
        IspStats(".irancell TD-LTE", 18.0, 5.0, 65, "TD-LTE")
    )

    /**
     * پیدا کردن ISP کاربر بر اساس نام اپراتور
     */
    fun findUserIsp(operatorName: String): IspStats? {
        return when {
            operatorName.contains("MCI", ignoreCase = true) || 
            operatorName.contains("همراه اول", ignoreCase = true) -> iranIsps[0]
            
            operatorName.contains("Irancell", ignoreCase = true) || 
            operatorName.contains("ایرانسل", ignoreCase = true) -> iranIsps[1]
            
            operatorName.contains("Rightel", ignoreCase = true) || 
            operatorName.contains("رایتل", ignoreCase = true) -> iranIsps[2]
            
            operatorName.contains("Shatel", ignoreCase = true) || 
            operatorName.contains("شاتل", ignoreCase = true) -> iranIsps[3]
            
            operatorName.contains("Asiatech", ignoreCase = true) || 
            operatorName.contains("آسیاتک", ignoreCase = true) -> iranIsps[4]
            
            operatorName.contains("Pars Online", ignoreCase = true) || 
            operatorName.contains("پارس آنلاین", ignoreCase = true) -> iranIsps[5]
            
            operatorName.contains("HiWeb", ignoreCase = true) || 
            operatorName.contains("های‌وب", ignoreCase = true) -> iranIsps[6]
            
            operatorName.contains("Mobinnet", ignoreCase = true) || 
            operatorName.contains("مبین‌نت", ignoreCase = true) -> iranIsps[7]
            
            else -> null
        }
    }

    /**
     * محاسبه رتبه کاربر نسبت به ISP
     */
    fun calculateUserRank(
        userDownload: Double,
        userPing: Long,
        ispStats: IspStats
    ): IspRank {
        val downloadRatio = userDownload / ispStats.avgDownload
        val pingRatio = ispStats.avgPing.toDouble() / userPing.toDouble()
        
        val score = (downloadRatio * 0.6 + pingRatio * 0.4) * 100
        
        return when {
            score >= 150 -> IspRank.EXCELLENT
            score >= 120 -> IspRank.GOOD
            score >= 80 -> IspRank.AVERAGE
            score >= 50 -> IspRank.BELOW_AVERAGE
            else -> IspRank.POOR
        }
    }
}

enum class IspRank(val displayName: String, val emoji: String, val color: Long) {
    EXCELLENT("عالی - بالاتر از میانگین", "🏆", 0xFF4CAF50),
    GOOD("خوب - کمی بالاتر از میانگین", "👍", 0xFF8BC34A),
    AVERAGE("متوسط - در حد میانگین", "😐", 0xFFFF9800),
    BELOW_AVERAGE("ضعیف - پایین‌تر از میانگین", "⚠️", 0xFFFF5722),
    POOR("خیلی ضعیف - نیاز به بررسی", "❌", 0xFFF44336)
}
