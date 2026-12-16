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

        // اتصال دکمه و متن به کد
        btnCheck = findViewById(R.id.btnCheck)
        tvStatus = findViewById(R.id.tvStatus)

        // ✅ مهم: بررسی اینترنت به محض باز شدن برنامه
        checkInternetConnection()

        // تنظیم دکمه برای بررسی دستی
        btnCheck.setOnClickListener {
            checkInternetConnection()
        }
    }

    private fun checkInternetConnection(): Boolean {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        
        val isConnected = when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }

        // ✅ فراخوانی تابع نمایش وضعیت
        updateUI(isConnected)
        
        return isConnected
    }

    private fun updateUI(isConnected: Boolean) {
        if (isConnected) {
            tvStatus.text = "وضعیت: ✅ متصل به اینترنت"
            tvStatus.setTextColor(resources.getColor(android.R.color.holo_green_dark, null))
            Toast.makeText(this, "اینترنت وصل است", Toast.LENGTH_SHORT).show()
        } else {
            tvStatus.text = "وضعیت: ❌ بدون اینترنت"
            tvStatus.setTextColor(resources.getColor(android.R.color.holo_red_dark, null))
            Toast.makeText(this, "لطفاً اینترنت خود را چک کنید", Toast.LENGTH_SHORT).show()
        }
    }
}
