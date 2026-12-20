package com.alhikma.android.ui.theme

import android.app.Activity
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.alhikma.android.ui.utils.ThemeUtils
import com.alhikma.android.ui.utils.app.LocalAppLocale
import com.alhikma.android.ui.utils.app.appLocaleFlow


@Composable
fun AlHikmaTheme(
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current

    val isDarkTheme = ThemeUtils.observeDarkTheme()
    val colorScheme = ThemeUtils.observeColorScheme(context, isDarkTheme)
    val appLocale by appLocaleFlow.collectAsState()

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window

            WindowCompat
                .getInsetsController(window, view)
                .apply {
                    isAppearanceLightStatusBars = !isDarkTheme
                    isAppearanceLightNavigationBars = !isDarkTheme
                }

        }
    }

    CompositionLocalProvider(LocalAppLocale provides appLocale) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = getAppTypography(),
            content = content,
        )
    }
}

@Composable
internal fun ReaderContentTheme(palette: ReaderPalette, content: @Composable () -> Unit) {
    val colors = palette.colors
    if (colors == null) {
        content()
        return
    }

    CompositionLocalProvider(
        LocalReaderPalette provides palette,
        LocalContentColor provides colors.onBackground,
    ) {
        MaterialTheme(colorScheme = colors, content = content)
    }
}
