package com.adioquino.nothingcalendar

import android.app.Application
import android.app.WallpaperManager
import android.os.Handler
import android.os.Looper
import com.adioquino.nothingcalendar.widget.render.WidgetRefreshRequester
import com.google.android.material.color.DynamicColors

class NothingCalendarApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        DynamicColors.applyToActivitiesIfAvailable(this)
        runCatching {
            WallpaperManager.getInstance(this).addOnColorsChangedListener({ _, which ->
                if (which and WallpaperManager.FLAG_SYSTEM != 0) {
                    WidgetRefreshRequester.refreshTodayAgenda(this, wallpaperOnly = true)
                }
            }, Handler(Looper.getMainLooper()))
        }
    }
}
