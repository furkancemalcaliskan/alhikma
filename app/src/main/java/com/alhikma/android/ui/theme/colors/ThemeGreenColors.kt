package com.alhikma.android.ui.theme.colors

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

class ThemeGreenColors : BaseColors() {
    private val base = ThemeDefaultColors()
    private val accent = Color(0xFF008B5B)

    override fun lightColors(): ColorScheme = base.lightColors().copy(
        primary = accent,
        onPrimary = Color.Black,
        primaryContainer = Color(0xFFB8F2D7),
        onPrimaryContainer = Color(0xFF002116),
        inversePrimary = Color(0xFF5FE0AA),
        surfaceTint = accent,
    )

    override fun darkColors(): ColorScheme = base.darkColors().copy(
        primary = accent,
        onPrimary = Color.Black,
        primaryContainer = Color(0xFF005C3D),
        onPrimaryContainer = Color(0xFFB8F2D7),
        inversePrimary = Color(0xFF5FE0AA),
        surfaceTint = accent,
    )
}
