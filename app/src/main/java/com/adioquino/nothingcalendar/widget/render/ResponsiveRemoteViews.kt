package com.adioquino.nothingcalendar.widget.render

import android.appwidget.AppWidgetManager
import android.os.Build
import android.util.SizeF
import android.widget.RemoteViews

object ResponsiveRemoteViews {
    fun update(
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        sizes: List<WidgetSize>,
        createViews: (WidgetSize) -> RemoteViews,
    ) {
        val distinctSizes = sizes.filter(WidgetSize::isValid).distinct()
        if (distinctSizes.isEmpty()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val variants = distinctSizes.associate { size ->
                SizeF(size.widthDp.toFloat(), size.heightDp.toFloat()) to createViews(size)
            }
            appWidgetManager.updateAppWidget(appWidgetId, RemoteViews(variants))
        } else {
            appWidgetManager.updateAppWidget(appWidgetId, createViews(distinctSizes.first()))
        }
    }
}
