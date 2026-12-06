package com.adioquino.nothingcalendar.widget.agenda

import java.time.Instant

data class AgendaRenderModel(
    val rows: List<AgendaRowModel>,
    val totalEligibleEvents: Int,
    val hiddenEventCount: Int,
    val showOverflow: Boolean,
)

data class AgendaRowModel(
    val eventId: Long,
    val occurrenceId: String,
    val title: String,
    val temporalLabel: String,
    val calendarColor: Int?,
    val startsAt: Instant,
    val endsAt: Instant,
    val isOngoing: Boolean = false,
)
