package com.adioquino.nothingcalendar.widget.today

import com.adioquino.nothingcalendar.widget.agenda.AgendaRenderModel
import com.adioquino.nothingcalendar.widget.agenda.AgendaEventFormatter
import com.adioquino.nothingcalendar.widget.agenda.AgendaRowModel
import com.adioquino.nothingcalendar.widget.presentation.WidgetLoadState
import com.adioquino.nothingcalendar.widget.presentation.WidgetSnapshot
import java.time.Instant

class TodayAgendaWidgetPresenter(
    private val datePresenter: TodayDatePresenter,
    private val eventFormatter: AgendaEventFormatter,
    private val selectionPolicy: TodayAgendaSelectionPolicy,
    private val dateLabelFormatter: TodayAgendaDateLabelFormatter,
) {
    fun present(
        state: WidgetLoadState,
        loadingSnapshot: WidgetSnapshot,
        now: Instant,
        availableWidthDp: Int,
        availableHeightDp: Int,
        fontScale: Float,
        lineMetrics: TodayAgendaLineMetrics? = null,
    ): TodayAgendaRenderModel {
        val snapshot = state.snapshotOr(loadingSnapshot)
        val status = state.agendaStatus()
        val candidates = selectionPolicy.candidates(snapshot.agenda.occurrences, now)
        val preview = selectionPolicy.select(candidates, candidates.displayCandidateCount)
        val headings = preview.mapIndexed { index, occurrence ->
            val date = dateLabelFormatter.groupDate(occurrence, now)
            val previous = preview.getOrNull(index - 1)?.let { dateLabelFormatter.groupDate(it, now) }
            dateLabelFormatter.groupLabel(occurrence, now).takeIf { date != previous }
        }
        val geometry = (preview.size downTo 0).firstNotNullOf { count ->
            TodayAgendaGeometryPolicy.calculate(
                availableWidthDp = availableWidthDp,
                availableHeightDp = availableHeightDp,
                fontScale = fontScale,
                eligibleEventCount = count,
                todayEventCount = candidates.today.size,
                lineMetrics = lineMetrics,
                groupHeadingCount = headings.take(count).count { it != null },
            ).takeIf { it.visibleEventRows == count }
        }
        val resolvedCapacity = TodayAgendaCapacity(
            geometry.visibleEventRows, geometry.rowHeightDp, geometry.showOverflow,
            geometry.hiddenEventCount, geometry.compact,
        )
        val selected = if (status == TodayAgendaStatus.EVENTS) {
            selectionPolicy.select(candidates, resolvedCapacity.visibleEventRows)
        } else {
            emptyList()
        }
        val agenda = if (status == TodayAgendaStatus.EVENTS) {
            AgendaRenderModel(
                rows = selected.map { occurrence ->
                    val formatted = eventFormatter.format(occurrence, now)
                    val ongoing = !occurrence.isAllDay && !occurrence.startsAt.isAfter(now) && occurrence.endsAt.isAfter(now)
                    AgendaRowModel(
                        eventId = occurrence.eventId,
                        occurrenceId = occurrence.occurrenceId,
                        title = formatted.title,
                        temporalLabel = if (ongoing) formatted.temporalLabel
                            else eventFormatter.formatTimeOnly(occurrence, now),
                        calendarColor = occurrence.calendarColor,
                        startsAt = occurrence.startsAt,
                        endsAt = occurrence.endsAt,
                        isOngoing = ongoing,
                    )
                },
                totalEligibleEvents = candidates.today.size + candidates.future.size,
                hiddenEventCount = resolvedCapacity.hiddenEventCount,
                showOverflow = resolvedCapacity.showOverflow,
            )
        } else emptyAgenda()
        return TodayAgendaRenderModel(
            date = datePresenter.present(now),
            agenda = agenda,
            agendaStatus = if (status == TodayAgendaStatus.EVENTS && preview.isEmpty()) {
                TodayAgendaStatus.EMPTY
            } else {
                status
            },
            capacity = resolvedCapacity,
            dateLabels = List(selected.size) { null },
            groupHeadings = headings.take(selected.size),
            geometry = geometry,
        )
    }

    private fun WidgetLoadState.snapshotOr(loadingSnapshot: WidgetSnapshot): WidgetSnapshot = when (this) {
        WidgetLoadState.Loading -> loadingSnapshot
        is WidgetLoadState.Ready -> snapshot
        is WidgetLoadState.NoUpcomingEvents -> snapshot
        is WidgetLoadState.PermissionDenied -> snapshot
        is WidgetLoadState.NoAvailableCalendars -> snapshot
        is WidgetLoadState.ProviderFailure -> snapshot
    }

    private fun WidgetLoadState.agendaStatus(): TodayAgendaStatus = when (this) {
        WidgetLoadState.Loading -> TodayAgendaStatus.LOADING
        is WidgetLoadState.Ready -> TodayAgendaStatus.EVENTS
        is WidgetLoadState.NoUpcomingEvents -> TodayAgendaStatus.EMPTY
        is WidgetLoadState.PermissionDenied -> TodayAgendaStatus.PERMISSION_DENIED
        is WidgetLoadState.NoAvailableCalendars -> TodayAgendaStatus.NO_CALENDARS
        is WidgetLoadState.ProviderFailure -> TodayAgendaStatus.PROVIDER_FAILURE
    }

    private fun emptyAgenda() = AgendaRenderModel(
        rows = emptyList(),
        totalEligibleEvents = 0,
        hiddenEventCount = 0,
        showOverflow = false,
    )

}

data class TodayAgendaRenderModel(
    val date: TodayDateModel,
    val agenda: AgendaRenderModel,
    val agendaStatus: TodayAgendaStatus,
    val capacity: TodayAgendaCapacity,
    val dateLabels: List<String?>,
    val groupHeadings: List<String?>,
    val geometry: TodayAgendaGeometry,
)

enum class TodayAgendaStatus {
    EVENTS,
    EMPTY,
    LOADING,
    PERMISSION_DENIED,
    NO_CALENDARS,
    PROVIDER_FAILURE,
}
