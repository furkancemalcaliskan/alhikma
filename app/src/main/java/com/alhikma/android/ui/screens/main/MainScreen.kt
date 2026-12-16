package com.alhikma.android.ui.screens.main

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.alhikma.android.ui.components.LastCrashReportDialog
import com.alhikma.android.ui.components.appbars.MainBottomNavigationBar
import com.alhikma.android.ui.components.reader.SettingUpOverlay
import com.alhikma.android.ui.screens.settings.SettingsScreen
import com.alhikma.android.ui.enterTransition
import com.alhikma.android.ui.exitTransition
import com.alhikma.android.ui.popEnterTransition
import com.alhikma.android.ui.popExitTransition
import com.alhikma.android.ui.utils.keys.Routes
import com.alhikma.android.ui.viewModels.HadithSetupViewModel

@Composable
private fun Content() {
    // Older saved tab stacks can contain Search, which now lives in the outer graph.
    val navController = key(Routes.SETTINGS_TAB) { rememberNavController() }

    Column {
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.weight(1f),
            enterTransition = { enterTransition },
            exitTransition = { exitTransition },
            popEnterTransition = { popEnterTransition },
            popExitTransition = { popExitTransition },
        ) {
            composable(Routes.HOME) { HomeScreen() }
            composable(Routes.LIBRARY) { LibraryScreen() }
            composable(Routes.SETTINGS_TAB) { SettingsScreen(isMainTab = true) }
        }

        MainBottomNavigationBar(navController)
    }
}

@Composable
fun MainScreen(
    setupVm: HadithSetupViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val isSettingUp by setupVm.isSettingUp.collectAsStateWithLifecycle()
    val setupOverlay by setupVm.setupOverlay.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        setupVm.initializeHadiths(context)
    }

    if (isSettingUp) {
        SettingUpOverlay(state = setupOverlay)
    } else {
        Content()
    }

    LastCrashReportDialog()
}
