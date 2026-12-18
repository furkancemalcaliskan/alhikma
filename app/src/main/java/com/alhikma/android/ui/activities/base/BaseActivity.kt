package com.alhikma.android.ui.activities.base

import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.alhikma.android.ui.utils.ThemeUtils
import com.alhikma.android.ui.utils.app.normalizedLanguageTag
import com.alhikma.android.ui.utils.app.refreshAppLocale
import com.alhikma.android.ui.utils.shared_preference.SPAppConfigs
import kotlinx.coroutines.launch

abstract class BaseActivity : AppCompatActivity() {
    override fun attachBaseContext(newBase: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU &&
            AppCompatDelegate.getApplicationLocales().isEmpty
        ) {
            val savedLocale = SPAppConfigs.getLocale(newBase)
            if (savedLocale != SPAppConfigs.LOCALE_DEFAULT) {
                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(savedLocale.normalizedLanguageTag()),
                )
            }
        }
        super.attachBaseContext(newBase)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.enableEdgeToEdge(window)
        refreshAppLocale(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            lifecycleScope.launch {
                repeatOnLifecycle(Lifecycle.State.STARTED) {
                    ThemeUtils.splashThemeFlow().collect { theme ->
                        splashScreen.setSplashScreenTheme(theme)
                    }
                }
            }
        }
    }
}
