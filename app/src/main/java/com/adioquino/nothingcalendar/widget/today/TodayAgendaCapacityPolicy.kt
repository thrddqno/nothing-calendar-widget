package com.adioquino.nothingcalendar.widget.today

import com.adioquino.nothingcalendar.widget.agenda.AgendaCapacity

object TodayAgendaCapacityPolicy {
    fun calculate(
        availableWidthDp: Int,
        availableHeightDp: Int,
        fontScale: Float,
        eligibleEventCount: Int,
        todayEventCount: Int = eligibleEventCount,
        lineMetrics: TodayAgendaLineMetrics? = null,
    ): TodayAgendaCapacity {
        require(availableWidthDp >= 0) { "Available width must not be negative" }
        require(availableHeightDp >= 0) { "Available height must not be negative" }
        require(fontScale > 0f) { "Font scale must be positive" }
        require(eligibleEventCount >= 0) { "Event count must not be negative" }
        require(todayEventCount >= 0) { "Today event count must not be negative" }

        val geometry = TodayAgendaGeometryPolicy.calculate(
            availableWidthDp = availableWidthDp,
            availableHeightDp = availableHeightDp,
            fontScale = fontScale,
            eligibleEventCount = eligibleEventCount,
            todayEventCount = todayEventCount,
            lineMetrics = lineMetrics,
        )
        return TodayAgendaCapacity(
            visibleEventRows = geometry.visibleEventRows,
            eventRowHeightDp = geometry.rowHeightDp,
            showOverflow = geometry.showOverflow,
            hiddenEventCount = geometry.hiddenEventCount,
            compact = geometry.compact,
        )
    }
}

data class TodayAgendaCapacity(
    val visibleEventRows: Int,
    val eventRowHeightDp: Int,
    val showOverflow: Boolean,
    val hiddenEventCount: Int,
    val compact: Boolean,
) {
    fun asAgendaCapacity(): AgendaCapacity = AgendaCapacity(
        visibleEventRows = visibleEventRows,
        showOverflow = showOverflow,
        hiddenEventCount = hiddenEventCount,
    )
}
