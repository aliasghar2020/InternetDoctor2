package com.ali.internetdoctor2.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.wifi.WifiManager
import com.ali.internetdoctor2.data.ConnectionType
import java.net.InetAddress

class NetworkInfoProvider(private val context: Context) {
    
    fun getConnectionType(): ConnectionType {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetwork = connectivityManager.activeNetworkInfo
        return if (activeNetwork?.type == ConnectivityManager.TYPE_WIFI) {
            ConnectionType.WIFI
        } else {
            ConnectionType.MOBILE_DATA
        }
    }

    fun getGatewayIp(): String? {
        return try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            val dhcpInfo = wifiManager.dhcpInfo
            InetAddress.getByAddress(
                byteArrayOf(
                    (dhcpInfo.gateway and 0xFF).toByte(),
                    (dhcpInfo.gateway shr 8 and 0xFF).toByte(),
                    (dhcpInfo.gateway shr 16 and 0xFF).toByte(),
                    (dhcpInfo.gateway shr 24 and 0xFF).toByte()
                )
            ).hostAddress
        } catch (e: Exception) {
            null
        }
    }

    fun getWifiSignalStrength(): Int {
        return try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            wifiManager.connectionInfo.rssi
        } catch (e: Exception) {
            -100
        }
    }
}
