package com.adioquino.nothingcalendar.widget.today

import com.adioquino.nothingcalendar.widget.presentation.WidgetAgendaOccurrence
import java.time.Instant
import java.time.ZoneId
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TodayAgendaDateLabelFormatterTest {
    private val now = Instant.parse("2026-11-05T23:30:00Z")
    private val formatter = TodayAgendaDateLabelFormatter(Locale.US, ZoneId.of("UTC"))

    @Test
    fun `today has no date label and ongoing uses now`() {
        assertNull(formatter.dateLabel(event("2026-11-05T23:45:00Z"), now))
        assertEquals("NOW", formatter.dateLabel(event("2026-11-05T23:00:00Z", ongoing = true), now))
    }

    @Test
    fun `tomorrow uses local date even less than one hour away`() {
        assertEquals("TOMORROW", formatter.dateLabel(event("2026-11-06T00:15:00Z"), now))
    }

    @Test
    fun `dates through next week use full weekday`() {
        assertEquals("SATURDAY", formatter.dateLabel(event("2026-11-07T09:00:00Z"), now))
        assertEquals("SUNDAY", formatter.dateLabel(event("2026-11-15T09:00:00Z"), now))
    }

    @Test
    fun `dates beyond next week use full month and two digit day`() {
        assertEquals("NOVEMBER 16", formatter.dateLabel(event("2026-11-16T09:00:00Z"), now))
        assertEquals("DECEMBER 08", formatter.dateLabel(event("2026-12-08T09:00:00Z"), now))
    }

    @Test
    fun `monday boundary includes following calendar week`() {
        val mondayNow = Instant.parse("2026-11-02T10:00:00Z")
        assertEquals("SUNDAY", formatter.dateLabel(event("2026-11-15T09:00:00Z"), mondayNow))
        assertEquals("NOVEMBER 16", formatter.dateLabel(event("2026-11-16T09:00:00Z"), mondayNow))
    }

    @Test
    fun `device timezone controls relative date`() {
        val losAngeles = TodayAgendaDateLabelFormatter(
            Locale.US,
            ZoneId.of("America/Los_Angeles"),
        )
        val localNow = Instant.parse("2026-11-06T07:30:00Z")

        assertEquals(
            "TOMORROW",
            losAngeles.dateLabel(event("2026-11-06T08:30:00Z"), localNow),
        )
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
