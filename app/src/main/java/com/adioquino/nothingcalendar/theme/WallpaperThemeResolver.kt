package com.adioquino.nothingcalendar.theme

import android.app.WallpaperManager
import android.content.Context
import android.os.Build
import androidx.core.graphics.ColorUtils

class WallpaperThemeResolver(private val context: Context) : ThemeResolver {
    override fun resolve(): WidgetPalette = resolveWallpaperPalette(
        fallback = AndroidThemeResolver(context).resolve(),
        systemAccent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching { context.getColor(android.R.color.system_accent1_400) }.getOrNull()
        } else {
            null
        },
        wallpaperAccent = {
            runCatching {
                WallpaperManager.getInstance(context)
                    .getWallpaperColors(WallpaperManager.FLAG_SYSTEM)?.primaryColor?.toArgb()
            }.getOrNull()
        },
    )
}

internal fun resolveWallpaperPalette(
    fallback: WidgetPalette,
    systemAccent: Int?,
    wallpaperAccent: () -> Int?,
): WidgetPalette = (systemAccent ?: wallpaperAccent())?.let { wallpaperPalette(it, fallback) }
    ?: fallback

internal fun wallpaperPalette(seed: Int, fallback: WidgetPalette): WidgetPalette {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(seed, hsl)
    hsl[2] = 0.14f
    val surface = ColorUtils.HSLToColor(hsl)
    hsl[2] = 0.20f
    val highlight = ColorUtils.HSLToColor(hsl)
    hsl[2] = 0.38f
    val divider = ColorUtils.HSLToColor(hsl)
    hsl[2] = 0.57f
    val border = ColorUtils.HSLToColor(hsl)
    return fallback.copy(
        background = surface,
        panelBackground = highlight,
        primaryText = 0xfff2f6f8.toInt(),
        secondaryText = 0xffd6e0e6.toInt(),
        divider = divider,
        border = border,
    )
}
