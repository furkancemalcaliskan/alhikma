package com.alhikma.android.ui

import android.content.Intent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.alhikma.android.ui.components.settings.TextSizeScreen
import com.alhikma.android.ui.screens.AboutScreen
import com.alhikma.android.ui.screens.BookmarksScreen
import com.alhikma.android.ui.screens.BooksIndexScreen
import com.alhikma.android.ui.screens.ReaderScreen
import com.alhikma.android.ui.screens.ReadingHistoryScreen
import com.alhikma.android.ui.screens.ScholarInfoScreen
import com.alhikma.android.ui.screens.SingleUserCollectionScreen
import com.alhikma.android.ui.screens.main.MainScreen
import com.alhikma.android.ui.screens.main.SearchScreen
import com.alhikma.android.ui.screens.settings.AdvancedSettingsScreen
import com.alhikma.android.ui.screens.settings.AppLogsScreen
import com.alhikma.android.ui.screens.settings.SettingsLanguageScreen
import com.alhikma.android.ui.screens.settings.SettingsScreen
import com.alhikma.android.ui.screens.settings.SettingsThemeScreen
import com.alhikma.android.ui.screens.settings.SettingsTranslationsScreen
import com.alhikma.android.ui.utils.keys.Keys
import com.alhikma.android.ui.utils.keys.Routes
import kotlinx.coroutines.flow.StateFlow

fun NavController.safeNavigate(route: String) {
    navigate(route) {
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun MainApp(intentFlow: StateFlow<Intent?>) {
    val navController = rememberNavController()
    val intentState = intentFlow.collectAsState(initial = null)

    LaunchedEffect(intentState.value) {
        val startDestination = intentState.value?.getStringExtra(Keys.NAV_DESTINATION)

        if (startDestination != null) {
            navController.navigate(startDestination) {
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    CompositionLocalProvider(LocalNavHostController provides navController) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            ScreenNavHost(
                navController = navController,
                startDestination = Routes.MAIN,
            ) {
                composable(Routes.MAIN) { MainScreen() }
                composable(Routes.SEARCH) { SearchScreen() }
                composable(
                    Routes.SETTINGS(), arguments = listOf(
                        navArgument(Keys.SHOW_READER_SETTINGS_ONLY) { type = NavType.BoolType },
                    )
                ) { rsEntry -> SettingsScreen(rsEntry.arguments?.getBoolean(Keys.SHOW_READER_SETTINGS_ONLY) ?: false) }
                composable(Routes.SETTINGS_THEME) { SettingsThemeScreen() }
                composable(Routes.SETTINGS_LANGUAGE) { SettingsLanguageScreen() }
                composable(Routes.SETTINGS_TRANSLATIONS) { SettingsTranslationsScreen() }
                composable(Routes.SETTINGS_TEXT_SIZES) { TextSizeScreen() }
                composable(Routes.ADVANCED_SETTINGS) { AdvancedSettingsScreen() }
                composable(Routes.APP_LOGS) { AppLogsScreen() }

                composable(
                    Routes.BOOKS_INDEX(),
                    arguments = listOf(navArgument(Keys.COLLECTION_ID) { type = NavType.StringType }),
                ) { bsEntry ->
                    BooksIndexScreen(collectionId = bsEntry.arguments?.getString(Keys.COLLECTION_ID) ?: "")
                }

                composable(
                    Routes.READER(),
                    arguments = listOf(
                        navArgument(Keys.BOOK_ID) { type = NavType.StringType },
                        navArgument(Keys.HADITH_ID) {
                            type = NavType.StringType
                            defaultValue = null
                            nullable = true
                        },
                    ),
                ) { rsEntry ->
                    ReaderScreen(
                        bookId = rsEntry.arguments?.getString(Keys.BOOK_ID) ?: "",
                        hadithId = rsEntry.arguments?.getString(Keys.HADITH_ID),
                    )
                }
                composable(
                    Routes.SCHOLAR_INFO(),
                    arguments = listOf(navArgument(Keys.SCHOLAR_ID) { type = NavType.IntType }),
                ) { bsEntry ->
                    ScholarInfoScreen(scholarId = bsEntry.arguments?.getInt(Keys.SCHOLAR_ID) ?: 0)
                }
                composable(Routes.READING_HISTORY) { ReadingHistoryScreen() }
                composable(Routes.BOOKMARKS) { BookmarksScreen() }
                composable(
                    Routes.SINGLE_COLLECTION(),
                    arguments = listOf(
                        navArgument(Keys.USER_COLLECTION_ID) { type = NavType.LongType },
                        navArgument(Keys.USER_COLLECTION_NAME) { type = NavType.StringType },
                    ),
                ) { bsEntry ->
                    SingleUserCollectionScreen(
                        userCollectionId = bsEntry.arguments?.getLong(Keys.USER_COLLECTION_ID) ?: 0L,
                    )
                }
                composable(Routes.ABOUT_US) { AboutScreen() }
            }
        }
    }
}
