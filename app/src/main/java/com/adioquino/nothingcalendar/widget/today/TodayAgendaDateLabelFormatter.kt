package com.adioquino.nothingcalendar.widget.today

import com.adioquino.nothingcalendar.widget.presentation.WidgetAgendaOccurrence
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

class TodayAgendaDateLabelFormatter(
    private val locale: Locale,
    private val zoneId: ZoneId,
) {
    fun groupLabel(occurrence: WidgetAgendaOccurrence, now: Instant): String {
        val today = now.atZone(zoneId).toLocalDate()
        val eventDate = groupDate(occurrence, now)
        return when {
            eventDate == today -> "TODAY"
            eventDate == today.plusDays(1) -> "TOMORROW"
            eventDate.isBefore(today.plusDays(7)) -> eventDate.label("EEEE")
            else -> eventDate.label("MMM dd")
        }
    }

    fun groupDate(occurrence: WidgetAgendaOccurrence, now: Instant): LocalDate =
        maxOf(occurrence.calendarDate(), now.atZone(zoneId).toLocalDate())

    private fun LocalDate.label(pattern: String): String =
        format(DateTimeFormatter.ofPattern(pattern, locale)).uppercase(locale)

    private fun WidgetAgendaOccurrence.calendarDate(): LocalDate = startsAt
        .atZone(if (isAllDay) ZoneOffset.UTC else zoneId)
        .toLocalDate()
}
