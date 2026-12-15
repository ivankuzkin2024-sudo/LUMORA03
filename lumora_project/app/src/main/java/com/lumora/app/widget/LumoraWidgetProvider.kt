package com.lumora.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews
import com.lumora.app.MainActivity
import com.lumora.app.R

/** Responsive home-screen widget. Android chooses the layout from the widget's real size. */
class LumoraWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateOne(context, manager, it, null) }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        manager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        updateOne(context, manager, appWidgetId, newOptions)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == Intent.ACTION_TIME_CHANGED ||
            intent.action == Intent.ACTION_TIMEZONE_CHANGED ||
            intent.action == Intent.ACTION_DATE_CHANGED) {
            val manager = AppWidgetManager.getInstance(context)
            manager.getAppWidgetIds(android.content.ComponentName(context, LumoraWidgetProvider::class.java))
                .forEach { updateOne(context, manager, it, manager.getAppWidgetOptions(it)) }
        }
    }

    private fun updateOne(context: Context, manager: AppWidgetManager, id: Int, options: Bundle?) {
        val opts = options ?: manager.getAppWidgetOptions(id)
        val width = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH)
        val height = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT)
        val layout = when {
            width >= 220 && height >= 220 -> R.layout.widget_4x4
            height > width && height >= 220 -> R.layout.widget_2x4
            width >= 220 -> R.layout.widget_4x2
            else -> R.layout.widget_2x2
        }
        val views = RemoteViews(context.packageName, layout)
        val open = Intent(context, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            context, id, open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, pending)
        manager.updateAppWidget(id, views)
    }
}
