package com.alhikma.android.ui.screens.main

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.alhikma.android.R
import com.alhikma.android.ui.utils.keys.Routes

sealed class MainScreenBase(
    val route: String,
    @StringRes val resourceId: Int,
    @DrawableRes val icon: Int,
) {
    data object Home : MainScreenBase(Routes.HOME, R.string.hadiths, R.drawable.ic_book_open_text)
    data object Library : MainScreenBase(Routes.LIBRARY, R.string.library, R.drawable.ic_library)
    data object Settings : MainScreenBase(Routes.SETTINGS_TAB, R.string.settings, R.drawable.ic_settings)
}
