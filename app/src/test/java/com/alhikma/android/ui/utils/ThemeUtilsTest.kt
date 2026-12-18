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
    fun greenChangesOnlyAccentRolesInBothModes() {
        val defaultColors = ThemeUtils.themeItemFor("default").color
        val greenColors = ThemeUtils.themeItemFor("green").color

        for ((default, green) in listOf(
            defaultColors.lightColors() to greenColors.lightColors(),
            defaultColors.darkColors() to greenColors.darkColors(),
        )) {
            assertEquals(
                default.copy(
                    primary = green.primary,
                    onPrimary = green.onPrimary,
                    primaryContainer = green.primaryContainer,
                    onPrimaryContainer = green.onPrimaryContainer,
                    inversePrimary = green.inversePrimary,
                    surfaceTint = green.surfaceTint,
                ).toString(),
                green.toString(),
            )
            assertEquals(green.primary, green.surfaceTint)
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
