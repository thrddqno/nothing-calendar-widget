package com.adioquino.nothingcalendar.widget.today

import com.adioquino.nothingcalendar.widget.presentation.WidgetAgendaOccurrence
import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class TodayAgendaSelectionPolicyTest {
    private val now = Instant.parse("2026-11-05T12:00:00Z")
    private val policy = TodayAgendaSelectionPolicy(ZoneId.of("UTC"))

    @Test
    fun `today events take priority and future fills remaining rows`() {
        val occurrences = listOf(
            event(4, "2026-11-06T10:00:00Z"),
            event(2, "2026-11-05T14:00:00Z"),
            event(5, "2026-11-08T10:00:00Z"),
            event(1, "2026-11-05T13:00:00Z"),
            event(3, "2026-11-05T15:00:00Z"),
        )

        val result = policy.select(policy.candidates(occurrences, now), 4)

        assertEquals(listOf(1L, 2L, 3L, 4L), result.map { it.eventId })
    }

    @Test
    fun `four today events prevent future fill`() {
        val today = (1L..5L).mapIndexed { index, id ->
            event(id, "2026-11-05T${13 + index}:00:00Z")
        }
        val future = event(20, "2026-11-06T09:00:00Z")

        val result = policy.select(policy.candidates(today + future, now), 4)

        assertEquals(listOf(1L, 2L, 3L, 4L), result.map { it.eventId })
    }

    @Test
    fun `zero through ten today events never exceed four rows`() {
        (0..10).forEach { count ->
            val today = (1..count).map { id ->
                event(id.toLong(), "2026-11-05T${12 + id}:00:00Z")
            }
            val future = (1..4).map { id ->
                event(
                    (100 + id).toLong(),
                    "2026-11-06T${(8 + id).toString().padStart(2, '0')}:00:00Z",
                )
            }

            val result = policy.select(policy.candidates(today + future, now), 4)

            assertEquals(4, result.size)
            assertEquals(minOf(count, 4), result.count { it.eventId < 100 })
        }
    }

    @Test
    fun `completed duplicate and out of window occurrences are excluded`() {
        val duplicate = event(2, "2026-11-06T09:00:00Z")
        val occurrences = listOf(
            event(1, "2026-11-05T09:00:00Z", "2026-11-05T10:00:00Z"),
            duplicate,
            duplicate,
            event(3, "2026-11-20T09:00:00Z"),
        )

        val result = policy.candidates(occurrences, now)

        assertEquals(emptyList<WidgetAgendaOccurrence>(), result.today)
        assertEquals(listOf(2L), result.future.map { it.eventId })
    }

    @Test
    fun `ongoing multi-day and all-day occurrences belong to today`() {
        val ongoing = event(1, "2026-11-04T22:00:00Z", "2026-11-05T13:00:00Z", ongoing = true)
        val allDay = event(
            2,
            "2026-11-05T00:00:00Z",
            "2026-11-07T00:00:00Z",
            allDay = true,
        )

        val result = policy.candidates(listOf(ongoing, allDay), now)

        assertEquals(listOf(1L, 2L), result.today.map { it.eventId })
    }

    @Test
    fun `all-day event remains visible after UTC midnight while its local date is current`() {
        val evening = Instant.parse("2026-11-06T02:00:00Z")
        val localPolicy = TodayAgendaSelectionPolicy(ZoneId.of("America/Los_Angeles"))
        val allDay = event(1, "2026-11-05T00:00:00Z", "2026-11-06T00:00:00Z", allDay = true)

        assertEquals(listOf(allDay), localPolicy.candidates(listOf(allDay), evening).today)
    }

    private fun event(
        id: Long,
        start: String,
        end: String = Instant.parse(start).plusSeconds(3_600).toString(),
        allDay: Boolean = false,
        ongoing: Boolean = false,
    ) = WidgetAgendaOccurrence(
        eventId = id,
        occurrenceId = "$id:$start",
        title = "Event $id",
        startsAt = Instant.parse(start),
        endsAt = Instant.parse(end),
        isAllDay = allDay,
        calendarColor = null,
        isOngoing = ongoing,
    )
}
