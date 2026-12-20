package com.alhikma.android.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alhikma.android.R
import com.alhikma.android.ui.components.common.AppBar
import com.alhikma.android.ui.components.common.SwitchItem
import com.alhikma.android.ui.components.settings.ListItemCategoryLabel
import com.alhikma.android.ui.components.settings.ReaderThemePreview
import com.alhikma.android.ui.components.settings.SettingsItem
import com.alhikma.android.ui.components.settings.SettingsThemeItem
import com.alhikma.android.ui.components.settings.ThemePaletteCard
import com.alhikma.android.ui.components.settings.ThemeSelectorSheet
import com.alhikma.android.ui.theme.ReaderPalette
import com.alhikma.android.ui.utils.ThemeUtils
import com.alhikma.android.ui.utils.preferences.ReaderPreferences
import kotlinx.coroutines.launch

@Composable
fun SettingsThemeScreen(embedded: Boolean = false) {
    val themeItems = ThemeUtils.themeItems
    val readerPalette = ReaderPreferences.observeReaderPalette()
    val appColors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val isDarkTheme = ThemeUtils.observeDarkTheme()
    val themeMode = ThemeUtils.observeThemeMode()
    val themeColor = ThemeUtils.observeThemeColor()
    val isDynamicColor = ThemeUtils.observeIsDynamicColor()
    val supportsDynamicColor = ThemeUtils.isDynamicColorSupported()
    var showThemeSheet by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = if (embedded) WindowInsets(0) else ScaffoldDefaults.contentWindowInsets,
        topBar = { if (!embedded) AppBar(title = stringResource(R.string.app_theme)) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 24.dp),
        ) {
            item {
                SettingsItem(
                    title = R.string.theme_mode,
                    subtitle = ThemeUtils.resolveThemeModeLabel(themeMode),
                ) { showThemeSheet = true }
            }

            if (supportsDynamicColor) {
                item {
                    SwitchItem(
                        title = R.string.dynamic_color,
                        subtitle = R.string.dynamic_color_description,
                        checked = isDynamicColor,
                    ) { scope.launch { ThemeUtils.setDynamicColor(it) } }
                }
            }

            if (!supportsDynamicColor || !isDynamicColor) {
                item { ListItemCategoryLabel(title = stringResource(R.string.theme_colors)) }
                item {
                    LazyRow(
                        modifier = Modifier.selectableGroup(),
                        state = rememberLazyListState(
                            initialFirstVisibleItemIndex = themeItems.indexOfFirst { it.id == themeColor }.coerceAtLeast(0),
                        ),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(themeItems, key = { it.id }) { theme ->
                            SettingsThemeItem(
                                themeItem = theme,
                                isDarkTheme = isDarkTheme,
                                currentThemeColor = themeColor,
                                modifier = Modifier.width(132.dp),
                            ) { scope.launch { ThemeUtils.setThemeColor(it) } }
                        }
                    }
                }
            }

            item { ListItemCategoryLabel(title = stringResource(R.string.reader_theme)) }
            item {
                LazyRow(
                    modifier = Modifier.selectableGroup(),
                    state = rememberLazyListState(initialFirstVisibleItemIndex = readerPalette.ordinal),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(ReaderPalette.entries, key = { it.id }) { palette ->
                        ThemePaletteCard(
                            title = palette.label,
                            colorScheme = palette.colors ?: appColors,
                            isSelected = palette == readerPalette,
                            modifier = Modifier.width(132.dp),
                        ) { scope.launch { ReaderPreferences.setReaderPalette(palette) } }
                    }
                }
            }

            item { ReaderThemePreview(readerPalette) }
        }
    }

    ThemeSelectorSheet(showThemeSheet) { showThemeSheet = false }
}
