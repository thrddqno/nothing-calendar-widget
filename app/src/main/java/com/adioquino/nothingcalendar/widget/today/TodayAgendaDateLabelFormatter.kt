package com.adioquino.nothingcalendar.widget.today

import com.adioquino.nothingcalendar.widget.presentation.WidgetAgendaOccurrence
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

class TodayAgendaDateLabelFormatter(
    private val locale: Locale,
    private val zoneId: ZoneId,
) {
    fun dateLabel(occurrence: WidgetAgendaOccurrence, now: Instant): String? {
        val ongoing = !occurrence.startsAt.isAfter(now) && occurrence.endsAt.isAfter(now)
        if (ongoing && !occurrence.isAllDay) return "NOW"
        val today = now.atZone(zoneId).toLocalDate()
        val eventDate = occurrence.calendarDate()
        if (eventDate == today) return null
        if (eventDate == today.plusDays(1)) return "TOMORROW"

        val endOfNextWeek = today
            .with(TemporalAdjusters.next(java.time.DayOfWeek.MONDAY))
            .plusDays(6)
        return if (!eventDate.isAfter(endOfNextWeek)) {
            eventDate.format(DateTimeFormatter.ofPattern("EEEE", locale)).uppercase(locale)
        } else {
            eventDate.format(DateTimeFormatter.ofPattern("MMMM dd", locale)).uppercase(locale)
        }
    }

    private fun WidgetAgendaOccurrence.calendarDate(): LocalDate = startsAt
        .atZone(if (isAllDay) ZoneOffset.UTC else zoneId)
        .toLocalDate()
}
