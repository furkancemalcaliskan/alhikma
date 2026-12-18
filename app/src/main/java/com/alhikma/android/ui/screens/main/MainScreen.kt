package com.alhikma.android.ui.screens.main

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.alhikma.android.ui.ScreenNavHost
import com.alhikma.android.ui.components.LastCrashReportDialog
import com.alhikma.android.ui.components.appbars.MainBottomNavigationBar
import com.alhikma.android.ui.components.reader.SettingUpOverlay
import com.alhikma.android.ui.screens.settings.SettingsScreen
import com.alhikma.android.ui.utils.keys.Routes
import com.alhikma.android.ui.viewModels.HadithSetupViewModel
import com.alhikma.android.ui.viewModels.UserDataViewModel

@Composable
private fun Content(viewModel: UserDataViewModel = hiltViewModel()) {
    val libraryPreview = viewModel.libraryPreview
    // Older saved tab stacks can contain Search, which now lives in the outer graph.
    val navController = key(Routes.SETTINGS_TAB) { rememberNavController() }
    val currentEntry by navController.currentBackStackEntryAsState()
    var lastTabSwitch by remember { mutableStateOf<Pair<String, String>?>(null) }
    var homeVisit by rememberSaveable { mutableIntStateOf(0) }

    Column {
        ScreenNavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.weight(1f),
            skipTransition = { from, to -> lastTabSwitch == (from.id to to.id) },
        ) {
            composable(Routes.HOME) {
                key(homeVisit) { HomeScreen() }
            }
            composable(Routes.LIBRARY) {
                val preview by libraryPreview.collectAsStateWithLifecycle()
                LibraryScreen(preview)
            }
            composable(Routes.SETTINGS_TAB) { SettingsScreen(isMainTab = true) }
        }

        MainBottomNavigationBar(selectedRoute = currentEntry?.destination?.route) { route ->
            val from = navController.currentBackStackEntry ?: return@MainBottomNavigationBar
            if (route == from.destination.route) return@MainBottomNavigationBar

            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id)
                launchSingleTop = true
            }
            lastTabSwitch = navController.currentBackStackEntry?.let { from.id to it.id }

            // Home stays on the back stack across tab switches.
            if (route == Routes.HOME) {
                homeVisit++
            }
        }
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
