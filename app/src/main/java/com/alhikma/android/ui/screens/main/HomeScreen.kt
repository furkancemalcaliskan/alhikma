package com.alhikma.android.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alhikma.android.R
import com.alhikma.android.helpers.HadithHelper
import com.alhikma.android.ui.LocalNavHostController
import com.alhikma.android.ui.components.common.ArtworkTopAppBar
import com.alhikma.android.ui.components.common.rememberArtworkTopAppBarScrollBehavior
import com.alhikma.android.ui.components.hadith.HadithCollectionList
import com.alhikma.android.ui.components.hadith.HadithCollectionSection
import com.alhikma.android.ui.components.homepage.AppUpdateBanner
import com.alhikma.android.ui.components.homepage.TranslationUpdateBanner
import com.alhikma.android.ui.safeNavigate
import com.alhikma.android.ui.utils.app.UpdateManager
import com.alhikma.android.ui.utils.keys.Routes
import kotlinx.coroutines.launch

private const val HomeArtworkScale = 1.25f
private val SearchButtonSize = 48.dp
private val SearchButtonClearance = SearchButtonSize + 32.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    val navController = LocalNavHostController.current
    val scrollBehavior = rememberArtworkTopAppBarScrollBehavior(artworkScale = HomeArtworkScale)
    val sections = HadithCollectionSection.entries
    val pagerState = rememberPagerState(pageCount = { sections.size })
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        UpdateManager.ensureAppUpdatesRefreshed()
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
        ),
        topBar = {
            Column(Modifier.background(colorScheme.surfaceContainer)) {
                ArtworkTopAppBar(
                    scrollBehavior = scrollBehavior,
                    artworkScale = HomeArtworkScale,
                    artwork = { height ->
                        Icon(
                            painter = painterResource(R.drawable.ic_muhammad_calligraphy),
                            contentDescription = null,
                            modifier = Modifier.size(width = height * 1.1f, height = height),
                            tint = colorScheme.primary,
                        )
                    },
                    title = { SunnahTitle() },
                )

                SecondaryTabRow(
                    selectedTabIndex = pagerState.currentPage,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
                    containerColor = colorScheme.surfaceContainer,
                ) {
                    sections.forEachIndexed { index, section ->
                        Tab(
                            selected = index == pagerState.currentPage,
                            onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                            modifier = Modifier.heightIn(min = 48.dp),
                            selectedContentColor = colorScheme.primary,
                            unselectedContentColor = colorScheme.onSurfaceVariant,
                        ) {
                            Text(
                                text = stringResource(section.label),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                style = typography.labelMedium,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            SmallFloatingActionButton(
                onClick = { navController.safeNavigate(Routes.SEARCH) },
                modifier = Modifier.size(SearchButtonSize),
                containerColor = colorScheme.primaryContainer,
                contentColor = colorScheme.onPrimaryContainer,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = stringResource(R.string.search),
                )
            }
        },
    ) { paddingValues ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues),
        ) { page ->
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = SearchButtonClearance)
            ) {
                AppUpdateBanner()
                TranslationUpdateBanner()
                HadithCollectionList(
                    section = sections[page],
                    onCollectionClick = { collectionId ->
                        val route = if (collectionId == HadithHelper.FORTY_COLLECTION_ID) {
                            Routes.READER.args(HadithHelper.NAWAWI_FORTY_BOOK_ID)
                        } else {
                            Routes.BOOKS_INDEX.arg(collectionId)
                        }
                        navController.safeNavigate(route = route)
                    },
                )
            }
        }
    }
}

@Composable
private fun SunnahTitle() {
    Text(
        text = stringResource(R.string.sunnah_header_title),
        modifier = Modifier
            .widthIn(max = 420.dp)
            .semantics { heading() },
        style = typography.titleMedium,
        color = colorScheme.onSurface,
        textAlign = TextAlign.Center,
    )
}
