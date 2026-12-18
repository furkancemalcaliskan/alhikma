package com.alhikma.android.ui.theme.colors

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

class ThemeDefaultColors : BaseColors() {
    private val greenPalette = ThemeGreenColors()
    private val lightAccent = Color(0xFF223862)
    private val darkAccent = Color(0xFFADC6FF)

    override fun lightColors(): ColorScheme = greenPalette.lightColors().copy(
        primary = lightAccent,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD9E3FA),
        onPrimaryContainer = Color(0xFF112445),
        inversePrimary = darkAccent,
        surfaceTint = lightAccent,
    )

    override fun darkColors(): ColorScheme = greenPalette.darkColors().copy(
        primary = darkAccent,
        onPrimary = Color(0xFF132C55),
        primaryContainer = Color(0xFF334C77),
        onPrimaryContainer = Color(0xFFD9E3FA),
        inversePrimary = lightAccent,
        surfaceTint = darkAccent,
    )
}
