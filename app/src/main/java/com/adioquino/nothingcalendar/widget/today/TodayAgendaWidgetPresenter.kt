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
        val displayCandidateCount = candidates.displayCandidateCount
        val resolvedCapacity = TodayAgendaCapacityPolicy.calculate(
            availableWidthDp = availableWidthDp,
            availableHeightDp = availableHeightDp,
            fontScale = fontScale,
            eligibleEventCount = displayCandidateCount,
            todayEventCount = candidates.today.size,
            lineMetrics = lineMetrics,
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
                    AgendaRowModel(
                        eventId = occurrence.eventId,
                        occurrenceId = occurrence.occurrenceId,
                        title = formatted.title,
                        temporalLabel = eventFormatter.formatTimeOnly(occurrence, now),
                        calendarColor = occurrence.calendarColor,
                        startsAt = occurrence.startsAt,
                        endsAt = occurrence.endsAt,
                        isOngoing = !occurrence.startsAt.isAfter(now) && occurrence.endsAt.isAfter(now),
                    )
                },
                totalEligibleEvents = selected.size + resolvedCapacity.hiddenEventCount,
                hiddenEventCount = resolvedCapacity.hiddenEventCount,
                showOverflow = resolvedCapacity.showOverflow,
            )
        } else emptyAgenda()
        return TodayAgendaRenderModel(
            date = datePresenter.present(now),
            agenda = agenda,
            agendaStatus = if (status == TodayAgendaStatus.EVENTS && agenda.totalEligibleEvents == 0) {
                TodayAgendaStatus.EMPTY
            } else {
                status
            },
            capacity = resolvedCapacity,
            dateLabels = selected.map { dateLabelFormatter.dateLabel(it, now) },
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
)

enum class TodayAgendaStatus {
    EVENTS,
    EMPTY,
    LOADING,
    PERMISSION_DENIED,
    NO_CALENDARS,
    PROVIDER_FAILURE,
}
