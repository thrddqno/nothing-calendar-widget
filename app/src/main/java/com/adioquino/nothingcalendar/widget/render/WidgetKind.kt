package com.adioquino.nothingcalendar.widget.render

import androidx.annotation.LayoutRes
import androidx.annotation.StringRes
import com.adioquino.nothingcalendar.R

enum class WidgetKind(
    @param:LayoutRes val layoutRes: Int,
    @param:StringRes val titleRes: Int,
    @param:StringRes val messageRes: Int,
) {
    TODAY_AGENDA(
        R.layout.widget_today_agenda,
        R.string.widget_today_agenda_name,
        R.string.widget_agenda_placeholder_message,
    ),
}
