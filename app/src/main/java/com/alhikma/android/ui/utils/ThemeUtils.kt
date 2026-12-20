package com.alhikma.android.ui.utils

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.annotation.StyleRes
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.alhikma.android.R
import com.alhikma.android.ui.models.theme.ThemeItem
import com.alhikma.android.ui.theme.LocalReaderPalette
import com.alhikma.android.ui.theme.colors.ThemeDefaultColors
import com.alhikma.android.ui.theme.colors.ThemeGreenColors
import com.alhikma.android.ui.theme.colors.ThemeMonoColors
import com.alhikma.android.ui.theme.colors.ThemePurpleColors
import com.alhikma.android.ui.theme.colors.ThemeRedColors
import com.alhikma.android.ui.theme.colors.ThemeVioletColors
import com.alhikma.android.ui.theme.colors.ThemeYellowColors
import com.alhikma.android.ui.utils.ThemeUtils.observeDarkTheme
import com.alhikma.android.ui.utils.shared_preference.DataStoreManager
import com.alhikma.android.ui.utils.shared_preference.PrefKey
import com.alhikma.android.ui.utils.shared_preference.dataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first

object ThemeUtils {
    const val THEME_MODE_DEFAULT = "default"
    const val THEME_MODE_LIGHT = "light"
    const val THEME_MODE_DARK = "dark"

    private val KEY_THEME_MODE = PrefKey(stringPreferencesKey("theme_mode"), THEME_MODE_DEFAULT)
    private val KEY_THEME_COLOR = PrefKey(stringPreferencesKey("theme_color"), THEME_COLOR_DEFAULT)
    private val KEY_THEME_DYNAMIC_COLOR = PrefKey(booleanPreferencesKey("theme_dynamic_color"), DEFAULT_DYNAMIC_COLOR)

    private const val THEME_COLOR_DEFAULT = "default"
    private const val THEME_COLOR_GREEN = "green"
    private const val LEGACY_THEME_COLOR_BLUE = "blue"
    private const val THEME_COLOR_RED = "red"
    private const val THEME_COLOR_PURPLE = "purple"
    private const val THEME_COLOR_MONO = "mono"
    private const val THEME_COLOR_VIOLET = "violet"
    private const val THEME_COLOR_YELLOW = "yellow"

    private val defaultTheme = ThemeItem(
        THEME_COLOR_DEFAULT, R.string.theme_default, ThemeDefaultColors(), R.style.Theme_AlHikma_Splash,
    )

    val themeItems: List<ThemeItem> = listOf(
        defaultTheme,
        ThemeItem(THEME_COLOR_GREEN, R.string.theme_green, ThemeGreenColors(), R.style.Theme_AlHikma_Splash_Green),
        ThemeItem(THEME_COLOR_RED, R.string.theme_red, ThemeRedColors(), R.style.Theme_AlHikma_Splash_Red),
        ThemeItem(THEME_COLOR_PURPLE, R.string.theme_purple, ThemePurpleColors(), R.style.Theme_AlHikma_Splash_Purple),
        ThemeItem(THEME_COLOR_VIOLET, R.string.theme_violet, ThemeVioletColors(), R.style.Theme_AlHikma_Splash_Violet),
        ThemeItem(THEME_COLOR_YELLOW, R.string.theme_yellow, ThemeYellowColors(), R.style.Theme_AlHikma_Splash_Yellow),
        ThemeItem(THEME_COLOR_MONO, R.string.theme_mono, ThemeMonoColors(), R.style.Theme_AlHikma_Splash_Mono),
    )

    @get:StyleRes
    var legacySplashTheme: Int = defaultTheme.splashTheme
        private set

    suspend fun initializeTheme(context: Context) {
        val preferences = context.applicationContext.dataStore.data.first()
        legacySplashTheme = themeItemFor(
            preferences[KEY_THEME_COLOR.key] ?: KEY_THEME_COLOR.default,
        ).splashTheme
        applyThemeMode(context, preferences[KEY_THEME_MODE.key] ?: KEY_THEME_MODE.default)
    }

    fun splashThemeFlow(): Flow<Int> = combine(
        DataStoreManager.flow(KEY_THEME_COLOR),
        DataStoreManager.flow(KEY_THEME_DYNAMIC_COLOR),
    ) { color, dynamic ->
        if (dynamic) R.style.Theme_AlHikma_Splash_Dynamic else themeItemFor(color).splashTheme
    }.distinctUntilChanged()

    const val DEFAULT_DYNAMIC_COLOR = false

    internal fun themeItemFor(themeColor: String): ThemeItem {
        val id = if (themeColor == LEGACY_THEME_COLOR_BLUE) THEME_COLOR_GREEN else themeColor
        return themeItems.firstOrNull { it.id == id } ?: defaultTheme
    }

    fun isDynamicColorSupported(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    }

    fun resolveThemeModeLabel(themeMode: String): Int {
        return when (themeMode) {
            THEME_MODE_LIGHT -> R.string.light
            THEME_MODE_DARK -> R.string.dark
            else -> R.string.system_default
        }
    }

    @Composable
    fun observeDarkTheme(): Boolean {
        LocalReaderPalette.current.isDark?.let { return it }
        val themeMode = observeThemeMode()

        return when (themeMode) {
            THEME_MODE_LIGHT -> false
            THEME_MODE_DARK -> true
            else -> isSystemInDarkTheme()
        }
    }

    @Composable
    fun observeThemeMode(): String {
        return DataStoreManager.observe(KEY_THEME_MODE)
    }

    fun getThemeMode(): String {
        return DataStoreManager.read(KEY_THEME_MODE)
    }

    suspend fun setThemeMode(context: Context, themeMode: String) {
        DataStoreManager.write(KEY_THEME_MODE, themeMode)
        applyThemeMode(context, themeMode)
    }

    @Composable
    fun observeThemeColor(): String {
        return themeItemFor(DataStoreManager.observe(KEY_THEME_COLOR)).id
    }

    suspend fun setThemeColor(themeColor: String) {
        val theme = themeItemFor(themeColor)
        DataStoreManager.write(KEY_THEME_COLOR, theme.id)
        legacySplashTheme = theme.splashTheme
    }

    @Composable
    fun observeIsDynamicColor(): Boolean {
        return DataStoreManager.observe(KEY_THEME_DYNAMIC_COLOR)
    }

    suspend fun setDynamicColor(isDynamicColor: Boolean) {
        DataStoreManager.write(KEY_THEME_DYNAMIC_COLOR, isDynamicColor)
    }

    fun themeFlow(): Flow<String> {
        return combine(
            DataStoreManager.flow(KEY_THEME_MODE),
            DataStoreManager.flow(KEY_THEME_COLOR),
            DataStoreManager.flow(KEY_THEME_DYNAMIC_COLOR),
        ) { mode, color, isDynamic ->
            "$mode-${themeItemFor(color).id}-$isDynamic"
        }.distinctUntilChanged()
    }

    @Composable
    fun observeColorScheme(context: Context, isDarkTheme: Boolean = observeDarkTheme()): ColorScheme {
        val themeColor = observeThemeColor()
        val isDynamicColor = observeIsDynamicColor()
        return buildColorScheme(context, isDarkTheme, themeColor, isDynamicColor)
    }

    fun colorSchemeFromPreferences(context: Context, isDark: Boolean? = null): ColorScheme {
        return buildColorScheme(
            context,
            isDark ?: isDarkTheme(context),
            DataStoreManager.read(KEY_THEME_COLOR),
            DataStoreManager.read(KEY_THEME_DYNAMIC_COLOR),
        )
    }

    private fun buildColorScheme(
        context: Context,
        isDarkTheme: Boolean,
        themeColor: String,
        isDynamicColor: Boolean,
    ): ColorScheme {
        // Dynamic color is available on Android 12+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && isDynamicColor) {
            return if (isDarkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(
                context,
            )
        }

        val preferredColor = themeItemFor(themeColor).color

        return if (isDarkTheme) preferredColor.darkColors() else preferredColor.lightColors()
    }

    /**
     * Dark/light resolution aligned with [observeDarkTheme] (theme mode + system night).
     */
    fun isDarkTheme(context: Context): Boolean {
        return when (getThemeMode()) {
            THEME_MODE_LIGHT -> false
            THEME_MODE_DARK -> true
            else -> {
                val uiMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                uiMode == Configuration.UI_MODE_NIGHT_YES
            }
        }
    }


    fun applyThemeMode(context: Context, themeMode: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Persist the app's night mode in Android so it can select the starting window.
            val mode = when (themeMode) {
                THEME_MODE_DARK -> UiModeManager.MODE_NIGHT_YES
                THEME_MODE_LIGHT -> UiModeManager.MODE_NIGHT_NO
                else -> UiModeManager.MODE_NIGHT_AUTO
            }
            context.getSystemService(UiModeManager::class.java)?.setApplicationNightMode(mode)
        } else {
            val mode = when (themeMode) {
                THEME_MODE_DARK -> AppCompatDelegate.MODE_NIGHT_YES
                THEME_MODE_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
            AppCompatDelegate.setDefaultNightMode(mode)
        }
    }
}
