package com.alhikma.android.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alhikma.android.R
import com.alhikma.android.ui.components.common.AppBar
import com.alhikma.android.ui.components.common.SwitchItem
import com.alhikma.android.ui.components.extended.fullWidthColumn
import com.alhikma.android.ui.components.settings.ListItemCategoryLabel
import com.alhikma.android.ui.components.settings.SettingsItem
import com.alhikma.android.ui.components.settings.SettingsThemeItem
import com.alhikma.android.ui.components.settings.ThemeSelectorSheet
import com.alhikma.android.ui.utils.ThemeUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsThemeScreen() {
    val themeItems = ThemeUtils.themeItems

    val coroutineScope = rememberCoroutineScope()
    val isDarkTheme = ThemeUtils.observeDarkTheme()
    val themeMode = ThemeUtils.observeThemeMode()
    val themeColor = ThemeUtils.observeThemeColor()
    val isDynamicColor = ThemeUtils.observeIsDynamicColor()
    var showThemeBottomSheet by remember { mutableStateOf(false) }

    val span = 2

    Scaffold(
        topBar = { AppBar(title = stringResource(R.string.app_theme)) },
    ) { paddingValues ->

        LazyVerticalGrid(
            columns = GridCells.Fixed(span),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .padding(paddingValues),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 150.dp),
        ) {
            fullWidthColumn(span) {
                SettingsItem(
                    title = R.string.theme_mode,
                    subtitle = ThemeUtils.resolveThemeModeLabel(themeMode),
                ) { showThemeBottomSheet = true }
            }
            if (ThemeUtils.isDynamicColorSupported()) {
                fullWidthColumn(span) {
                    SwitchItem(
                        title = R.string.dynamic_color,
                        subtitle = R.string.dynamic_color_description,
                        checked = isDynamicColor,
                    ) {
                        coroutineScope.launch {
                            ThemeUtils.setDynamicColor(it)
                        }
                    }
                }
            }
            if (!ThemeUtils.isDynamicColorSupported() || !isDynamicColor) {
                fullWidthColumn(span) { ListItemCategoryLabel(title = stringResource(R.string.theme_colors)) }
                items(themeItems.size) { index ->
                    SettingsThemeItem(
                        themeItem = themeItems[index],
                        isDarkTheme = isDarkTheme,
                        currentThemeColor = themeColor,
                    ) {
                        coroutineScope.launch {
                            ThemeUtils.setThemeColor(it)
                        }
                    }
                }
            }
        }

        ThemeSelectorSheet(showThemeBottomSheet) { showThemeBottomSheet = false }
    }
}
