package com.adioquino.nothingcalendar.widget.render

import android.appwidget.AppWidgetManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import com.adioquino.nothingcalendar.theme.WidgetPalette
import android.widget.RemoteViews
import com.adioquino.nothingcalendar.R
import com.adioquino.nothingcalendar.navigation.AppNavigation
import com.adioquino.nothingcalendar.theme.WallpaperThemeResolver
import com.adioquino.nothingcalendar.theme.ThemeResolver
import com.adioquino.nothingcalendar.widget.presentation.WidgetLoadState
import com.adioquino.nothingcalendar.widget.presentation.WidgetSnapshotFactory
import com.adioquino.nothingcalendar.widget.today.TodayAgendaStatus
import com.adioquino.nothingcalendar.widget.today.TodayAgendaDateLabelFormatter
import com.adioquino.nothingcalendar.widget.today.TodayAgendaGeometryPolicy
import com.adioquino.nothingcalendar.widget.today.TodayAgendaSelectionPolicy
import com.adioquino.nothingcalendar.widget.today.TodayAgendaWidgetPresenter
import com.adioquino.nothingcalendar.widget.today.TodayDatePresenter
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.WeekFields
import java.util.Locale

class TodayAgendaWidgetRenderingEngine(
    private val context: Context,
    private val themeResolver: ThemeResolver = WallpaperThemeResolver(context),
) : WidgetRenderingEngine {
    override fun render(
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        kind: WidgetKind,
        state: WidgetLoadState,
    ) {
        val typographyRenderer = TypographyRenderer(context)
        require(kind == WidgetKind.TODAY_AGENDA) {
            "Today agenda renderer only supports today agenda widgets"
        }
        val palette = themeResolver.resolve()
        val sizes = WidgetSizeResolver.resolve(
            appWidgetManager.getAppWidgetOptions(appWidgetId),
            WidgetSize(DEFAULT_WIDTH_DP, DEFAULT_HEIGHT_DP),
        )
        val now = Instant.now()
        val zoneId = ZoneId.systemDefault()
        val fontScale = context.resources.configuration.fontScale
        val loadingSnapshot = WidgetSnapshotFactory.empty(
            now = now,
            zoneId = zoneId,
            firstDayOfWeek = localeFirstDayOfWeek(),
        )
        val calendarIntent = AppNavigation.calendarPendingIntent(context, now)
        ResponsiveRemoteViews.update(appWidgetManager, appWidgetId, sizes) { size ->
            val lineMetrics = typographyRenderer.measureAgendaLineMetrics(
                titleTextSizeSp = TodayAgendaGeometryPolicy.TITLE_TEXT_SIZE_SP,
                dateTextSizeSp = TodayAgendaRemoteViewsRenderer.DATE_TEXT_SIZE_SP,
                timeTextSizeSp = TodayAgendaGeometryPolicy.METADATA_TEXT_SIZE_SP,
                headerTextSizeSp = TodayAgendaGeometryPolicy.HEADER_TEXT_SIZE_SP,
            )
            val model = TodayAgendaWidgetPresenter(
                datePresenter = TodayDatePresenter(Locale.getDefault(), zoneId),
                eventFormatter = createTodayAgendaEventFormatter(context, includeEndTime = true),
                selectionPolicy = TodayAgendaSelectionPolicy(zoneId),
                dateLabelFormatter = TodayAgendaDateLabelFormatter(Locale.getDefault(), zoneId),
            ).present(
                state = state,
                loadingSnapshot = loadingSnapshot,
                now = now,
                availableWidthDp = size.widthDp,
                availableHeightDp = size.heightDp,
                fontScale = fontScale,
                lineMetrics = lineMetrics,
            )
            val geometry = model.geometry

            val dayBitmap = typographyRenderer.render(
                text = model.date.day,
                textSizeSp = when {
                    fontScale >= 1.5f -> 30f
                    fontScale >= 1.3f -> 34f
                    else -> 48f
                },
                color = palette.primaryText,
                maxWidthDp = size.widthDp * 0.30f,
                weight = 900,
                font = TypographyFont.NUMERIC,
            )

            val monthBitmap = typographyRenderer.render(
                text = model.date.month,
                textSizeSp = if (geometry.compact) 14f else 18f,
                color = palette.secondaryText,
                maxWidthDp = size.widthDp * 0.30f,
                weight = 600,
                roundness = 100,
                strokeWidthDp = 0.5f,
            )

            val weekdayBitmap = typographyRenderer.render(
                text = model.date.weekday,
                textSizeSp = 16f,
                color = palette.secondaryText,
                maxWidthDp = size.widthDp * 0.30f,
                weight = 600,
                roundness = 100,
                strokeWidthDp = 0.2f,
            )

            val views = RemoteViews(context.packageName, R.layout.widget_today_agenda).apply {
                setImageViewBitmap(R.id.today_wallpaper_surface, surfaceBitmap(size, palette))
                setInt(R.id.today_divider, "setBackgroundColor", palette.divider)

                setImageViewBitmap(
                    R.id.today_weekday_image,
                    weekdayBitmap,
                )

                setContentDescription(
                    R.id.today_weekday_image,
                    model.date.weekday,
                )

                setImageViewBitmap(R.id.today_month_image, monthBitmap)
                setContentDescription(R.id.today_month_image, model.date.month)

                setImageViewBitmap(
                    R.id.today_day_image,
                    dayBitmap,
                )

                setContentDescription(
                    R.id.today_day_image,
                    model.date.day,
                )

                setOnClickPendingIntent(R.id.widget_root, AppNavigation.settingsPendingIntent(context))
                setOnClickPendingIntent(R.id.today_date_section, calendarIntent)
                TodayAgendaRemoteViewsRenderer.GROUP_IDS.forEach { groupId ->
                    setOnClickPendingIntent(groupId, calendarIntent)
                }
            }
            val agendaRenderer = TodayAgendaRemoteViewsRenderer(context, typographyRenderer)
            agendaRenderer.applyGeometry(views, geometry)
            if (model.agendaStatus == TodayAgendaStatus.EVENTS) {
                agendaRenderer.renderEvents(
                    views = views,
                    model = model.agenda,
                    dateLabels = model.dateLabels,
                    groupHeadings = model.groupHeadings,
                    geometry = geometry,
                    metadataWidthDp = metadataWidthDp(size.widthDp, geometry.outerPaddingDp),
                    backgroundColor = palette.background,
                    highlightColor = palette.panelBackground,
                    primaryTextColor = palette.primaryText,
                    secondaryTextColor = palette.secondaryText,
                    separatorColor = palette.divider,
                )
                model.agenda.rows.forEachIndexed { index, row ->
                    views.setOnClickPendingIntent(
                        EVENT_ROW_IDS[index],
                        AppNavigation.eventPendingIntent(
                            context = context,
                            eventId = row.eventId,
                            startsAt = row.startsAt,
                            endsAt = row.endsAt,
                        ),
                    )
                }
                if (model.agenda.showOverflow) {
                    views.setTextViewText(
                        R.id.agenda_overflow,
                        context.getString(
                            R.string.widget_more_events_compact,
                            model.agenda.hiddenEventCount,
                        ),
                    )
                    views.setOnClickPendingIntent(R.id.agenda_overflow, calendarIntent)
                }
            } else {
                agendaRenderer.renderMessage(
                    views = views,
                    message = model.agendaStatus.message(),
                    textColor = palette.secondaryText,
                )
            }
            views
        }
    }

    private fun surfaceBitmap(size: WidgetSize, palette: WidgetPalette): Bitmap {
        val bitmap = Bitmap.createBitmap(size.widthDp, size.heightDp, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val density = context.resources.displayMetrics.density
        val radius = context.resources.getDimension(R.dimen.widget_outer_corner_radius) / density
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.background }
        val right = size.widthDp - 0.5f
        val bottom = size.heightDp - 0.5f
        canvas.drawRoundRect(0.5f, 0.5f, right, bottom, radius, radius, paint)
        paint.color = palette.divider
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        canvas.drawRoundRect(0.5f, 0.5f, right, bottom, radius, radius, paint)
        return bitmap
    }

    private fun TodayAgendaStatus.message(): String = when (this) {
        TodayAgendaStatus.EMPTY -> context.getString(R.string.widget_today_agenda_empty)
        TodayAgendaStatus.LOADING -> context.getString(R.string.widget_loading_compact)
        TodayAgendaStatus.PERMISSION_DENIED -> {
            context.getString(R.string.widget_calendar_access_required)
        }
        TodayAgendaStatus.NO_CALENDARS -> context.getString(R.string.widget_no_calendars_available)
        TodayAgendaStatus.PROVIDER_FAILURE -> context.getString(R.string.widget_provider_failure)
        TodayAgendaStatus.EVENTS -> error("Event status does not have a message")
    }

    private fun localeFirstDayOfWeek(): DayOfWeek = when (
        WeekFields.of(Locale.getDefault()).firstDayOfWeek
    ) {
        DayOfWeek.SUNDAY -> DayOfWeek.SUNDAY
        else -> DayOfWeek.MONDAY
    }

    private fun metadataWidthDp(widgetWidthDp: Int, outerPaddingDp: Int): Float {
        val density = context.resources.displayMetrics.density
        val dividerWidthDp = context.resources.getDimension(R.dimen.widget_divider_thickness) / density
        val dividerMarginDp = context.resources.getDimension(R.dimen.widget_space_md) / density
        val weightedWidthDp = (
            widgetWidthDp - outerPaddingDp * 2 - dividerWidthDp - dividerMarginDp * 2
        ).coerceAtLeast(0f)
        val agendaWidthDp = weightedWidthDp * AGENDA_WEIGHT / TOTAL_COLUMN_WEIGHT
        return (
            agendaWidthDp - AGENDA_HORIZONTAL_PADDING_DP * 2 -
                INDICATOR_WIDTH_DP - INDICATOR_END_MARGIN_DP
        ).coerceAtLeast(MIN_METADATA_WIDTH_DP)
    }

    private companion object {
        const val DEFAULT_WIDTH_DP = 250
        const val DEFAULT_HEIGHT_DP = 110
        const val AGENDA_WEIGHT = 70f
        const val TOTAL_COLUMN_WEIGHT = 100f
        const val AGENDA_HORIZONTAL_PADDING_DP = 12f
        const val INDICATOR_WIDTH_DP = 3f
        const val INDICATOR_END_MARGIN_DP = 7f
        const val MIN_METADATA_WIDTH_DP = 48f

        val EVENT_ROW_IDS = intArrayOf(
            R.id.agenda_row_0,
            R.id.agenda_row_1,
            R.id.agenda_row_2,
            R.id.agenda_row_3,
        )
    }
}
