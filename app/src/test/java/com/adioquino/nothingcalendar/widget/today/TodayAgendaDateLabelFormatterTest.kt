package com.adioquino.nothingcalendar.widget.today

import com.adioquino.nothingcalendar.widget.presentation.WidgetAgendaOccurrence
import java.time.Instant
import java.time.ZoneId
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class TodayAgendaDateLabelFormatterTest {
    private val now = Instant.parse("2026-11-05T23:30:00Z")
    private val formatter = TodayAgendaDateLabelFormatter(Locale.US, ZoneId.of("UTC"))

    @Test
    fun `device timezone controls relative date`() {
        val losAngeles = TodayAgendaDateLabelFormatter(
            Locale.US,
            ZoneId.of("America/Los_Angeles"),
        )
        val localNow = Instant.parse("2026-11-06T07:30:00Z")

        assertEquals(
            "TOMORROW",
            losAngeles.groupLabel(event("2026-11-06T08:30:00Z"), localNow),
        )
    }

    @Test
    fun `group headings use compact reference labels`() {
        assertEquals("TODAY", formatter.groupLabel(event("2026-11-05T23:45:00Z"), now))
        assertEquals("TOMORROW", formatter.groupLabel(event("2026-11-06T09:00:00Z"), now))
        assertEquals("WEDNESDAY", formatter.groupLabel(event("2026-11-11T09:00:00Z"), now))
        assertEquals("NOV 12", formatter.groupLabel(event("2026-11-12T09:00:00Z"), now))
        assertEquals("DEC 08", formatter.groupLabel(event("2026-12-08T09:00:00Z"), now))
    }

    private fun event(start: String, ongoing: Boolean = false) = WidgetAgendaOccurrence(
        eventId = 1,
        occurrenceId = start,
        title = "Event",
        startsAt = Instant.parse(start),
        endsAt = Instant.parse(start).plusSeconds(3_600),
        isAllDay = false,
        calendarColor = null,
        isOngoing = ongoing,
    )
}
