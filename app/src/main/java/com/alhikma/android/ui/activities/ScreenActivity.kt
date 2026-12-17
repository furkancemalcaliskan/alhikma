package com.alhikma.android.ui.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.alhikma.android.ui.MainApp
import com.alhikma.android.ui.activities.base.BaseActivity
import com.alhikma.android.ui.theme.AlHikmaTheme
import com.alhikma.android.ui.utils.keys.Keys
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ScreenActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val route = intent.getStringExtra(Keys.NAV_DESTINATION)
        if (route == null) {
            finish()
            return
        }

        setContent {
            AlHikmaTheme { MainApp(this, startDestination = route) }
        }
    }

    companion object {
        internal fun open(activity: ComponentActivity, route: String) {
            activity.startActivity(
                Intent(activity, ScreenActivity::class.java)
                    .putExtra(Keys.NAV_DESTINATION, route),
            )
        }
    }
}
