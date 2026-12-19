package com.ali.internetdoctor2.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import android.telephony.TelephonyManager
import com.ali.internetdoctor2.data.ConnectionType

data class MobileNetworkInfo(
    val operatorName: String,
    val networkType: String,
    val signalDbm: Int,
    val isRoaming: Boolean
)

class NetworkInfoProvider(private val context: Context) {

    fun getWifiSignalStrength(): Int {
        return try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            val wifiInfo = wifiManager.connectionInfo
            wifiInfo.rssi
        } catch (e: Exception) {
            -127
        }
    }

    fun getConnectionType(): ConnectionType {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork ?: return ConnectionType.UNKNOWN
            val capabilities = cm.getNetworkCapabilities(network) ?: return ConnectionType.UNKNOWN
            when {
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> ConnectionType.WIFI
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> ConnectionType.MOBILE
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> ConnectionType.ETHERNET
                else -> ConnectionType.UNKNOWN
            }
        } catch (e: Exception) {
            ConnectionType.UNKNOWN
        }
    }

    // ✅ جدید: تشخیص نوع اتصال به صورت متنی
    fun getConnectionTypeName(): String {
        return when (getConnectionType()) {
            ConnectionType.WIFI -> "WiFi"
            ConnectionType.MOBILE -> "داده موبایل"
            ConnectionType.ETHERNET -> "اترنت"
            ConnectionType.UNKNOWN -> "نامشخص"
        }
    }

    // ✅ جدید: اطلاعات شبکه موبایل
    fun getMobileNetworkInfo(): MobileNetworkInfo? {
        if (getConnectionType() != ConnectionType.MOBILE) return null

        return try {
            val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

            // نام اپراتور
            val operatorName = telephonyManager.networkOperatorName.ifEmpty {
                telephonyManager.simOperatorName.ifEmpty { "نامشخص" }
            }

            // نوع شبکه
            val networkType = getNetworkTypeName(telephonyManager)

            // قدرت سیگنال
            val signalDbm = getMobileSignalStrength(telephonyManager)

            // roaming
            val isRoaming = telephonyManager.isNetworkRoaming

            MobileNetworkInfo(
                operatorName = operatorName,
                networkType = networkType,
                signalDbm = signalDbm,
                isRoaming = isRoaming
            )
        } catch (e: Exception) {
            null
        }
    }

    // تبدیل کد نوع شبکه به نام خوانا
    private fun getNetworkTypeName(tm: TelephonyManager): String {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                when (tm.dataNetworkType) {
                    TelephonyManager.NETWORK_TYPE_NR -> "5G NR"
                    TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
                    TelephonyManager.NETWORK_TYPE_HSPAP,
                    TelephonyManager.NETWORK_TYPE_HSPA,
                    TelephonyManager.NETWORK_TYPE_HSDPA,
                    TelephonyManager.NETWORK_TYPE_HSUPA,
                    TelephonyManager.NETWORK_TYPE_EVDO_A,
                    TelephonyManager.NETWORK_TYPE_EVDO_0 -> "3G"
                    TelephonyManager.NETWORK_TYPE_UMTS,
                    TelephonyManager.NETWORK_TYPE_CDMA,
                    TelephonyManager.NETWORK_TYPE_EDGE,
                    TelephonyManager.NETWORK_TYPE_GPRS -> "2G"
                    else -> "نامشخص (${tm.dataNetworkType})"
                }
            } else {
                @Suppress("DEPRECATION")
                when (tm.networkType) {
                    TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
                    TelephonyManager.NETWORK_TYPE_HSPAP,
                    TelephonyManager.NETWORK_TYPE_HSPA,
                    TelephonyManager.NETWORK_TYPE_HSDPA,
                    TelephonyManager.NETWORK_TYPE_HSUPA -> "3G"
                    TelephonyManager.NETWORK_TYPE_UMTS,
                    TelephonyManager.NETWORK_TYPE_CDMA,
                    TelephonyManager.NETWORK_TYPE_EDGE,
                    TelephonyManager.NETWORK_TYPE_GPRS -> "2G"
                    else -> "نامشخص"
                }
            }
        } catch (e: Exception) {
            "نامشخص"
        }
    }

    // دریافت قدرت سیگنال موبایل
    private fun getMobileSignalStrength(tm: TelephonyManager): Int {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
                val network = cm.activeNetwork ?: return -127
                val signalStrength = cm.getSignalStrength(network)
                if (signalStrength != null) {
                    val level = signalStrength.level
                    // تبدیل level (0-4) به dBm تقریبی
                    when (level) {
                        4 -> -70  // عالی
                        3 -> -90  // خوب
                        2 -> -105 // متوسط
                        1 -> -115 // ضعیف
                        else -> -127 // خیلی ضعیف
                    }
                } else -127
            } else {
                -127
            }
        } catch (e: Exception) {
            -127
        }
    }

    // ✅ جدید: تشخیص آیکون مناسب برای نوع اتصال
    fun getConnectionIcon(): String {
        return when (getConnectionType()) {
            ConnectionType.WIFI -> "📶"
            ConnectionType.MOBILE -> "📱"
            ConnectionType.ETHERNET -> "🔌"
            ConnectionType.UNKNOWN -> "❓"
        }
    }
}
