package com.ali.internetdoctor2.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import android.telephony.CellInfo
import android.telephony.CellInfoGsm
import android.telephony.CellInfoLte
import android.telephony.CellInfoNr
import android.telephony.CellInfoWcdma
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

    fun getConnectionTypeName(): String {
        return when (getConnectionType()) {
            ConnectionType.WIFI -> "WiFi"
            ConnectionType.MOBILE -> "داده موبایل"
            ConnectionType.ETHERNET -> "اترنت"
            ConnectionType.UNKNOWN -> "نامشخص"
        }
    }

    fun getMobileNetworkInfo(): MobileNetworkInfo? {
        if (getConnectionType() != ConnectionType.MOBILE) return null

        return try {
            val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

            val operatorName = telephonyManager.networkOperatorName.ifEmpty {
                telephonyManager.simOperatorName.ifEmpty { "نامشخص" }
            }

            val networkType = getNetworkTypeName(telephonyManager)
            val signalDbm = getMobileSignalStrength(telephonyManager)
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

    // ✅ اصلاح‌شده: fallback چندگانه برای تشخیص نوع شبکه
    private fun getNetworkTypeName(tm: TelephonyManager): String {
        return try {
            var type = TelephonyManager.NETWORK_TYPE_UNKNOWN

            // روش ۱: dataNetworkType (API 24+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                type = tm.dataNetworkType
            }

            // روش ۲: اگر نامشخص بود، از createForSubscriptionId تلاش کن
            if (type == TelephonyManager.NETWORK_TYPE_UNKNOWN && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                try {
                    val subId = tm.activeSubscriptionId
                    if (subId > 0) {
                        type = tm.createForSubscriptionId(subId).dataNetworkType
                    }
                } catch (e: Exception) { }
            }

            // روش ۳: اگر هنوز نامشخص بود، از networkType قدیمی
            if (type == TelephonyManager.NETWORK_TYPE_UNKNOWN) {
                @Suppress("DEPRECATION")
                type = tm.networkType
            }

            when (type) {
                TelephonyManager.NETWORK_TYPE_NR -> "5G NR"
                TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
                TelephonyManager.NETWORK_TYPE_HSPAP,
                TelephonyManager.NETWORK_TYPE_HSPA,
                TelephonyManager.NETWORK_TYPE_HSDPA,
                TelephonyManager.NETWORK_TYPE_HSUPA,
                TelephonyManager.NETWORK_TYPE_EVDO_A,
                TelephonyManager.NETWORK_TYPE_EVDO_0,
                TelephonyManager.NETWORK_TYPE_EVDO_B -> "3G"
                TelephonyManager.NETWORK_TYPE_UMTS,
                TelephonyManager.NETWORK_TYPE_CDMA,
                TelephonyManager.NETWORK_TYPE_EDGE,
                TelephonyManager.NETWORK_TYPE_GPRS,
                TelephonyManager.NETWORK_TYPE_IDEN -> "2G"
                TelephonyManager.NETWORK_TYPE_GSM -> "2G GSM"
                TelephonyManager.NETWORK_TYPE_TD_SCDMA,
                TelephonyManager.NETWORK_TYPE_IWLAN -> "4G+"
                else -> "نامشخص"
            }
        } catch (e: Exception) {
            "نامشخص"
        }
    }

    // ✅ اصلاح‌شده: fallback چندگانه برای سیگنال موبایل
    private fun getMobileSignalStrength(tm: TelephonyManager): Int {
        // روش ۱: allCellInfo (نیاز به دسترسی Location)
        try {
            @Suppress("DEPRECATION")
            val cellInfos: List<CellInfo>? = tm.allCellInfo
            if (cellInfos != null && cellInfos.isNotEmpty()) {
                for (cellInfo in cellInfos) {
                    try {
                        when (cellInfo) {
                            is CellInfoLte -> return cellInfo.cellSignalStrength.dbm
                            is CellInfoGsm -> return cellInfo.cellSignalStrength.dbm
                            is CellInfoWcdma -> return cellInfo.cellSignalStrength.dbm
                            else -> {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && cellInfo is CellInfoNr) {
                                    return cellInfo.cellSignalStrength.dbm
                                }
                            }
                        }
                    } catch (e: Exception) { }
                }
            }
        } catch (e: Exception) { }

        // روش ۲: signalStrengths (deprecated ولی روی دستگاه‌های قدیمی کار می‌کند)
        return try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                @Suppress("DEPRECATION")
                val strengths = tm.signalStrengths
                if (strengths != null && strengths.size() > 0) {
                    @Suppress("DEPRECATION")
                    val first = strengths.get(0)
                    if (first != null) {
                        @Suppress("DEPRECATION")
                        return first.dbm
                    }
                }
            }
            -127
        } catch (e: Exception) {
            -127
        }
    }

    fun getConnectionIcon(): String {
        return when (getConnectionType()) {
            ConnectionType.WIFI -> "📶"
            ConnectionType.MOBILE -> "📱"
            ConnectionType.ETHERNET -> "🔌"
            ConnectionType.UNKNOWN -> "❓"
        }
    }
}
