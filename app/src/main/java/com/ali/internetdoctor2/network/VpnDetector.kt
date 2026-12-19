package com.ali.internetdoctor2.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

object VpnDetector {
    /**
     * بررسی می‌کند آیا VPN فعال است یا خیر
     */
    fun isVpnActive(context: Context): Boolean {
        return try {
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val networks = connectivityManager.allNetworks
            for (network in networks) {
                val capabilities = connectivityManager.getNetworkCapabilities(network)
                if (capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true) {
                    return true
                }
            }
            false
        } catch (e: Exception) {
            false
        }
    }
}
