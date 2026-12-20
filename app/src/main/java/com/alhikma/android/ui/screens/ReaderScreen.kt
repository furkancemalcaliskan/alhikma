package com.alhikma.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.window.core.layout.WindowSizeClass
import com.alhikma.android.ui.components.reader.LocalHadithActions
import com.alhikma.android.ui.components.reader.LocalReader
import com.alhikma.android.ui.components.reader.ReaderAppBar
import com.alhikma.android.ui.components.reader.ReaderLayout
import com.alhikma.android.ui.components.reader.ReaderNavigator
import com.alhikma.android.ui.components.reader.ReaderProvider
import com.alhikma.android.ui.components.reader.ReaderSetup
import com.alhikma.android.ui.components.reader.readerSurfaceColors
import com.alhikma.android.ui.components.reader.rememberAppBarDimensions
import com.alhikma.android.ui.theme.alpha
import com.alhikma.android.ui.utils.preferences.ReaderPreferences
import com.alhikma.android.ui.utils.text.ComposeUiConfig
import com.alhikma.android.ui.viewModels.ReaderViewModel

class ReaderScaffoldController {
    var bottomBar by mutableStateOf<(@Composable () -> Unit)?>(null)
}

val LocalReaderScaffoldController = compositionLocalOf<ReaderScaffoldController> {
    error("LocalReaderBottomBarController not provided")
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    bookId: String,
    hadithId: String? = null,
    readerVm: ReaderViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val showTwoPane = currentWindowAdaptiveInfo().windowSizeClass.isAtLeastBreakpoint(
        WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND,
        WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND,
    )

    LaunchedEffect(bookId, hadithId) {
        readerVm.onArguments(bookId, hadithId)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                readerVm.saveReadHistory()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    ReaderSetup {
        val appColors = readerSurfaceColors()
        val palette = ReaderPreferences.observeReaderPalette()
        val appBarDims = rememberAppBarDimensions(showTwoPane)
        val density = LocalDensity.current
        val scaffoldController = remember { ReaderScaffoldController() }

        val readerTopBarState = rememberTopAppBarState(
            initialHeightOffsetLimit = with(density) { -appBarDims.expandedHeight.toPx() },
        )
        val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(readerTopBarState)

        CompositionLocalProvider(LocalReaderScaffoldController provides scaffoldController) {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                containerColor = appColors.containerColor,
                contentColor = appColors.contentColor,
                topBar = {
                    ReaderAppBar(
                        readerVm = readerVm,
                        isWideScreen = showTwoPane,
                        scrollBehavior = scrollBehavior,
                    )
                },
                bottomBar = { scaffoldController.bottomBar?.invoke() },
            ) { padding ->
                Row(Modifier.fillMaxSize().padding(padding)) {
                    if (showTwoPane) {
                        ReaderWideSidebar(readerVm)
                        VerticalDivider(color = colorScheme.outlineVariant.alpha(0.6f))
                    }

                    ReaderProvider(palette) {
                        val colors = colorScheme
                        val reader = LocalReader.current
                        val hadithActions = LocalHadithActions.current

                        LaunchedEffect(lifecycleOwner, colors) {
                            lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                                readerVm.observeChanges(
                                    uiConfig = ComposeUiConfig(context = context, colors = colors),
                                    hadithActions = hadithActions,
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(reader.containerColor),
                        ) {
                            ReaderLayout(
                                readerVm = readerVm,
                                nestedScrollConnection = scrollBehavior.nestedScrollConnection,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderWideSidebar(
    readerVm: ReaderViewModel,
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(360.dp)
            .background(colorScheme.surfaceContainerLow),
    ) {
        ReaderNavigator(
            readerVm = readerVm,
            isInModal = false,
            onClose = {},
        )
    }
}
