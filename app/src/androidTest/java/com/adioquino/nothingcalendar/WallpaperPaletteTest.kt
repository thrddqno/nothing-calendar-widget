package com.adioquino.nothingcalendar

import android.graphics.Color
import androidx.core.graphics.ColorUtils
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.adioquino.nothingcalendar.theme.AndroidThemeResolver
import com.adioquino.nothingcalendar.theme.wallpaperPalette
import com.adioquino.nothingcalendar.theme.resolveWallpaperPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WallpaperPaletteTest {
    @Test
    fun lightDarkAndSaturatedWallpapersProduceDistinctReadablePalettes() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val fallback = AndroidThemeResolver(context).resolve()
        val palettes = listOf(Color.BLACK, Color.WHITE, Color.RED, Color.CYAN)
            .map { wallpaperPalette(it, fallback) }

        assertTrue(palettes.map { it.background }.distinct().size >= 3)
        palettes.forEach { palette ->
            listOf(palette.background, palette.panelBackground).forEach { surface ->
                assertTrue(ColorUtils.calculateContrast(palette.primaryText, surface) >= 4.5)
                assertTrue(ColorUtils.calculateContrast(palette.secondaryText, surface) >= 4.5)
            }
        }
    }
    @Test
    fun systemPaletteTakesPriorityAndMissingColorsUseFallbacks() {
        val fallback = AndroidThemeResolver(InstrumentationRegistry.getInstrumentation().targetContext).resolve()

        assertEquals(wallpaperPalette(Color.BLUE, fallback), resolveWallpaperPalette(fallback, Color.BLUE) {
            error("Wallpaper colors should not be queried when system colors exist")
        })
        assertEquals(wallpaperPalette(Color.RED, fallback), resolveWallpaperPalette(fallback, null) { Color.RED })
        assertEquals(fallback, resolveWallpaperPalette(fallback, null) { null })
    }
}
