package com.adioquino.nothingcalendar.widget.render

import android.content.Context
import android.content.res.ColorStateList
import android.os.Build
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.adioquino.nothingcalendar.R
import com.adioquino.nothingcalendar.widget.agenda.AgendaIndicatorColorResolver
import com.adioquino.nothingcalendar.widget.agenda.AgendaRenderModel
import com.adioquino.nothingcalendar.widget.today.TodayAgendaGeometry

class TodayAgendaRemoteViewsRenderer(
    private val context: Context,
    private val typographyRenderer: TypographyRenderer,
) {
    fun applyGeometry(views: RemoteViews, geometry: TodayAgendaGeometry) {
        val density = context.resources.displayMetrics.density
        val outerPaddingPx = (geometry.outerPaddingDp * density).toInt()
        views.setViewPadding(
            R.id.widget_root,
            outerPaddingPx,
            outerPaddingPx,
            outerPaddingPx,
            outerPaddingPx,
        )
        ROW_IDS.forEach { rowId ->
            val verticalPaddingPx = (
                com.adioquino.nothingcalendar.widget.today.TodayAgendaGeometryPolicy
                    .ROW_VERTICAL_PADDING_DP * density
            ).toInt()
            views.setViewPadding(rowId, 0, verticalPaddingPx, 0, verticalPaddingPx)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            GROUP_IDS.forEach { setHeight(views, it, geometry.headerHeightDp) }
            setHeight(views, R.id.agenda_overflow, geometry.overflowHeightDp)
            ROW_IDS.forEach { setHeight(views, it, geometry.rowHeightDp) }
            TITLE_IDS.forEach { setHeight(views, it, geometry.titleLineHeightDp) }
            META_IDS.forEach { setHeight(views, it, geometry.metadataLineHeightDp) }
            ACCENT_IDS.forEach { setHeight(views, it, geometry.indicatorHeightDp) }
        }
    }

    fun renderEvents(
        views: RemoteViews,
        model: AgendaRenderModel,
        dateLabels: List<String?>,
        groupHeadings: List<String?>,
        geometry: TodayAgendaGeometry,
        metadataWidthDp: Float,
        backgroundColor: Int,
        highlightColor: Int,
        primaryTextColor: Int,
        secondaryTextColor: Int,
        separatorColor: Int,
    ) {
        views.setViewVisibility(R.id.agenda_empty_state, View.GONE)
        ROW_IDS.forEachIndexed { index, rowId ->
            val row = model.rows.getOrNull(index)
            val groupHeading = groupHeadings.getOrNull(index)
            views.setViewVisibility(
                GROUP_IDS[index],
                if (groupHeading == null) View.GONE else View.VISIBLE,
            )
            if (groupHeading != null) {
                views.setImageViewBitmap(
                    GROUP_IDS[index],
                    typographyRenderer.renderAgendaGroupHeading(
                        text = groupHeading,
                        textSizeSp = com.adioquino.nothingcalendar.widget.today
                            .TodayAgendaGeometryPolicy.HEADER_TEXT_SIZE_SP,
                        textColor = secondaryTextColor,
                        separatorColor = separatorColor,
                        maxWidthDp = metadataWidthDp,
                        showSeparator = index > 0,
                    ),
                )
                views.setContentDescription(GROUP_IDS[index], groupHeading)
            }
            views.setViewVisibility(rowId, if (row == null) View.GONE else View.VISIBLE)
            if (row == null) return@forEachIndexed

            val dateLabel = dateLabels.getOrNull(index)
            val metadataDescription = listOfNotNull(
                dateLabel,
                row.temporalLabel.takeIf(String::isNotEmpty),
            ).joinToString(" ")
            views.setTextViewText(TITLE_IDS[index], row.title)
            views.setTextViewTextSize(
                TITLE_IDS[index],
                TypedValue.COMPLEX_UNIT_SP,
                geometry.titleTextSizeSp,
            )
            views.setTextColor(TITLE_IDS[index], primaryTextColor)
            views.setImageViewBitmap(
                META_IDS[index],
                typographyRenderer.renderAgendaMetadata(
                    dateLabel = dateLabel,
                    timeLabel = row.temporalLabel,
                    dateTextSizeSp = DATE_TEXT_SIZE_SP,
                    timeTextSizeSp = geometry.metadataTextSizeSp,
                    color = secondaryTextColor,
                    maxWidthDp = metadataWidthDp,
                ),
            )
            views.setContentDescription(META_IDS[index], metadataDescription)
            views.setInt(
                ACCENT_IDS[index],
                "setColorFilter",
                AgendaIndicatorColorResolver.resolve(
                    row.calendarColor,
                    if (row.isOngoing) highlightColor else backgroundColor,
                    secondaryTextColor,
                ),
            )
            views.setInt(
                rowId,
                "setBackgroundResource",
                if (row.isOngoing) R.drawable.widget_current_event_background else 0,
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                views.setColorStateList(
                    rowId, "setBackgroundTintList",
                    if (row.isOngoing) ColorStateList.valueOf(highlightColor) else null,
                )
            }
        }
        views.setViewVisibility(
            R.id.agenda_overflow,
            if (model.showOverflow) View.VISIBLE else View.GONE,
        )
        if (model.showOverflow) {
            views.setTextViewText(
                R.id.agenda_overflow,
                context.getString(R.string.widget_more_events_compact, model.hiddenEventCount),
            )
            views.setTextColor(R.id.agenda_overflow, secondaryTextColor)
        }
    }

    fun renderMessage(views: RemoteViews, message: String, textColor: Int) {
        ROW_IDS.forEach { views.setViewVisibility(it, View.GONE) }
        GROUP_IDS.forEach { views.setViewVisibility(it, View.GONE) }
        views.setViewVisibility(R.id.agenda_overflow, View.GONE)
        views.setViewVisibility(R.id.agenda_empty_state, View.VISIBLE)
        views.setTextViewText(R.id.agenda_empty_state, message)
        views.setTextColor(R.id.agenda_empty_state, textColor)
    }

    private fun setHeight(views: RemoteViews, viewId: Int, heightDp: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            views.setViewLayoutHeight(viewId, heightDp.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
        }
    }

    companion object {
        const val DATE_TEXT_SIZE_SP = 6f
        val GROUP_IDS = intArrayOf(
            R.id.agenda_header,
            R.id.agenda_group_1,
            R.id.agenda_group_2,
            R.id.agenda_group_3,
        )
        val ROW_IDS = intArrayOf(
            R.id.agenda_row_0,
            R.id.agenda_row_1,
            R.id.agenda_row_2,
            R.id.agenda_row_3,
        )
        val TITLE_IDS = intArrayOf(
            R.id.agenda_title_0,
            R.id.agenda_title_1,
            R.id.agenda_title_2,
            R.id.agenda_title_3,
        )
        val META_IDS = intArrayOf(
            R.id.agenda_meta_0,
            R.id.agenda_meta_1,
            R.id.agenda_meta_2,
            R.id.agenda_meta_3,
        )
        val ACCENT_IDS = intArrayOf(
            R.id.agenda_accent_0,
            R.id.agenda_accent_1,
            R.id.agenda_accent_2,
            R.id.agenda_accent_3,
        )
    }
}
