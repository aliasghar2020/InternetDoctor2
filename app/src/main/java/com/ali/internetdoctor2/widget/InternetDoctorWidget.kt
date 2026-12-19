package com.ali.internetdoctor2.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.ali.internetdoctor2.MainActivity
import com.ali.internetdoctor2.R
import com.ali.internetdoctor2.data.HistoryRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class InternetDoctorWidget : AppWidgetProvider() {

    companion object {
        const val ACTION_UPDATE = "com.ali.internetdoctor2.UPDATE_WIDGET"
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_UPDATE) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(
                android.content.ComponentName(context, InternetDoctorWidget::class.java)
            )
            for (appWidgetId in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId)
            }
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_layout)

        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val historyRepo = HistoryRepository(context)
                val history = historyRepo.historyFlow.first()

                if (history.isNotEmpty()) {
                    val lastTest = history.last()
                    views.setTextViewText(R.id.widget_ping, "${lastTest.pingMs}ms")
                    views.setTextViewText(R.id.widget_download, "${String.format("%.1f", lastTest.downloadSpeed)}")
                    views.setTextViewText(R.id.widget_signal, "${lastTest.signalDbm}")

                    val statusColor = if (lastTest.isHealthy) 0xFF4CAF50.toInt() else 0xFFFF9800.toInt()
                    views.setInt(R.id.widget_status_indicator, "setBackgroundColor", statusColor)
                } else {
                    views.setTextViewText(R.id.widget_ping, "--")
                    views.setTextViewText(R.id.widget_download, "--")
                    views.setTextViewText(R.id.widget_signal, "--")
                }
            } catch (e: Exception) {
                views.setTextViewText(R.id.widget_ping, "--")
                views.setTextViewText(R.id.widget_download, "--")
                views.setTextViewText(R.id.widget_signal, "--")
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
