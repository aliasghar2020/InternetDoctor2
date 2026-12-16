package com.ali.internetdoctor2

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var btnCheck: Button
    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // اتصال ویوها به کد
        btnCheck = findViewById(R.id.btnCheck)
        tvStatus = findViewById(R.id.tvStatus)

        btnCheck.setOnClickListener {
            checkInternetConnection()
        }
    }

    private fun checkInternetConnection(): Boolean {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        // بررسی شبکه فعال
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        
        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }

    private fun updateUI(isConnected: Boolean) {
        if (isConnected) {
            tvStatus.text = "وضعیت: ✅ متصل به اینترنت"
            tvStatus.setTextColor(resources.getColor(android.R.color.holo_green_dark, null))
            Toast.makeText(this, "اتصال برقرار است", Toast.LENGTH_SHORT).show()
        } else {
            tvStatus.text = "وضعیت: ❌ بدون اینترنت"
            tvStatus.setTextColor(resources.getColor(android.R.color.holo_red_dark, null))
            Toast.makeText(this, "لطفاً اتصال اینترنت خود را بررسی کنید", Toast.LENGTH_SHORT).show()
        }
    }
}
