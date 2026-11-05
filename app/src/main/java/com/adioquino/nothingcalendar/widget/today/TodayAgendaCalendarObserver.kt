package com.adioquino.nothingcalendar.widget.today

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.adioquino.nothingcalendar.widget.render.WidgetRefreshRequester
import java.util.concurrent.atomic.AtomicBoolean

object TodayAgendaCalendarObserver {
    private val registered = AtomicBoolean(false)

    fun ensureRegistered(context: Context) {
        val appContext = context.applicationContext
        if (registered.get()) return
        if (
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.READ_CALENDAR) !=
            PackageManager.PERMISSION_GRANTED
        ) return
        if (!registered.compareAndSet(false, true)) return

        try {
            appContext.contentResolver.registerContentObserver(
                CalendarContract.Events.CONTENT_URI,
                true,
                object : ContentObserver(Handler(Looper.getMainLooper())) {
                    override fun onChange(selfChange: Boolean) {
                        WidgetRefreshRequester.refreshTodayAgenda(appContext)
                    }
                },
            )
        } catch (_: SecurityException) {
            registered.set(false)
        }
    }
}
