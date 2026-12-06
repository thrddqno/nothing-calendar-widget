package com.adioquino.nothingcalendar

import android.app.Application
import android.app.WallpaperManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.database.ContentObserver
import android.os.Build
import android.provider.Settings
import android.os.Handler
import android.os.Looper
import com.adioquino.nothingcalendar.widget.render.WidgetRefreshRequester
import com.google.android.material.color.DynamicColors

class NothingCalendarApplication : Application() {
    private val handler = Handler(Looper.getMainLooper())
    private val refreshColors = Runnable {
        WidgetRefreshRequester.refreshTodayAgenda(this, wallpaperOnly = true)
    }

    override fun onCreate() {
        super.onCreate()
        DynamicColors.applyToActivitiesIfAvailable(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            registerReceiver(
                object : BroadcastReceiver() {
                    override fun onReceive(context: Context, intent: Intent) = scheduleColorRefresh()
                },
                IntentFilter("android.intent.action.OVERLAY_CHANGED").apply {
                    addDataScheme("package")
                    addDataSchemeSpecificPart("android", android.os.PatternMatcher.PATTERN_LITERAL)
                },
                null,
                handler,
                Context.RECEIVER_NOT_EXPORTED,
            )
            contentResolver.registerContentObserver(
                Settings.Secure.getUriFor("theme_customization_overlay_packages"),
                false,
                object : ContentObserver(handler) {
                    override fun onChange(selfChange: Boolean) = scheduleColorRefresh()
                },
            )
        }
        runCatching {
            WallpaperManager.getInstance(this).addOnColorsChangedListener({ _, which ->
                if (which and WallpaperManager.FLAG_SYSTEM != 0) scheduleColorRefresh()
            }, handler)
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        scheduleColorRefresh()
    }

    private fun scheduleColorRefresh() {
        handler.removeCallbacks(refreshColors)
        handler.postDelayed(refreshColors, 1_500L)
    }
}
