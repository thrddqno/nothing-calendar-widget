package com.adioquino.nothingcalendar.widget.agenda

import com.adioquino.nothingcalendar.widget.presentation.WidgetAgendaOccurrence
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

class AgendaEventFormatter(
    private val locale: Locale,
    private val zoneId: ZoneId,
    private val use24HourTime: Boolean,
    private val strings: AgendaFormatStrings,
    private val includeEndTime: Boolean = false,
) {
    fun format(
        occurrence: WidgetAgendaOccurrence,
        now: Instant,
    ): FormattedAgendaEvent {
        val today = now.atZone(zoneId).toLocalDate()
        val eventDate = occurrence.localCalendarDate(zoneId)
        val ongoing = !occurrence.startsAt.isAfter(now) && occurrence.endsAt.isAfter(now)
        return FormattedAgendaEvent(
            title = occurrence.title.trim().ifEmpty { strings.untitledEvent },
            temporalLabel = when {
                occurrence.isAllDay -> formatAllDayDate(eventDate, today)
                ongoing -> strings.now
                else -> formatTimedDate(
                    startsAt = occurrence.startsAt,
                    endsAt = occurrence.endsAt,
                    eventDate = eventDate,
                    today = today,
                )
            },
        )
    }

    fun formatTimeOnly(
        occurrence: WidgetAgendaOccurrence,
        now: Instant,
    ): String {
        val ongoing = !occurrence.startsAt.isAfter(now) && occurrence.endsAt.isAfter(now)
        return when {
            occurrence.isAllDay -> strings.allDay
            ongoing -> ""
            else -> formatTime(occurrence.startsAt, occurrence.endsAt)
        }
    }

    private fun formatAllDayDate(eventDate: LocalDate, today: LocalDate): String = when (eventDate) {
        today -> strings.allDay
        today.plusDays(1) -> "${eventDate.weekdayLabel()} ${strings.allDay}"
        else -> "${eventDate.laterDateLabel()} · ${strings.allDay}"
    }

    private fun formatTimedDate(
        startsAt: Instant,
        endsAt: Instant,
        eventDate: LocalDate,
        today: LocalDate,
    ): String {
        val time = formatTime(startsAt, endsAt)
        return when (eventDate) {
            today -> time
            today.plusDays(1) -> "${eventDate.weekdayLabel()} $time"
            else -> "${eventDate.laterDateLabel()} · $time"
        }
    }

    private fun formatTime(startsAt: Instant, endsAt: Instant): String {
        val start = startsAt.atZone(zoneId)
        val end = endsAt.atZone(zoneId)
        return if (includeEndTime && start.toLocalDate() == end.toLocalDate()) {
            formatTimeRange(startsAt, endsAt)
        } else {
            start.format(timeFormatter())
        }
    }

    private fun timeFormatter(): DateTimeFormatter = DateTimeFormatter.ofPattern(
        if (use24HourTime) "HH:mm" else "h:mm a",
        locale,
    )

    private fun formatTimeRange(startsAt: Instant, endsAt: Instant): String {
        val start = startsAt.atZone(zoneId)
        val end = endsAt.atZone(zoneId)
        if (use24HourTime) {
            return "${start.format(timeFormatter())}–${end.format(timeFormatter())}"
        }
        val meridiemFormatter = DateTimeFormatter.ofPattern("a", locale)
        val startMeridiem = start.format(meridiemFormatter)
        val endMeridiem = end.format(meridiemFormatter)
        return if (startMeridiem == endMeridiem) {
            val clockFormatter = DateTimeFormatter.ofPattern("h:mm", locale)
            "${start.format(clockFormatter)}–${end.format(clockFormatter)} $endMeridiem"
        } else {
            "${start.format(timeFormatter())}–${end.format(timeFormatter())}"
        }
    }

    private fun LocalDate.weekdayLabel(): String = format(
        DateTimeFormatter.ofPattern("EEE", locale),
    ).uppercase(locale)

    private fun LocalDate.laterDateLabel(): String = format(
        DateTimeFormatter.ofPattern("EEE dd MMM", locale),
    ).uppercase(locale)

    private fun WidgetAgendaOccurrence.localCalendarDate(deviceZoneId: ZoneId): LocalDate =
        startsAt.atZone(if (isAllDay) ZoneOffset.UTC else deviceZoneId).toLocalDate()
}

data class AgendaFormatStrings(
    val allDay: String,
    val now: String,
    val untitledEvent: String,
)

data class FormattedAgendaEvent(
    val title: String,
    val temporalLabel: String,
)
