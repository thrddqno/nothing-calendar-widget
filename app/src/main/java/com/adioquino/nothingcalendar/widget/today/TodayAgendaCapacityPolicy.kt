package com.adioquino.nothingcalendar.widget.today

import com.adioquino.nothingcalendar.widget.agenda.AgendaCapacity
import com.adioquino.nothingcalendar.widget.render.WidgetKind
import com.adioquino.nothingcalendar.widget.render.WidgetLayoutMode
import com.adioquino.nothingcalendar.widget.render.WidgetResponsiveSizingPolicy
import com.adioquino.nothingcalendar.widget.render.WidgetSizingInput

object TodayAgendaCapacityPolicy {
    fun calculate(
        availableWidthDp: Int,
        availableHeightDp: Int,
        fontScale: Float,
        eligibleEventCount: Int,
        todayEventCount: Int = eligibleEventCount,
    ): TodayAgendaCapacity {
        require(availableWidthDp >= 0) { "Available width must not be negative" }
        require(availableHeightDp >= 0) { "Available height must not be negative" }
        require(fontScale > 0f) { "Font scale must be positive" }
        require(eligibleEventCount >= 0) { "Event count must not be negative" }
        require(todayEventCount >= 0) { "Today event count must not be negative" }

        val spec = WidgetResponsiveSizingPolicy.calculate(
            WidgetSizingInput(
                kind = WidgetKind.TODAY_AGENDA,
                availableWidthDp = availableWidthDp,
                availableHeightDp = availableHeightDp,
                fontScale = fontScale,
                availableAgendaEventCount = 0,
            ),
        )
        val fittingRows = if (spec.agendaRowHeightDp == 0) {
            0
        } else {
            (spec.agendaContentHeightDp / spec.agendaRowHeightDp)
                .coerceIn(0, spec.maxAgendaRows)
        }
        var visibleRows = minOf(fittingRows, eligibleEventCount)
        var hiddenToday = (todayEventCount - visibleRows).coerceAtLeast(0)
        if (
            hiddenToday > 0 &&
            spec.agendaContentHeightDp - visibleRows * spec.agendaRowHeightDp < spec.overflowHeightDp
        ) {
            visibleRows = (visibleRows - 1).coerceAtLeast(0)
            hiddenToday = (todayEventCount - visibleRows).coerceAtLeast(0)
        }
        val showOverflow = hiddenToday > 0 &&
            spec.agendaContentHeightDp - visibleRows * spec.agendaRowHeightDp >= spec.overflowHeightDp
        return TodayAgendaCapacity(
            visibleEventRows = visibleRows,
            eventRowHeightDp = spec.agendaRowHeightDp,
            showOverflow = showOverflow,
            hiddenEventCount = if (showOverflow) hiddenToday else 0,
            compact = spec.mode == WidgetLayoutMode.COMPACT,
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
