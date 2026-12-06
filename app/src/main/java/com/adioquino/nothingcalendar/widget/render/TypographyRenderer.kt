
package com.adioquino.nothingcalendar.widget.render

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import android.util.TypedValue
import androidx.core.graphics.createBitmap
import com.adioquino.nothingcalendar.R
import com.adioquino.nothingcalendar.widget.today.TodayAgendaLineMetrics
import kotlin.math.ceil
import kotlin.math.max

class TypographyRenderer(
    private val context: Context,
) {
    private val dotoTypeface: Typeface by lazy {
        context.resources.getFont(R.font.doto_variable)
    }

    private val numericTypeface: Typeface by lazy {
        context.resources.getFont(R.font.gas)
    }

    fun render(
        text: String,
        textSizeSp: Float,
        color: Int,
        maxWidthDp: Float,
        weight: Int = 400,
        roundness: Int = 100,
        strokeWidthDp: Float = 0f,
        font: TypographyFont = TypographyFont.DOTO,
    ): Bitmap {
        val metrics = context.resources.displayMetrics
        val density = metrics.density

        val maxWidthPx = max(
            1,
            (maxWidthDp * density).toInt()
        )

        val paint = Paint(
            Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG
        ).apply {
            typeface = when (font) {
                TypographyFont.DOTO -> dotoTypeface
                TypographyFont.NUMERIC -> numericTypeface
            }
            if (font == TypographyFont.DOTO) {
                fontVariationSettings =
                    "'wght' ${weight.coerceIn(100, 900)}, " +
                        "'ROND' ${roundness.coerceIn(0, 100)}"
            }

            textSize = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                textSizeSp,
                metrics
            )

            this.color = color
            textAlign = Paint.Align.CENTER
            isFakeBoldText = false

            if (strokeWidthDp > 0f) {
                style = Paint.Style.FILL_AND_STROKE
                strokeWidth = strokeWidthDp * density
                strokeJoin = Paint.Join.ROUND
            } else {
                style = Paint.Style.FILL
            }
        }

        val bounds = Rect()
        paint.getTextBounds(text, 0, text.length, bounds)

        val horizontalPadding = 3f * density + paint.strokeWidth
        val verticalPadding = 2f * density + paint.strokeWidth

        val measuredWidth = paint.measureText(text)

        val desiredWidth = ceil(
            measuredWidth + horizontalPadding * 2
        ).toInt().coerceAtLeast(1)

        val bitmapWidth = desiredWidth.coerceAtMost(maxWidthPx)

        // Scale down only when text genuinely exceeds available width.
        if (desiredWidth > maxWidthPx) {
            val scale = maxWidthPx.toFloat() / desiredWidth
            paint.textSize *= scale
        }

        val fontMetrics = paint.fontMetrics

        val bitmapHeight = ceil(
            fontMetrics.descent - fontMetrics.ascent +
                    verticalPadding * 2
        ).toInt().coerceAtLeast(1)

        val bitmap = createBitmap(
            bitmapWidth,
            bitmapHeight,
            Bitmap.Config.ARGB_8888
        )

        val canvas = Canvas(bitmap)

        val baseline = verticalPadding - fontMetrics.ascent

        canvas.drawText(
            text,
            bitmapWidth / 2f,
            baseline,
            paint
        )

        return bitmap
    }

    fun renderAgendaMetadata(
        dateLabel: String?,
        timeLabel: String,
        dateTextSizeSp: Float,
        timeTextSizeSp: Float,
        color: Int,
        maxWidthDp: Float,
    ): Bitmap {
        val displayMetrics = context.resources.displayMetrics
        val density = displayMetrics.density
        val maxWidthPx = (maxWidthDp * density).toInt().coerceAtLeast(1)
        val horizontalPaddingPx = density
        val availableWidthPx = (maxWidthPx - horizontalPaddingPx * 2).coerceAtLeast(1f)
        val datePaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            typeface = dotoTypeface
            fontVariationSettings = "'wght' 600, 'ROND' 100"
            textSize = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                dateTextSizeSp,
                displayMetrics,
            )
            this.color = color
        }
        val timePaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            textSize = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                timeTextSizeSp,
                displayMetrics,
            )
            this.color = color
        }
        val requestedDate = dateLabel.orEmpty()
        val separator = if (requestedDate.isNotEmpty() && timeLabel.isNotEmpty()) " · " else ""
        val separatorWidth = timePaint.measureText(separator)
        val dateBudget = if (timeLabel.isEmpty()) {
            availableWidthPx
        } else {
            availableWidthPx * DATE_MAX_WIDTH_FRACTION
        }
        val renderedDate = TextUtils.ellipsize(
            requestedDate,
            datePaint,
            dateBudget,
            TextUtils.TruncateAt.END,
        ).toString()
        val dateWidth = datePaint.measureText(renderedDate)
        val timeBudget = (availableWidthPx - dateWidth - separatorWidth).coerceAtLeast(0f)
        val renderedTime = TextUtils.ellipsize(
            timeLabel,
            timePaint,
            timeBudget,
            TextUtils.TruncateAt.END,
        ).toString()

        val dateMetrics = datePaint.fontMetrics
        val timeMetrics = timePaint.fontMetrics
        val ascent = minOf(dateMetrics.ascent, timeMetrics.ascent)
        val descent = maxOf(dateMetrics.descent, timeMetrics.descent)
        val verticalPaddingPx = density
        val bitmapHeight = ceil(descent - ascent + verticalPaddingPx * 2)
            .toInt()
            .coerceAtLeast(1)
        val bitmap = createBitmap(maxWidthPx, bitmapHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val baseline = verticalPaddingPx - ascent
        var x = horizontalPaddingPx
        if (renderedDate.isNotEmpty()) {
            canvas.drawText(renderedDate, x, baseline, datePaint)
            x += dateWidth
        }
        if (separator.isNotEmpty() && renderedTime.isNotEmpty()) {
            canvas.drawText(separator, x, baseline, timePaint)
            x += separatorWidth
        }
        if (renderedTime.isNotEmpty()) {
            canvas.drawText(renderedTime, x, baseline, timePaint)
        }
        return bitmap
    }

    fun measureAgendaLineMetrics(
        titleTextSizeSp: Float,
        dateTextSizeSp: Float,
        timeTextSizeSp: Float,
        headerTextSizeSp: Float,
    ): TodayAgendaLineMetrics {
        val displayMetrics = context.resources.displayMetrics
        val density = displayMetrics.density
        fun textPaint(typeface: Typeface, textSizeSp: Float) = TextPaint(
            Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG,
        ).apply {
            this.typeface = typeface
            textSize = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                textSizeSp,
                displayMetrics,
            )
        }
        val titlePaint = textPaint(Typeface.create("sans-serif-medium", Typeface.NORMAL), titleTextSizeSp)
        val datePaint = textPaint(dotoTypeface, dateTextSizeSp)
        val timePaint = textPaint(Typeface.create("sans-serif", Typeface.NORMAL), timeTextSizeSp)
        val headerPaint = textPaint(dotoTypeface, headerTextSizeSp)
        fun lineHeightDp(paint: Paint, verticalPaddingDp: Float = 0f): Int {
            val fontMetrics = paint.fontMetrics
            return ceil(
                (fontMetrics.descent - fontMetrics.ascent) / density + verticalPaddingDp * 2,
            ).toInt().coerceAtLeast(1)
        }
        val dateMetrics = datePaint.fontMetrics
        val timeMetrics = timePaint.fontMetrics
        val metadataHeightDp = ceil(
            (maxOf(dateMetrics.descent, timeMetrics.descent) -
                minOf(dateMetrics.ascent, timeMetrics.ascent)) / density + 2f,
        ).toInt().coerceAtLeast(1)
        return TodayAgendaLineMetrics(
            titleLineHeightDp = lineHeightDp(titlePaint),
            metadataLineHeightDp = metadataHeightDp,
            headerLineHeightDp = lineHeightDp(headerPaint, verticalPaddingDp = 2f),
        )
    }

    fun renderAgendaGroupHeading(
        text: String,
        textSizeSp: Float,
        textColor: Int,
        separatorColor: Int,
        maxWidthDp: Float,
        showSeparator: Boolean,
    ): Bitmap {
        val displayMetrics = context.resources.displayMetrics
        val density = displayMetrics.density
        val widthPx = (maxWidthDp * density).toInt().coerceAtLeast(1)
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            typeface = dotoTypeface
            fontVariationSettings = "'wght' 600, 'ROND' 100"
            textSize = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                textSizeSp,
                displayMetrics,
            )
            color = textColor
        }
        val verticalPaddingPx = 2f * density
        val fontMetrics = textPaint.fontMetrics
        val heightPx = ceil(
            fontMetrics.descent - fontMetrics.ascent + verticalPaddingPx * 2,
        ).toInt().coerceAtLeast(1)
        val horizontalPaddingPx = density
        val renderedText = TextUtils.ellipsize(
            text,
            textPaint,
            widthPx * GROUP_LABEL_MAX_WIDTH_FRACTION,
            TextUtils.TruncateAt.END,
        ).toString()
        val textWidth = textPaint.measureText(renderedText)
        val baseline = verticalPaddingPx - fontMetrics.ascent
        val bitmap = createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawText(renderedText, horizontalPaddingPx, baseline, textPaint)
        if (showSeparator) {
            val lineStart = horizontalPaddingPx + textWidth + GROUP_SEPARATOR_GAP_DP * density
            if (lineStart < widthPx) {
                val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = separatorColor
                    strokeWidth = density.coerceAtLeast(1f)
                }
                canvas.drawLine(
                    lineStart,
                    heightPx / 2f,
                    widthPx.toFloat(),
                    heightPx / 2f,
                    linePaint,
                )
            }
        }
        return bitmap
    }

    private companion object {
        const val DATE_MAX_WIDTH_FRACTION = 0.62f
        const val GROUP_LABEL_MAX_WIDTH_FRACTION = 0.55f
        const val GROUP_SEPARATOR_GAP_DP = 5f
    }
}

enum class TypographyFont {
    DOTO,
    NUMERIC,
}
