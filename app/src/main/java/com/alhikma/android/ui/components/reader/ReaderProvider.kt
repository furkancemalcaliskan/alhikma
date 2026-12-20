package com.alhikma.android.ui.components.reader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alhikma.android.R
import com.alhikma.android.ui.components.common.Loader
import com.alhikma.android.ui.theme.ReaderContentTheme
import com.alhikma.android.ui.theme.ReaderPalette
import com.alhikma.android.ui.utils.ThemeUtils
import com.alhikma.android.ui.utils.app.LocalAppLocale
import com.alhikma.android.ui.viewModels.HadithSetupViewModel
import com.alhikma.android.ui.viewModels.SetupOverlayState


data class ReaderData(
    val containerColor: Color,
    val contentColor: Color,
)

val LocalReader = staticCompositionLocalOf<ReaderData> {
    error("LocalReader not provided")
}

@Composable
internal fun ReaderSetup(
    setupVm: HadithSetupViewModel = hiltViewModel(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val isSettingUp by setupVm.isSettingUp.collectAsStateWithLifecycle()
    val setupOverlay by setupVm.setupOverlay.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        setupVm.initializeHadiths(context)
    }

    if (isSettingUp) {
        SettingUpOverlay(state = setupOverlay)
        return
    }

    content()
}

@Composable
internal fun ReaderProvider(palette: ReaderPalette, content: @Composable () -> Unit) {
    ReaderContentTheme(palette) {
        CompositionLocalProvider(LocalReader provides readerSurfaceColors()) {
            ActionsProvider(content = content)
        }
    }
}

@Composable
internal fun readerSurfaceColors(): ReaderData =
    if (ThemeUtils.observeDarkTheme()) ReaderData(colorScheme.background, colorScheme.onBackground)
    else ReaderData(colorScheme.surface, colorScheme.onSurface)

@Composable
fun SettingUpOverlay(state: SetupOverlayState? = null) {
    val platformLocale = LocalAppLocale.current.platformLocale
    val messageRes = state?.messageRes ?: R.string.setting_up
    val progress = state?.progress

    val message = if (progress != null) {
        String.format(platformLocale, stringResource(messageRes), progress)
    } else {
        stringResource(messageRes)
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(horizontal = 32.dp),
        ) {
            if (progress != null) {
                CircularProgressIndicator(
                    progress = { progress / 100f },
                    modifier = Modifier.size(48.dp),
                    strokeWidth = 3.dp,
                    strokeCap = StrokeCap.Round,
                    color = colorScheme.primary,
                    trackColor = colorScheme.surfaceVariant,
                )
            } else {
                Loader(size = 48.dp)
            }

            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )

            Text(
                text = stringResource(R.string.setupDontClose),
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
