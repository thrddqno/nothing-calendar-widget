package com.adioquino.nothingcalendar.theme

data class WidgetPalette(
    val background: Int,
    val panelBackground: Int,
    val primaryText: Int,
    val secondaryText: Int,
    val accent: Int,
    val todayForeground: Int,
    val divider: Int,
    val border: Int = divider,
)
