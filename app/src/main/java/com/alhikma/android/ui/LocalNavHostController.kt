package com.alhikma.android.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.compositionLocalOf
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.alhikma.android.ui.activities.ScreenActivity

internal val LocalNavHostController = compositionLocalOf<ScreenNavigator> {
    error("Screen navigation is not provided")
}

internal class ScreenNavigator(
    private val activity: ComponentActivity,
    internal val currentRoute: String,
) : DefaultLifecycleObserver {
    private var openingScreen = false

    init {
        activity.lifecycle.addObserver(this)
    }

    override fun onResume(owner: LifecycleOwner) {
        openingScreen = false
    }

    fun navigate(route: String) {
        if (openingScreen) return
        openingScreen = true
        ScreenActivity.open(activity, route)
    }

    fun popBackStack() {
        activity.finish()
    }
}

internal fun ScreenNavigator.safeNavigate(route: String) {
    if (route != currentRoute) navigate(route)
}
