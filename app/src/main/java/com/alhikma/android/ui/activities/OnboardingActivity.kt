package com.alhikma.android.ui.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import com.alhikma.android.ui.activities.base.BaseActivity
import com.alhikma.android.ui.screens.onboarding.OnboardingScreen
import com.alhikma.android.ui.theme.AlHikmaTheme
import com.alhikma.android.ui.utils.shared_preference.SPAppActions
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OnboardingActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AlHikmaTheme {
                OnboardingScreen(onComplete = ::complete)
            }
        }
    }

    private fun complete(pendingTranslation: String?) {
        SPAppActions.setRequireOnboarding(this, false)
        SPAppActions.setPendingHadithTranslation(this, pendingTranslation)
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
