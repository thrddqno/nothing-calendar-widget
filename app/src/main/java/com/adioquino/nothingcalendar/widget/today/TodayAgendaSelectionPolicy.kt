package com.adioquino.nothingcalendar.widget.today

import com.adioquino.nothingcalendar.widget.presentation.WidgetAgendaOccurrence
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

class TodayAgendaSelectionPolicy(
    private val zoneId: ZoneId,
    private val lookahead: Duration = LOOKAHEAD,
) {
    init {
        require(!lookahead.isZero && !lookahead.isNegative) { "Lookahead must be positive" }
    }

    fun candidates(
        occurrences: List<WidgetAgendaOccurrence>,
        now: Instant,
    ): TodayAgendaCandidates {
        val today = now.atZone(zoneId).toLocalDate()
        val windowEnd = now.plus(lookahead)
        val eligible = occurrences
            .asSequence()
            .filter { occurrence ->
                val active = if (occurrence.isAllDay) {
                    occurrence.endsAt.isAfter(today.atStartOfDay(ZoneOffset.UTC).toInstant())
                } else {
                    occurrence.endsAt.isAfter(now)
                }
                active && occurrence.startsAt.isBefore(windowEnd)
            }
            .distinctBy(WidgetAgendaOccurrence::occurrenceId)
            .sortedWith(
                compareBy<WidgetAgendaOccurrence>(WidgetAgendaOccurrence::startsAt)
                    .thenBy(WidgetAgendaOccurrence::endsAt)
                    .thenBy(WidgetAgendaOccurrence::eventId),
            )
            .toList()
        val (todayOccurrences, futureOccurrences) = eligible.partition { occurrence ->
            occurrence.touches(today)
        }
        return TodayAgendaCandidates(
            today = todayOccurrences,
            future = futureOccurrences.filter { it.calendarDate().isAfter(today) },
        )
    }

    fun select(
        candidates: TodayAgendaCandidates,
        visibleRows: Int,
    ): List<WidgetAgendaOccurrence> {
        if (visibleRows <= 0) return emptyList()
        val selectedToday = candidates.today.take(visibleRows)
        return selectedToday + candidates.future.take(visibleRows - selectedToday.size)
    }

    private fun WidgetAgendaOccurrence.calendarDate(): LocalDate = startsAt
        .atZone(if (isAllDay) ZoneOffset.UTC else zoneId)
        .toLocalDate()

    private fun WidgetAgendaOccurrence.touches(date: LocalDate): Boolean {
        val effectiveZone = if (isAllDay) ZoneOffset.UTC else zoneId
        val startDate = startsAt.atZone(effectiveZone).toLocalDate()
        val endDate = if (endsAt.isAfter(startsAt)) {
            endsAt.minusNanos(1).atZone(effectiveZone).toLocalDate()
        } else {
            startDate
        }
        return !date.isBefore(startDate) && !date.isAfter(endDate)
    }

    companion object {
        val LOOKAHEAD: Duration = Duration.ofDays(14)
        const val MAX_EVENT_ROWS = 4
    }
}

data class TodayAgendaCandidates(
    val today: List<WidgetAgendaOccurrence>,
    val future: List<WidgetAgendaOccurrence>,
) {
    val displayCandidateCount: Int
        get() = minOf(
            TodayAgendaSelectionPolicy.MAX_EVENT_ROWS,
            today.size + future.size,
        )
}
