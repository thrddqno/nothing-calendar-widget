package com.adioquino.nothingcalendar.widget.today

import com.adioquino.nothingcalendar.widget.presentation.WidgetAgendaOccurrence
import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class TodayAgendaRefreshPolicyTest {
    @Test
    fun `event boundary refreshes before midnight`() {
        val now = Instant.parse("2026-11-05T12:00:00Z")
        val occurrence = occurrence(
            "2026-11-05T13:00:00Z",
            "2026-11-05T14:00:00Z",
        )

        assertEquals(
            Instant.parse("2026-11-05T13:00:01Z"),
            TodayAgendaRefreshPolicy.nextRefreshAt(listOf(occurrence), now, ZoneId.of("UTC")),
        )
    }

    @Test
    fun `ongoing event refreshes when it ends`() {
        val now = Instant.parse("2026-11-05T13:30:00Z")
        val occurrence = occurrence(
            "2026-11-05T13:00:00Z",
            "2026-11-05T14:00:00Z",
        )

        assertEquals(
            Instant.parse("2026-11-05T14:00:01Z"),
            TodayAgendaRefreshPolicy.nextRefreshAt(listOf(occurrence), now, ZoneId.of("UTC")),
        )
    }

    @Test
    fun `local midnight wins over later event`() {
        val now = Instant.parse("2026-11-06T07:30:00Z")

        assertEquals(
            Instant.parse("2026-11-06T08:00:01Z"),
            TodayAgendaRefreshPolicy.nextRefreshAt(
                listOf(occurrence("2026-11-06T12:00:00Z", "2026-11-06T13:00:00Z")),
                now,
                ZoneId.of("America/Los_Angeles"),
            ),
        )
    }

    private fun occurrence(start: String, end: String) = WidgetAgendaOccurrence(
        eventId = 1,
        occurrenceId = start,
        title = "Event",
        startsAt = Instant.parse(start),
        endsAt = Instant.parse(end),
        isAllDay = false,
        calendarColor = null,
        isOngoing = false,
    )
}
