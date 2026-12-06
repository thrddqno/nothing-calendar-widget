package com.adioquino.nothingcalendar.widget.today

import kotlin.math.ceil
import kotlin.math.floor

object TodayAgendaGeometryPolicy {
    fun calculate(
        availableWidthDp: Int,
        availableHeightDp: Int,
        fontScale: Float,
        eligibleEventCount: Int,
        todayEventCount: Int = eligibleEventCount,
        lineMetrics: TodayAgendaLineMetrics? = null,
        groupHeadingCount: Int = if (eligibleEventCount > 0) 1 else 0,
    ): TodayAgendaGeometry {
        require(availableWidthDp >= 0) { "Available width must not be negative" }
        require(availableHeightDp >= 0) { "Available height must not be negative" }
        require(fontScale > 0f) { "Font scale must be positive" }
        require(eligibleEventCount >= 0) { "Event count must not be negative" }
        require(todayEventCount >= 0) { "Today event count must not be negative" }
        require(groupHeadingCount in 0..eligibleEventCount) {
            "Group heading count must be between zero and event count"
        }

        val compact = availableWidthDp < COMPACT_WIDTH_DP || fontScale >= 1.3f
        val outerPaddingDp = if (compact) 4 else 6
        val titleTextSizeSp = TITLE_TEXT_SIZE_SP
        val metadataTextSizeSp = METADATA_TEXT_SIZE_SP
        val titleLineHeightDp = lineMetrics?.titleLineHeightDp
            ?: lineHeight(titleTextSizeSp, fontScale, TITLE_LINE_HEIGHT_RATIO)
        val metadataLineHeightDp = lineMetrics?.metadataLineHeightDp
            ?: lineHeight(metadataTextSizeSp, fontScale, METADATA_LINE_HEIGHT_RATIO)
        val contentHeightDp = titleLineHeightDp + INTERLINE_GAP_DP + metadataLineHeightDp
        val minimumRowHeightDp = contentHeightDp + ROW_VERTICAL_PADDING_DP * 2
        val headerHeightDp = lineMetrics?.headerLineHeightDp
            ?: lineHeight(HEADER_TEXT_SIZE_SP, fontScale, METADATA_LINE_HEIGHT_RATIO)
        val overflowHeightDp = lineHeight(OVERFLOW_TEXT_SIZE_SP, fontScale, METADATA_LINE_HEIGHT_RATIO)
        val innerHeightDp = (availableHeightDp - outerPaddingDp * 2).coerceAtLeast(0)
        val headingsHeightDp = headerHeightDp * groupHeadingCount
        val rowsAreaHeightDp = (innerHeightDp - headingsHeightDp).coerceAtLeast(0)
        val fittingRows = floor(rowsAreaHeightDp / minimumRowHeightDp.toDouble())
            .toInt()
            .coerceIn(0, MAX_EVENT_ROWS)

        var visibleRows = minOf(fittingRows, eligibleEventCount)
        var hiddenToday = (todayEventCount - visibleRows).coerceAtLeast(0)
        if (
            hiddenToday > 0 &&
            rowsAreaHeightDp - visibleRows * minimumRowHeightDp < overflowHeightDp
        ) {
            visibleRows = (visibleRows - 1).coerceAtLeast(0)
            hiddenToday = (todayEventCount - visibleRows).coerceAtLeast(0)
        }
        val showOverflow = hiddenToday > 0 &&
            rowsAreaHeightDp - visibleRows * minimumRowHeightDp >= overflowHeightDp
        val reservedOverflowHeightDp = if (showOverflow) overflowHeightDp else 0
        val distributableHeightDp = (
            rowsAreaHeightDp - reservedOverflowHeightDp
        ).coerceAtLeast(0)
        val rowHeightDp = if (visibleRows == 0) {
            minimumRowHeightDp
        } else {
            (distributableHeightDp / visibleRows)
                .coerceIn(minimumRowHeightDp, minimumRowHeightDp + MAX_ROW_EXPANSION_DP)
        }
        val groupHeightDp = headingsHeightDp +
            visibleRows * rowHeightDp + reservedOverflowHeightDp

        return TodayAgendaGeometry(
            compact = compact,
            outerPaddingDp = outerPaddingDp,
            headerHeightDp = headerHeightDp,
            groupHeadingCount = groupHeadingCount,
            titleTextSizeSp = titleTextSizeSp,
            metadataTextSizeSp = metadataTextSizeSp,
            titleLineHeightDp = titleLineHeightDp,
            metadataLineHeightDp = metadataLineHeightDp,
            minimumRowHeightDp = minimumRowHeightDp,
            rowHeightDp = rowHeightDp,
            indicatorHeightDp = contentHeightDp,
            overflowHeightDp = overflowHeightDp,
            visibleEventRows = visibleRows,
            showOverflow = showOverflow,
            hiddenEventCount = if (showOverflow) hiddenToday else 0,
            groupHeightDp = groupHeightDp,
            innerHeightDp = innerHeightDp,
        )
    }

    private fun lineHeight(textSizeSp: Float, fontScale: Float, ratio: Float): Int =
        ceil(textSizeSp * fontScale * ratio).toInt().coerceAtLeast(1)

    const val HEADER_TEXT_SIZE_SP = 6f
    const val TITLE_TEXT_SIZE_SP = 9f
    const val METADATA_TEXT_SIZE_SP = 7f
    const val MAX_EVENT_ROWS = 4
    const val ROW_VERTICAL_PADDING_DP = 1
    private const val COMPACT_WIDTH_DP = 240
    private const val TITLE_LINE_HEIGHT_RATIO = 1.18f
    private const val METADATA_LINE_HEIGHT_RATIO = 1.25f
    private const val INTERLINE_GAP_DP = 0
    private const val OVERFLOW_TEXT_SIZE_SP = 9f
    private const val MAX_ROW_EXPANSION_DP = 2
}

data class TodayAgendaGeometry(
    val compact: Boolean,
    val outerPaddingDp: Int,
    val headerHeightDp: Int,
    val groupHeadingCount: Int,
    val titleTextSizeSp: Float,
    val metadataTextSizeSp: Float,
    val titleLineHeightDp: Int,
    val metadataLineHeightDp: Int,
    val minimumRowHeightDp: Int,
    val rowHeightDp: Int,
    val indicatorHeightDp: Int,
    val overflowHeightDp: Int,
    val visibleEventRows: Int,
    val showOverflow: Boolean,
    val hiddenEventCount: Int,
    val groupHeightDp: Int,
    val innerHeightDp: Int,
)

data class TodayAgendaLineMetrics(
    val titleLineHeightDp: Int,
    val metadataLineHeightDp: Int,
    val headerLineHeightDp: Int,
) {
    init {
        require(titleLineHeightDp > 0) { "Title line height must be positive" }
        require(metadataLineHeightDp > 0) { "Metadata line height must be positive" }
        require(headerLineHeightDp > 0) { "Header line height must be positive" }
    }
}
