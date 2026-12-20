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

    fun getConnectionType(): ConnectionType {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork ?: return ConnectionType.NONE
            val caps = cm.getNetworkCapabilities(network) ?: return ConnectionType.NONE

            when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> ConnectionType.WIFI
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> ConnectionType.MOBILE
                caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> ConnectionType.VPN
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> ConnectionType.ETHERNET
                else -> ConnectionType.NONE
            }
        } catch (e: Exception) {
            ConnectionType.NONE
        }
    }

    fun getConnectionTypeName(): String {
        return when (getConnectionType()) {
            ConnectionType.WIFI -> "WiFi"
            ConnectionType.MOBILE -> "داده موبایل"
            ConnectionType.VPN -> "VPN"
            ConnectionType.ETHERNET -> "اترنت"
            ConnectionType.NONE -> "قطع"
        }
    }

    fun getConnectionIcon(): String {
        return when (getConnectionType()) {
            ConnectionType.WIFI -> "📶"
            ConnectionType.MOBILE -> "📱"
            ConnectionType.VPN -> "🔒"
            ConnectionType.ETHERNET -> "🔌"
            ConnectionType.NONE -> "❌"
        }
    }

    fun getWifiSignalStrength(): Int {
        return try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            val wifiInfo = wifiManager.connectionInfo
            wifiInfo.rssi
        } catch (e: Exception) {
            -127
        }
    }

    fun getMobileNetworkInfo(): MobileNetworkInfo? {
        return try {
            val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            val operatorName = tm.networkOperatorName ?: "نامشخص"
            val networkType = when (tm.networkType) {
                TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
                TelephonyManager.NETWORK_TYPE_NR -> "5G"
                TelephonyManager.NETWORK_TYPE_HSPAP,
                TelephonyManager.NETWORK_TYPE_HSPA -> "3G"
                TelephonyManager.NETWORK_TYPE_GPRS,
                TelephonyManager.NETWORK_TYPE_EDGE -> "2G"
                else -> "نامشخص"
            }
            val isRoaming = tm.isNetworkRoaming

            MobileNetworkInfo(
                operatorName = operatorName,
                networkType = networkType,
                signalDbm = -127,
                isRoaming = isRoaming
            )
        } catch (e: Exception) {
            null
        }
    }

    fun isVpnActive(): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        } catch (e: Exception) {
            false
        }
    }
}
