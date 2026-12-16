package com.alhikma.android.ui.components.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp

private val ExpandedArtworkHeight = 80.dp
private val CollapsedArtworkHeight = 36.dp
private val ExpandedVerticalPadding = 20.dp
private val CollapsedVerticalPadding = 8.dp
private val ExpandedTitleSpacing = 10.dp
private val CollapsedTitleSpacing = 4.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun rememberArtworkTopAppBarScrollBehavior(
    artworkScale: Float = 1f,
): TopAppBarScrollBehavior {
    // Only the artwork and spacing collapse, leaving the full title readable at any font scale.
    val collapseDistance = (ExpandedArtworkHeight - CollapsedArtworkHeight) * artworkScale +
        (ExpandedVerticalPadding - CollapsedVerticalPadding) * 2 +
        (ExpandedTitleSpacing - CollapsedTitleSpacing)
    val heightOffsetLimit = with(LocalDensity.current) { -collapseDistance.toPx() }
    val state = rememberTopAppBarState(initialHeightOffsetLimit = heightOffsetLimit)

    SideEffect {
        if (state.heightOffsetLimit != heightOffsetLimit) {
            val fraction = state.collapsedFraction
            state.heightOffsetLimit = heightOffsetLimit
            state.heightOffset = heightOffsetLimit * fraction
        }
    }

    return TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        state = state,
        snapAnimationSpec = null,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ArtworkTopAppBar(
    scrollBehavior: TopAppBarScrollBehavior,
    artwork: @Composable (height: Dp) -> Unit,
    onBack: (() -> Unit)? = null,
    artworkScale: Float = 1f,
    title: @Composable () -> Unit,
) {
    val fraction = scrollBehavior.state.collapsedFraction
    val artworkHeight = lerp(ExpandedArtworkHeight, CollapsedArtworkHeight, fraction) * artworkScale
    val verticalPadding = lerp(ExpandedVerticalPadding, CollapsedVerticalPadding, fraction)
    val titleSpacing = lerp(ExpandedTitleSpacing, CollapsedTitleSpacing, fraction)

    Surface(
        color = colorScheme.surfaceContainer,
        shadowElevation = 2.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = if (onBack == null) 24.dp else 56.dp,
                        vertical = verticalPadding,
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(titleSpacing),
            ) {
                artwork(artworkHeight)
                title()
            }

            if (onBack != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 4.dp),
                ) {
                    BackButton(onClick = onBack)
                }
            }
        }
    }
}
