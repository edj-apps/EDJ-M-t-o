package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EDJWeatherWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.weather_widget)
            
            // Retrieve dynamic weather metrics from SharedPreferences cache
            val prefs = context.getSharedPreferences("WeatherWidgetPrefs", Context.MODE_PRIVATE)
            val cityName = prefs.getString("city_name", "Paris") ?: "Paris"
            val tempFloat = prefs.getFloat("temp", 21.0f)
            val description = prefs.getString("description", "Ciel dégagé") ?: "Ciel dégagé"
            val weatherCode = prefs.getInt("weather_code", 0)
            
            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
            val defaultUpdateTime = "Mis à jour à " + timeFormat.format(Date())
            val lastUpdate = prefs.getString("last_update", defaultUpdateTime) ?: defaultUpdateTime

            // Set texts to UI
            views.setTextViewText(R.id.widget_city, cityName)
            views.setTextViewText(R.id.widget_temp, "${tempFloat.toInt()}°")
            views.setTextViewText(R.id.widget_desc, description)
            views.setTextViewText(R.id.widget_update_time, lastUpdate)

            // Select weather-specific vector drawable icon
            val iconResId = when (weatherCode) {
                0, 1 -> R.drawable.ic_widget_sunny
                2, 3 -> R.drawable.ic_widget_cloudy
                45, 48 -> R.drawable.ic_widget_cloudy // Foggy
                51, 53, 55, 61, 63, 65, 80, 81, 82 -> R.drawable.ic_widget_rainy // Rainy
                71, 73, 75, 77, 85, 86 -> R.drawable.ic_widget_snowy // Snowy
                95, 96, 99 -> R.drawable.ic_widget_stormy // Stormy
                else -> R.drawable.ic_widget_sunny
            }
            views.setImageViewResource(R.id.widget_icon, iconResId)

            // Create intent to launch MainActivity when clicking the card background or text elements
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context, 
                0, 
                intent, 
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        /**
         * Triggers a live background update command for all placed home widgets.
         */
        fun updateAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, EDJWeatherWidget::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            for (appWidgetId in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId)
            }
        }
    }
}
