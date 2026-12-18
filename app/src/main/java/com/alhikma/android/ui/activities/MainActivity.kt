package com.alhikma.android.ui.activities

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.alhikma.android.ui.MainApp
import com.alhikma.android.ui.activities.base.BaseActivity
import com.alhikma.android.ui.theme.AlHikmaTheme
import com.alhikma.android.ui.utils.ThemeUtils
import com.alhikma.android.ui.utils.shared_preference.SPAppActions
import dagger.hilt.android.AndroidEntryPoint
import com.alhikma.android.ui.utils.keys.Keys
import com.alhikma.android.ui.utils.keys.Routes

@AndroidEntryPoint
class MainActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            setTheme(ThemeUtils.legacySplashTheme)
        }
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        if (SPAppActions.getRequireOnboarding(this)) {
            splashScreen.setKeepOnScreenCondition { true }
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
            return
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            splashScreen.setOnExitAnimationListener { splash ->
                splash.view.animate()
                    .alpha(0f)
                    .setDuration(120L)
                    .withEndAction(splash::remove)
                    .start()
            }
        }

        setContent {
            AlHikmaTheme { MainApp(this) }
        }

        if (savedInstanceState == null) {
            openRequestedScreen(intent)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        this.intent = intent
        openRequestedScreen(intent)
    }

    private fun openRequestedScreen(intent: Intent) {
        if (intent.getStringExtra(Keys.NAV_DESTINATION) == Routes.SETTINGS_TRANSLATIONS) {
            ScreenActivity.open(this, Routes.SETTINGS_TRANSLATIONS)
        }
    }
}
