
package com.adioquino.nothingcalendar.widget.render

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.util.TypedValue
import androidx.core.graphics.createBitmap
import com.adioquino.nothingcalendar.R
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
}

enum class TypographyFont {
    DOTO,
    NUMERIC,
}
