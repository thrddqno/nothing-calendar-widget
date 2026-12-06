package com.adioquino.nothingcalendar.theme

import android.app.WallpaperManager
import android.content.Context
import androidx.core.graphics.ColorUtils

class WallpaperThemeResolver(private val context: Context) : ThemeResolver {
    override fun resolve(): WidgetPalette {
        val fallback = AndroidThemeResolver(context).resolve()
        val seed = runCatching {
            WallpaperManager.getInstance(context)
                .getWallpaperColors(WallpaperManager.FLAG_SYSTEM)?.primaryColor?.toArgb()
        }.getOrNull() ?: return fallback
        return wallpaperPalette(seed, fallback)
    }
}

internal fun wallpaperPalette(seed: Int, fallback: WidgetPalette): WidgetPalette {
    val surface = ColorUtils.blendARGB(0xff0c1115.toInt(), seed, 0.16f)
    return fallback.copy(
        background = surface,
        panelBackground = ColorUtils.blendARGB(surface, 0xffe6f1f7.toInt(), 0.06f),
        primaryText = 0xfff2f6f8.toInt(),
        secondaryText = 0xffb3c2c9.toInt(),
        divider = ColorUtils.blendARGB(surface, 0xffc1d1d8.toInt(), 0.46f),
    )
}
