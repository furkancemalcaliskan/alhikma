package com.alhikma.android.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.PathEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost

// Match the easing of Android's activity open and close transitions.
// https://github.com/aosp-mirror/platform_frameworks_base/tree/master/core/res/res/anim
private val ScreenEasing = PathEasing(
    Path().apply {
        cubicTo(0.05f, 0f, 0.133333f, 0.06f, 0.166666f, 0.4f)
        cubicTo(0.208333f, 0.82f, 0.25f, 1f, 1f, 1f)
    },
)

@Composable
internal fun ScreenNavHost(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier,
    skipTransition: (NavBackStackEntry, NavBackStackEntry) -> Boolean = { _, _ -> false },
    builder: NavGraphBuilder.() -> Unit,
) {
    val distance = with(LocalDensity.current) { 96.dp.roundToPx() }
    val forwardOffset = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -distance else distance
    val slide = tween<IntOffset>(durationMillis = 450, easing = ScreenEasing)

    val enter = slideInHorizontally(slide) { forwardOffset } +
        fadeIn(tween(durationMillis = 83, delayMillis = 50, easing = LinearEasing))
    val exit = slideOutHorizontally(slide) { -forwardOffset }
    val popEnter = slideInHorizontally(slide) { -forwardOffset }
    val popExit = slideOutHorizontally(slide) { forwardOffset } +
        fadeOut(tween(durationMillis = 83, delayMillis = 35, easing = LinearEasing))

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier.clipToBounds().background(MaterialTheme.colorScheme.background),
        enterTransition = {
            if (skipTransition(initialState, targetState)) EnterTransition.None else enter
        },
        exitTransition = {
            if (skipTransition(initialState, targetState)) ExitTransition.None else exit
        },
        popEnterTransition = {
            if (skipTransition(initialState, targetState)) EnterTransition.None else popEnter
        },
        popExitTransition = {
            if (skipTransition(initialState, targetState)) ExitTransition.None else popExit
        },
        builder = builder,
    )
}
