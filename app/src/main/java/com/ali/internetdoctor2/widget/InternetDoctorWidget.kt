package com.ali.internetdoctor2.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.ali.internetdoctor2.MainActivity
import com.ali.internetdoctor2.R
import com.ali.internetdoctor2.network.IpInfoManager

class InternetDoctorWidget : AppWidgetProvider() {
    
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }
    
    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        // استفاده از layout ساده موجود
        val views = RemoteViews(context.packageName, android.R.layout.simple_list_item_1)
        
        val ipInfoManager = IpInfoManager(context)
        val ipInfo = ipInfoManager.getCachedIpInfo()
        
        val ipText = "IP: ${ipInfo?.ip ?: "در حال بارگذاری..."}"
        
        // فقط از TextView موجود استفاده می‌کنیم
        views.setTextViewText(android.R.id.text1, ipText)
        
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M)
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            else
                PendingIntent.FLAG_UPDATE_CURRENT
        )
        views.setOnClickPendingIntent(android.R.id.text1, pendingIntent)
        
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
    
    override fun onEnabled(context: Context) {
        super.onEnabled(context)
    }
    
    override fun onDisabled(context: Context) {
        super.onDisabled(context)
    }
}
