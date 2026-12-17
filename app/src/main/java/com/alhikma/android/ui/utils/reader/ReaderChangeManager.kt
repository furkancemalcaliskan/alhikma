@file:Suppress("UNCHECKED_CAST")

package com.alhikma.android.ui.utils.reader

import com.alhikma.android.ui.utils.ThemeUtils
import com.alhikma.android.ui.utils.app.AppLocale
import com.alhikma.android.ui.utils.app.appLocaleFlow
import com.alhikma.android.ui.utils.preferences.HadithTextOption
import com.alhikma.android.ui.utils.preferences.ReaderPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged


data class ChangeConfig(
    val appLangCode: String,
    val selectedTranslationLangCode: String,
    val hadithTextOption: HadithTextOption,
    val isSanadEnabled: Boolean,
    val txtSizePercentArabic: Int,
    val txtSizePercentTranslation: Int,
    val themeKey: String,
)

object ReaderChangeManager {
    fun changeFlow(): Flow<ChangeConfig> {
        return combine<Any, ChangeConfig>(
            appLocaleFlow,
            ReaderPreferences.hadithTranslationFlow(),
            ReaderPreferences.hadithTextOptionFlow(),
            ReaderPreferences.isSanadEnabledFlow(),
            ReaderPreferences.textSizePercentArabicFlow(),
            ReaderPreferences.textSizePercentTranslationFlow(),
            ThemeUtils.themeFlow(),
        ) { values ->
            ChangeConfig(
                appLangCode = (values[0] as AppLocale).platformLocale.language,
                selectedTranslationLangCode = values[1] as String,
                hadithTextOption = values[2] as HadithTextOption,
                isSanadEnabled = values[3] as Boolean,
                txtSizePercentArabic = values[4] as Int,
                txtSizePercentTranslation = values[5] as Int,
                themeKey = values[6] as String,
            )
        }.distinctUntilChanged()
    }
}
