package com.alhikma.android.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alhikma.android.R
import com.alhikma.android.ui.LocalNavHostController
import com.alhikma.android.ui.components.common.AppBar
import com.alhikma.android.ui.components.common.SwitchItem
import com.alhikma.android.ui.components.settings.HadithTextOptionsSheet
import com.alhikma.android.ui.components.settings.LayoutOptionSheet
import com.alhikma.android.ui.components.settings.ListItemCategoryLabel
import com.alhikma.android.ui.components.settings.SettingsItem
import com.alhikma.android.ui.utils.ThemeUtils
import com.alhikma.android.ui.utils.keys.Routes
import com.alhikma.android.ui.utils.preferences.ReaderPreferences
import com.alhikma.android.ui.utils.preferences.ReaderPreferences.KEY_IS_SANAD_ENABLED
import com.alhikma.android.ui.utils.reader.TranslationUtils
import com.alhikma.android.ui.utils.shared_preference.DataStoreManager
import com.alhikma.android.ui.utils.app.LocalAppLocale
import kotlinx.coroutines.launch
import java.text.NumberFormat


@Composable
fun SettingsScreen(
    showReaderSettingsOnly: Boolean = false,
    isMainTab: Boolean = false,
) {
    val navController = LocalNavHostController.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val themeMode = ThemeUtils.observeThemeMode()

    var showLayoutOptionSheet by remember { mutableStateOf(false) }
    var showHadithTextOptionsSheet by remember { mutableStateOf(false) }

    val appLocale = LocalAppLocale.current
    val languageTag = appLocale.rawLanguageTag
    val selectedLanguage = availableAppLocales().firstOrNull { it.first == languageTag }?.second.orEmpty()

    val arabicSize = ReaderPreferences.observeTextSizePercentArabic()
    val translationSize = ReaderPreferences.observeTextSizePercentTranslation()
    val percentage = remember(appLocale) { NumberFormat.getPercentInstance(appLocale.platformLocale) }

    Scaffold(
        contentWindowInsets = if (isMainTab) {
            ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
        } else {
            ScaffoldDefaults.contentWindowInsets
        },
        topBar = {
            AppBar(
                title = stringResource(R.string.settings),
                showNavigationIcon = !isMainTab,
            )
        },
    ) { paddingValues ->
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxHeight()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 150.dp),
        ) {
            if (!showReaderSettingsOnly) {
                ListItemCategoryLabel(title = stringResource(R.string.app_settings))

                SettingsItem(
                    title = R.string.app_langauge,
                    subtitleStr = selectedLanguage,
                    icon = R.drawable.dr_icon_language,
                ) { navController.navigate(Routes.SETTINGS_LANGUAGE) }

                SettingsItem(
                    title = R.string.app_theme,
                    subtitle = ThemeUtils.resolveThemeModeLabel(themeMode),
                    icon = R.drawable.dr_icon_theme,
                ) { navController.navigate(Routes.SETTINGS_THEME) }
            }

            ListItemCategoryLabel(title = stringResource(R.string.reader_settings))

            SettingsItem(
                title = R.string.hadith_layout,
                icon = R.drawable.ic_square_menu,
                subtitle = ReaderPreferences.resolveHadithLayoutLabel(),
            ) { showLayoutOptionSheet = true }

            SettingsItem(
                title = R.string.text_sizes,
                icon = R.drawable.icon_font_size,
                subtitleStr = stringResource(
                    R.string.text_size_summary,
                    percentage.format(arabicSize / 100.0),
                    percentage.format(translationSize / 100.0),
                ),
            ) { navController.navigate(Routes.SETTINGS_TEXT_SIZES) }

            SettingsItem(
                title = R.string.translation,
                icon = R.drawable.ic_translations,
                subtitleStr = TranslationUtils.resolveHadithTranslationLabel(),
            ) { navController.navigate(Routes.SETTINGS_TRANSLATIONS) }

            SettingsItem(
                title = R.string.hadith_text_option,
                subtitle = ReaderPreferences.resolveHadithTextOptionLabel(),
                icon = R.drawable.ic_hadith_text_option,
            ) { showHadithTextOptionsSheet = true }

            SwitchItem(
                title = R.string.show_sanad,
                subtitle = R.string.show_sanad_description,
                checked = ReaderPreferences.observeIsSanadEnabled(),
            ) {
                coroutineScope.launch {
                    DataStoreManager.write(KEY_IS_SANAD_ENABLED, it)
                }
            }

            if (!showReaderSettingsOnly) {
                ListItemCategoryLabel(title = stringResource(R.string.other_settings))

                SettingsItem(
                    title = R.string.advanced_settings,
                    icon = R.drawable.ic_wrench,
                ) { navController.navigate(Routes.ADVANCED_SETTINGS) }

                ListItemCategoryLabel(title = stringResource(R.string.app_name))

                SettingsItem(
                    title = R.string.about_us,
                    icon = R.drawable.dr_icon_info,
                ) {
                    navController.navigate(Routes.ABOUT_US)
                }
            }

            LayoutOptionSheet(isOpen = showLayoutOptionSheet) {
                showLayoutOptionSheet = false
            }

            HadithTextOptionsSheet(isOpen = showHadithTextOptionsSheet) {
                showHadithTextOptionsSheet = false
            }
        }
    }
}
