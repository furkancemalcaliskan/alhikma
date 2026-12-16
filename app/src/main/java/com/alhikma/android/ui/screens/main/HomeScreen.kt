package com.alhikma.android.ui.screens.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alhikma.android.R
import com.alhikma.android.ui.LocalNavHostController
import com.alhikma.android.ui.components.common.AppBar
import com.alhikma.android.ui.components.hadith.HadithCollectionList
import com.alhikma.android.ui.components.homepage.AppUpdateBanner
import com.alhikma.android.ui.components.homepage.TranslationUpdateBanner
import com.alhikma.android.ui.safeNavigate
import com.alhikma.android.ui.utils.keys.Routes

private val SearchButtonSize = 48.dp
private val SearchButtonClearance = SearchButtonSize + 32.dp

@Composable
fun HomeScreen() {
    val navController = LocalNavHostController.current

    Scaffold(
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
        ),
        topBar = {
            AppBar(
                showNavigationIcon = false,
                titleContent = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.mipmap.ic_launcher_foreground),
                            contentDescription = stringResource(R.string.app_name),
                            modifier = Modifier.size(32.dp),
                            tint = Color.Unspecified,
                        )

                        Text(
                            text = stringResource(R.string.app_name),
                            style = typography.titleLarge,
                            color = colorScheme.onSurface,
                            fontWeight = FontWeight.Black,
                        )
                    }
                },
            )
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
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(it)
                .consumeWindowInsets(it)
                .verticalScroll(rememberScrollState())
                .padding(bottom = SearchButtonClearance)
        ) {
            AppUpdateBanner()
            TranslationUpdateBanner()
            HadithCollectionList(
                onCollectionClick = { collectionId ->
                    navController.safeNavigate(route = Routes.BOOKS_INDEX.arg(collectionId))
                },
            )
        }
    }
}
