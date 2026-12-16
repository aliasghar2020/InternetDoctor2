package com.ali.internetdoctor2.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import java.net.InetAddress

class NetworkInfoProvider(private val context: Context) {
    
    fun getConnectionType(): ConnectionType {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return ConnectionType.MOBILE_DATA
        val caps = cm.getNetworkCapabilities(network) ?: return ConnectionType.MOBILE_DATA
        return if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) 
            ConnectionType.WIFI 
        else 
            ConnectionType.MOBILE_DATA
    }
    
    fun getGatewayIp(): String? {
        return try {
            val wifiManager = context.applicationContext
                .getSystemService(Context.WIFI_SERVICE) as WifiManager
            val dhcp = wifiManager.dhcpInfo
            val gatewayInt = dhcp.gateway
            InetAddress.getByAddress(
                byteArrayOf(
                    (gatewayInt and 0xFF).toByte(),
                    (gatewayInt shr 8 and 0xFF).toByte(),
                    (gatewayInt shr 16 and 0xFF).toByte(),
                    (gatewayInt shr 24 and 0xFF).toByte()
                )
            ).hostAddress
        } catch (e: Exception) {
            null
        }
    }
    
    fun getWifiSignalStrength(): Int {
        return try {
            val wifiManager = context.applicationContext
                .getSystemService(Context.WIFI_SERVICE) as WifiManager
            wifiManager.connectionInfo.rssi
        } catch (e: Exception) {
            -100
        }
    }
}
