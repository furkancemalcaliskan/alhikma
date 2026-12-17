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
}
