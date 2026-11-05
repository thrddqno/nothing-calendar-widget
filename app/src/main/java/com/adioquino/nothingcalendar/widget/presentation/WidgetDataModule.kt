package com.adioquino.nothingcalendar.widget.presentation

import android.content.Context
import com.adioquino.nothingcalendar.calendar.data.AndroidCalendarPermissionChecker
import com.adioquino.nothingcalendar.calendar.data.CalendarDataModule
import com.adioquino.nothingcalendar.settings.DataStoreSettingsRepository
import com.adioquino.nothingcalendar.widget.render.WidgetKind
import com.adioquino.nothingcalendar.widget.today.TodayAgendaSelectionPolicy
import com.adioquino.nothingcalendar.widget.today.TodayAgendaCalendarObserver

object WidgetDataModule {
    fun loader(context: Context, kind: WidgetKind): WidgetDataLoader {
        val appContext = context.applicationContext
        if (kind == WidgetKind.TODAY_AGENDA) {
            TodayAgendaCalendarObserver.ensureRegistered(appContext)
        }
        val settingsRepository = DataStoreSettingsRepository(appContext)
        val permissionChecker = AndroidCalendarPermissionChecker(appContext)
        return WidgetDataLoader(
            calendarRepository = CalendarDataModule.repository(
                context = appContext,
                settingsRepository = settingsRepository,
                permissionChecker = permissionChecker,
            ),
            settingsRepository = settingsRepository,
            permissionChecker = permissionChecker,
            agendaLookahead = if (kind == WidgetKind.TODAY_AGENDA) {
                TodayAgendaSelectionPolicy.LOOKAHEAD
            } else {
                com.adioquino.nothingcalendar.widget.agenda.AgendaWindowPolicy.WINDOW_DURATION
            },
        )
    }
}
