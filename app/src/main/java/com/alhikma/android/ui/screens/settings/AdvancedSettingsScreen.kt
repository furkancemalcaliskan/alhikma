package com.alhikma.android.ui.screens.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alhikma.android.R
import com.alhikma.android.ui.LocalNavHostController
import com.alhikma.android.ui.components.common.AppBar
import com.alhikma.android.ui.components.settings.SettingsItem
import com.alhikma.android.ui.utils.keys.Routes

@Composable
fun AdvancedSettingsScreen() {
    val navController = LocalNavHostController.current

    Scaffold(
        topBar = { AppBar(stringResource(R.string.advanced_settings)) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 16.dp),
        ) {
            SettingsItem(
                title = R.string.app_logs,
                subtitle = R.string.app_logs_desc,
                icon = R.drawable.dr_icon_bug,
            ) { navController.navigate(Routes.APP_LOGS) }
        }
    }
}
