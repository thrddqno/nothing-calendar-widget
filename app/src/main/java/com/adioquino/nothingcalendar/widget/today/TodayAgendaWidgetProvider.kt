package com.adioquino.nothingcalendar.widget.today

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.adioquino.nothingcalendar.widget.render.BaseWidgetProvider
import com.adioquino.nothingcalendar.widget.render.WidgetKind
import com.adioquino.nothingcalendar.widget.render.WidgetUpdateCoordinator

class TodayAgendaWidgetProvider : BaseWidgetProvider(WidgetKind.TODAY_AGENDA) {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_WALLPAPER_COLORS) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, javaClass))
            WidgetUpdateCoordinator.recolor(context, manager, ids, goAsync())
            return
        }
        if (intent.action in REFRESH_ACTIONS) {
            val manager = AppWidgetManager.getInstance(context)
            val requestedId = intent.getIntExtra(
                TodayAgendaRefreshScheduler.EXTRA_APP_WIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID,
            )
            val ids = if (requestedId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                intArrayOf(requestedId)
            } else {
                manager.getAppWidgetIds(ComponentName(context, TodayAgendaWidgetProvider::class.java))
            }
            if (ids.isNotEmpty()) {
                WidgetUpdateCoordinator.update(
                    context,
                    manager,
                    ids,
                    WidgetKind.TODAY_AGENDA,
                    goAsync(),
                )
            }
            return
        }
        super.onReceive(context, intent)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        appWidgetIds.forEach { TodayAgendaRefreshScheduler.cancel(context, it) }
        super.onDeleted(context, appWidgetIds)
    }

    companion object {
        const val ACTION_WALLPAPER_COLORS = "com.adioquino.nothingcalendar.WALLPAPER_COLORS"
        private val REFRESH_ACTIONS = setOf(
            TodayAgendaRefreshScheduler.ACTION_REFRESH_BOUNDARY,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_BOOT_COMPLETED,
        )
    }
}
