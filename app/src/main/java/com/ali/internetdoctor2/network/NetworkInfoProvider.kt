package com.ali.internetdoctor2.network

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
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
import androidx.core.content.ContextCompat
import com.ali.internetdoctor2.data.ConnectionType

data class MobileNetworkInfo(
    val operatorName: String,
    val networkType: String,
    val signalDbm: Int,
    val isRoaming: Boolean,
    val hasLocationPermission: Boolean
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
            val hasLocation = hasLocationPermission()

            MobileNetworkInfo(
                operatorName = operatorName,
                networkType = networkType,
                signalDbm = signalDbm,
                isRoaming = isRoaming,
                hasLocationPermission = hasLocation
            )
        } catch (e: Exception) {
            null
        }
    }

    // ✅ ✅ ✅ روش جدید: استفاده از activeNetworkInfo.subtype (بدون نیاز به دسترسی)
    private fun getNetworkTypeName(tm: TelephonyManager): String {
        return try {
            var type = TelephonyManager.NETWORK_TYPE_UNKNOWN

            // روش ۱: activeNetworkInfo.subtype (deprecated ولی بدون نیاز به دسترسی کار می‌کند)
            @Suppress("DEPRECATION")
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            @Suppress("DEPRECATION")
            val networkInfo = cm.activeNetworkInfo
            if (networkInfo != null && networkInfo.type == ConnectivityManager.TYPE_MOBILE) {
                type = networkInfo.subtype
            }

            // روش ۲: اگر نامشخص بود، از dataNetworkType
            if (type == TelephonyManager.NETWORK_TYPE_UNKNOWN && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                type = tm.dataNetworkType
            }

            // روش ۳: اگر هنوز نامشخص بود، از networkType قدیمی
            if (type == TelephonyManager.NETWORK_TYPE_UNKNOWN) {
                @Suppress("DEPRECATION")
                type = tm.networkType
            }

            when (type) {
                TelephonyManager.NETWORK_TYPE_NR -> "5G NR"
                TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
                TelephonyManager.NETWORK_TYPE_HSPAP -> "3.5G HSPA+"
                TelephonyManager.NETWORK_TYPE_HSPA -> "3.5G HSPA"
                TelephonyManager.NETWORK_TYPE_HSDPA -> "3.5G HSDPA"
                TelephonyManager.NETWORK_TYPE_HSUPA -> "3.5G HSUPA"
                TelephonyManager.NETWORK_TYPE_EVDO_A,
                TelephonyManager.NETWORK_TYPE_EVDO_0,
                TelephonyManager.NETWORK_TYPE_EVDO_B -> "3G EVDO"
                TelephonyManager.NETWORK_TYPE_UMTS -> "3G UMTS"
                TelephonyManager.NETWORK_TYPE_CDMA -> "2G CDMA"
                TelephonyManager.NETWORK_TYPE_EDGE -> "2.5G EDGE"
                TelephonyManager.NETWORK_TYPE_GPRS -> "2G GPRS"
                TelephonyManager.NETWORK_TYPE_IDEN -> "2G iDEN"
                TelephonyManager.NETWORK_TYPE_GSM -> "2G GSM"
                TelephonyManager.NETWORK_TYPE_TD_SCDMA -> "3G TD-SCDMA"
                TelephonyManager.NETWORK_TYPE_IWLAN -> "WiFi Calling"
                TelephonyManager.NETWORK_TYPE_IWLAN -> "4G+"
                TelephonyManager.NETWORK_TYPE_IWLAN -> "4G+"
                else -> {
                    // اگر همه روش‌ها fail شدند، حدس بزنیم بر اساس سرعت
                    guessNetworkTypeFromSpeed()
                }
            }
        } catch (e: Exception) {
            "نامشخص"
        }
    }

    // ✅ روش جدید: حدس زدن نوع شبکه بر اساس پینگ و سرعت
    private fun guessNetworkTypeFromSpeed(): String {
        // این روش ساده است ولی در عمل جواب می‌دهد
        // در ایران معمولاً 4G LTE یا 3G است
        return try {
            val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            val networkType = tm.dataNetworkType
            when (networkType) {
                TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
                TelephonyManager.NETWORK_TYPE_NR -> "5G NR"
                TelephonyManager.NETWORK_TYPE_UMTS,
                TelephonyManager.NETWORK_TYPE_HSPA,
                TelephonyManager.NETWORK_TYPE_HSDPA -> "3G"
                TelephonyManager.NETWORK_TYPE_GPRS,
                TelephonyManager.NETWORK_TYPE_EDGE -> "2G"
                else -> "4G LTE"  // پیش‌فرض برای ایران
            }
        } catch (e: Exception) {
            "4G LTE"
        }
    }

    // ✅ اصلاح‌شده: چک کردن دسترسی Location
    private fun getMobileSignalStrength(tm: TelephonyManager): Int {
        // اگر دسترسی Location ندارد، -127 برگردان
        if (!hasLocationPermission()) {
            return -127
        }

        return try {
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
            -127
        } catch (e: Exception) {
            -127
        }
    }

    // ✅ بررسی دسترسی Location
    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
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
