package com.adioquino.nothingcalendar.widget.today

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TodayAgendaGeometryPolicyTest {
    @Test
    fun `minimum row contains title metadata gap and padding`() {
        val geometry = geometry(heightDp = 110, eventCount = 3)

        assertTrue(
            geometry.minimumRowHeightDp >=
                geometry.titleLineHeightDp + geometry.metadataLineHeightDp +
                TodayAgendaGeometryPolicy.ROW_VERTICAL_PADDING_DP * 2,
        )
        assertTrue(geometry.rowHeightDp >= geometry.minimumRowHeightDp)
        assertTrue(geometry.indicatorHeightDp <= geometry.rowHeightDp)
    }

    @Test
    fun `one through four rows fit expanded 4x2 height without intersection`() {
        (1..4).forEach { eventCount ->
            val geometry = geometry(heightDp = 155, eventCount = eventCount)

            assertEquals(eventCount, geometry.visibleEventRows)
            assertFalse(geometry.showOverflow)
            assertTrue(geometry.groupHeightDp <= geometry.innerHeightDp)
            assertTrue(geometry.rowHeightDp >= geometry.minimumRowHeightDp)
        }
    }

    @Test
    fun `short widget drops rows when every event starts a group`() {
        val geometry = TodayAgendaGeometryPolicy.calculate(
            availableWidthDp = 250,
            availableHeightDp = 110,
            fontScale = 1f,
            eligibleEventCount = 4,
            todayEventCount = 4,
            groupHeadingCount = 4,
        )

        assertEquals(2, geometry.visibleEventRows)
        assertTrue(geometry.showOverflow)
        assertEquals(2, geometry.hiddenEventCount)
        assertTrue(geometry.groupHeightDp <= geometry.innerHeightDp)
    }

    @Test
    fun `overflow height participates in capacity`() {
        val geometry = geometry(heightDp = 110, eventCount = 5)

        val occupiedHeight = geometry.headerHeightDp +
            geometry.visibleEventRows * geometry.rowHeightDp +
            geometry.overflowHeightDp
        assertTrue(geometry.showOverflow)
        assertTrue(occupiedHeight <= geometry.innerHeightDp)
    }

    @Test
    fun `font scaling increases measured lines and row footprint`() {
        val normal = geometry(heightDp = 155, eventCount = 4, fontScale = 1f)
        val large = geometry(heightDp = 155, eventCount = 4, fontScale = 1.3f)

        assertTrue(large.titleLineHeightDp > normal.titleLineHeightDp)
        assertTrue(large.metadataLineHeightDp > normal.metadataLineHeightDp)
        assertTrue(large.minimumRowHeightDp > normal.minimumRowHeightDp)
    }

    private fun geometry(
        heightDp: Int,
        eventCount: Int,
        fontScale: Float = 1f,
    ) = TodayAgendaGeometryPolicy.calculate(
        availableWidthDp = 250,
        availableHeightDp = heightDp,
        fontScale = fontScale,
        eligibleEventCount = eventCount,
        todayEventCount = eventCount,
    )
}
