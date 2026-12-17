package com.ibrahimdalxa.volumetoggle

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class VolumeToggleWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (id in appWidgetIds) {
            appWidgetManager.updateAppWidget(id, buildViews(context))
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TOGGLE) {
            val changed = RingerControl.toggle(context)
            if (!changed) {
                // No Do Not Disturb policy access yet: open the app so the
                // user can grant it from the permission button.
                val openApp = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(openApp)
            }
            updateAllWidgets(context)
        }
    }

    companion object {
        const val ACTION_TOGGLE = "com.ibrahimdalxa.volumetoggle.ACTION_TOGGLE"

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, VolumeToggleWidgetProvider::class.java)
            )
            for (id in ids) {
                manager.updateAppWidget(id, buildViews(context))
            }
        }

        private fun buildViews(context: Context): RemoteViews {
            val silent = RingerControl.isSilent(context)
            val views = RemoteViews(context.packageName, R.layout.widget_volume_toggle)
            views.setTextViewText(
                R.id.widgetIcon,
                if (silent) "\uD83D\uDD07" else "\uD83D\uDD0A"
            )
            views.setTextViewText(
                R.id.widgetStatus,
                context.getString(
                    if (silent) R.string.widget_silent else R.string.widget_sound_on
                )
            )
            val toggleIntent = Intent(context, VolumeToggleWidgetProvider::class.java).apply {
                action = ACTION_TOGGLE
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                0,
                toggleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widgetRoot, pendingIntent)
            return views
        }
    }
}
