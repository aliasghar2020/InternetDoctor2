package com.ali.internetdoctor2.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.ali.internetdoctor2.MainActivity
import com.ali.internetdoctor2.R
import com.ali.internetdoctor2.network.IpInfoManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class InternetDoctorWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
    }

    companion object {
        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_layout)

            // باز کردن برنامه با کلیک
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = android.app.PendingIntent.getActivity(
                context, 0, intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

            // دکمه رفرش
            val refreshIntent = Intent(context, InternetDoctorWidget::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, intArrayOf(appWidgetId))
            }
            val refreshPendingIntent = android.app.PendingIntent.getBroadcast(
                context, 0, refreshIntent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_refresh, refreshPendingIntent)

            // دریافت IP
            val ipInfoManager = IpInfoManager(context)
            val ipInfo = ipInfoManager.getCachedIpInfo()

            if (ipInfo != null) {
                views.setTextViewText(R.id.widget_ip, ipInfo.ip)
                views.setTextViewText(R.id.widget_isp, "${ipInfo.isp} • ${ipInfo.city}")
            } else {
                views.setTextViewText(R.id.widget_ip, "در حال دریافت...")
                views.setTextViewText(R.id.widget_isp, "IP من")
                // دریافت در پس‌زمینه
                CoroutineScope(Dispatchers.IO).launch {
                    val newIp = ipInfoManager.getIpInfo()
                    views.setTextViewText(R.id.widget_ip, newIp.ip)
                    views.setTextViewText(R.id.widget_isp, "${newIp.isp} • ${newIp.city}")
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                }
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
