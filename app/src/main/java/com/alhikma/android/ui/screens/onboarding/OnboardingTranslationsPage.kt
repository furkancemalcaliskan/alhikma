package com.alhikma.android.ui.screens.onboarding

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.alhikma.android.ui.components.reader.SettingUpOverlay
import com.alhikma.android.ui.screens.settings.SettingsTranslationsScreen
import com.alhikma.android.ui.viewModels.SetupOverlayState

@Composable
internal fun OnboardingTranslationsPage(isCorpusReady: Boolean, setupOverlay: SetupOverlayState?) {
    if (isCorpusReady) {
        SettingsTranslationsScreen(embedded = true)
    } else {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            SettingUpOverlay(state = setupOverlay)
        }
    }
}
