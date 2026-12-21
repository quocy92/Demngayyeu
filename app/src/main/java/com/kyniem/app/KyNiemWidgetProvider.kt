package com.kyniem.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class KyNiemWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val prefs = context.getSharedPreferences("KyNiemWidgetPrefs", Context.MODE_PRIVATE)
            val title = prefs.getString("widget_title", "Chưa có kỷ niệm") ?: "Chưa có kỷ niệm"
            val dateStr = prefs.getString("widget_date", "") ?: ""
            val icon = prefs.getString("widget_icon", "❤️") ?: "❤️"

            var daysDisplay = "--"
            var labelDisplay = "ngày bên nhau"

            if (dateStr.isNotEmpty()) {
                try {
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val eventDate = sdf.parse(dateStr)
                    if (eventDate != null) {
                        val calToday = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                        }
                        val calEvent = Calendar.getInstance().apply {
                            time = eventDate
                            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                        }
                        val diffMillis = calToday.timeInMillis - calEvent.timeInMillis
                        val diffDays = (diffMillis / (1000 * 60 * 60 * 24)).toInt()

                        if (diffDays > 0) {
                            daysDisplay = diffDays.toString()
                            labelDisplay = "ngày đã qua"
                        } else if (diffDays == 0) {
                            daysDisplay = "Hôm nay"
                            labelDisplay = "🎉 Kỷ niệm ngay hôm nay!"
                        } else {
                            daysDisplay = Math.abs(diffDays).toString()
                            labelDisplay = "ngày nữa sắp tới"
                        }
                    }
                } catch (e: Exception) {
                    daysDisplay = "0"
                }
            }

            val views = RemoteViews(context.packageName, R.layout.widget_layout)
            views.setTextViewText(R.id.widget_title, title)
            views.setTextViewText(R.id.widget_days, daysDisplay)
            views.setTextViewText(R.id.widget_label, labelDisplay)
            views.setTextViewText(R.id.widget_icon, icon)

            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
