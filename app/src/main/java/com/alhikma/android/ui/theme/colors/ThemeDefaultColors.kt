package com.alhikma.android.ui.theme.colors

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

class ThemeDefaultColors : BaseColors() {
    override fun lightColors(): ColorScheme {
        return lightColorScheme(
            primary = Color(0xFF223862),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFD9E3FA),
            onPrimaryContainer = Color(0xFF112445),

            secondary = Color(0xFF505E78),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFDCE5F9),
            onSecondaryContainer = Color(0xFF162238),

            tertiary = Color(0xFF356376),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFBDE9FC),
            onTertiaryContainer = Color(0xFF0C3341),

            error = Color(0xFFBA1A1A),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),

            background = Color(0xFFF2F3F7),
            onBackground = Color(0xFF171C26),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF171C26),
            surfaceVariant = Color(0xFFE1E5EF),
            onSurfaceVariant = Color(0xFF444C5D),

            surfaceDim = Color(0xFFDBDFEA),
            surfaceBright = Color(0xFFFFFFFF),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF7F8FC),
            surfaceContainer = Color(0xFFF0F2F8),
            surfaceContainerHigh = Color(0xFFE8ECF4),
            surfaceContainerHighest = Color(0xFFE2E7F0),

            outline = Color(0xFF6E7789),
            outlineVariant = Color(0xFFC2CADB),
            inverseSurface = Color(0xFF2C323E),
            inverseOnSurface = Color(0xFFF0F2F8),
            inversePrimary = Color(0xFFADC6FF),
        )
    }

    override fun darkColors(): ColorScheme {
        return darkColorScheme(
            primary = Color(0xFFADC6FF),
            onPrimary = Color(0xFF132C55),
            primaryContainer = Color(0xFF334C77),
            onPrimaryContainer = Color(0xFFD9E3FA),

            secondary = Color(0xFFB9C7E4),
            onSecondary = Color(0xFF23314B),
            secondaryContainer = Color(0xFF374661),
            onSecondaryContainer = Color(0xFFDCE5F9),

            tertiary = Color(0xFFA0CDDF),
            onTertiary = Color(0xFF143B4A),
            tertiaryContainer = Color(0xFF254C5C),
            onTertiaryContainer = Color(0xFFBDE9FC),

            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6),

            background = Color(0xFF10131A),
            onBackground = Color(0xFFE4E8F0),
            surface = Color(0xFF171B22),
            onSurface = Color(0xFFE4E8F0),
            surfaceVariant = Color(0xFF3F4858),
            onSurfaceVariant = Color(0xFFC2CADB),

            surfaceDim = Color(0xFF10131A),
            surfaceBright = Color(0xFF383E4B),
            surfaceContainerLowest = Color(0xFF0D1016),
            surfaceContainerLow = Color(0xFF191E28),
            surfaceContainer = Color(0xFF222835),
            surfaceContainerHigh = Color(0xFF2D3442),
            surfaceContainerHighest = Color(0xFF373E4E),

            outline = Color(0xFF909BAF),
            outlineVariant = Color(0xFF424B5C),
            inverseSurface = Color(0xFFE4E8F0),
            inverseOnSurface = Color(0xFF2C323E),
            inversePrimary = Color(0xFF223862),
        )
    }
}
