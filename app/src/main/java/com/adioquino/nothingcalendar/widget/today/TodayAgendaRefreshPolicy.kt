package com.adioquino.nothingcalendar.widget.today

import com.adioquino.nothingcalendar.widget.presentation.WidgetAgendaOccurrence
import java.time.Instant
import java.time.ZoneId

object TodayAgendaRefreshPolicy {
    fun nextRefreshAt(
        occurrences: List<WidgetAgendaOccurrence>,
        now: Instant,
        zoneId: ZoneId,
    ): Instant {
        val midnight = now.atZone(zoneId).toLocalDate().plusDays(1)
            .atStartOfDay(zoneId).toInstant()
        val nextBoundary = occurrences
            .asSequence()
            .flatMap { sequenceOf(it.startsAt, it.endsAt) }
            .filter { it.isAfter(now) }
            .minOrNull()
        return minOf(midnight, nextBoundary ?: midnight).plusSeconds(1)
    }
}
