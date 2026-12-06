package com.adioquino.nothingcalendar.widget.render

import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetKindTest {
    @Test
    fun `defines only Today Agenda`() {
        assertEquals(1, WidgetKind.entries.size)
        assertEquals(1, WidgetKind.entries.map(WidgetKind::layoutRes).toSet().size)
    }
}
