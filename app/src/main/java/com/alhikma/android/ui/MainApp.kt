package com.alhikma.android.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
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
import com.alhikma.android.ui.screens.main.CollectionsScreen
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

@Composable
internal fun MainApp(activity: ComponentActivity, startDestination: String = Routes.MAIN) {
    // Saved destinations that predate the Activity stack belong to the original host.
    val navController = key("screen-activities") { rememberNavController() }
    val screenNavigator = remember(activity, startDestination) {
        ScreenNavigator(activity, startDestination)
    }

    CompositionLocalProvider(LocalNavHostController provides screenNavigator) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            ScreenNavHost(
                navController = navController,
                startDestination = startDestination,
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
                composable(Routes.COLLECTIONS) { CollectionsScreen() }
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
