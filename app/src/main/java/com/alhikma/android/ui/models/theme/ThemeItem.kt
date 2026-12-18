package com.alhikma.android.ui.models.theme

import androidx.annotation.StyleRes
import com.alhikma.android.ui.theme.colors.BaseColors

data class ThemeItem(
    val id: String,
    val title: Int,
    val color: BaseColors,
    @get:StyleRes val splashTheme: Int,
)
