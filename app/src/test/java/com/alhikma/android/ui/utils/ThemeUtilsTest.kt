package com.alhikma.android.ui.utils

import androidx.compose.ui.graphics.Color
import com.alhikma.android.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class ThemeUtilsTest {
    @Test
    fun savedBlueUsesTheGreenSwatchAndPalette() {
        val green = ThemeUtils.themeItemFor("green")

        assertSame(green, ThemeUtils.themeItemFor("blue"))
        assertEquals(R.string.theme_green, green.title)
        assertEquals(Color(0xFF008B5B), green.color.lightColors().primary)
        assertEquals(Color(0xFF008B5B), green.color.darkColors().primary)
    }

    @Test
    fun savedDefaultUsesTheNavyPalette() {
        val default = ThemeUtils.themeItemFor("default")

        assertEquals(R.string.theme_default, default.title)
        assertEquals(Color(0xFF223862), default.color.lightColors().primary)
        assertEquals(Color(0xFFADC6FF), default.color.darkColors().primary)
    }

    @Test
    fun defaultChangesOnlyAccentRolesOnTheOriginalGreenPalette() {
        val greenColors = ThemeUtils.themeItemFor("green").color
        val defaultColors = ThemeUtils.themeItemFor("default").color
        val greenLight = greenColors.lightColors()
        val greenDark = greenColors.darkColors()

        assertEquals(Color(0xFFF2F2F2), greenLight.background)
        assertEquals(Color(0xFFFFFFFF), greenLight.surface)
        assertEquals(Color(0xFF101010), greenDark.background)
        assertEquals(Color(0xFF1A1A1A), greenDark.surface)

        for ((green, default) in listOf(
            greenLight to defaultColors.lightColors(),
            greenDark to defaultColors.darkColors(),
        )) {
            assertEquals(
                green.copy(
                    primary = default.primary,
                    onPrimary = default.onPrimary,
                    primaryContainer = default.primaryContainer,
                    onPrimaryContainer = default.onPrimaryContainer,
                    inversePrimary = default.inversePrimary,
                    surfaceTint = default.surfaceTint,
                ).toString(),
                default.toString(),
            )
            assertEquals(default.primary, default.surfaceTint)
        }
    }

    @Test
    fun eachBuiltInPaletteHasItsOwnSplashStyle() {
        val styles = ThemeUtils.themeItems.map { it.splashTheme }

        assertEquals(styles.size, styles.distinct().size)
        assertEquals(R.style.Theme_AlHikma_Splash_Green, ThemeUtils.themeItemFor("blue").splashTheme)
        assertEquals(R.style.Theme_AlHikma_Splash, ThemeUtils.themeItemFor("unknown").splashTheme)
    }
}
