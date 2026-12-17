package com.alhikma.android.ui.utils.reader

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withStyle
import com.alhikma.android.R
import com.alhikma.android.ui.utils.app.appLocale
import com.alhikma.android.ui.utils.preferences.ReaderPreferences.observeHadithTranslation


enum class HadithTranslation(val langCode: String, val label: String, val isComingSoon: Boolean = false) {
    ENGLISH("en", "English"),
    URDU("ur", "اردو"),
    BENGALI("bn", "বাংলা"),
    FRENCH("fr", "Française"),
    TURKISH("tr", "Türkçe");

    companion object {
        fun fromLangCode(langCode: String): HadithTranslation {
            return entries.find { it.langCode == langCode } ?: ENGLISH
        }
    }
}


object TranslationUtils {
    const val ARABIC_LANG = "ar"
    const val ENGLISH_LANG = "en"
    const val TURKISH_LANG = "tr"

    val DEFAULT_TRANSLATION = HadithTranslation.ENGLISH

    val AVAILABLE_TRANSLATIONS = HadithTranslation.entries

    fun isBuiltInTranslation(id: String): Boolean {
        return id == ENGLISH_LANG
    }

    fun getHadithTranslation(langCode: String): HadithTranslation {
        return HadithTranslation.fromLangCode(langCode)
    }

    @Composable
    fun resolveHadithTranslationLabel(): String {
        return getHadithTranslation(observeHadithTranslation()).label
    }

    fun getNoTranslationMessage(context: Context, langCode: String): AnnotatedString {
        val message = when (langCode) {
            "bn" -> context.getString(R.string.noBanglaTranslation)
            "fr" -> context.getString(R.string.noFrenchTranslation)
            "in" -> context.getString(R.string.noIndonesianTranslation)
            "tr" -> context.getString(R.string.noTurkishTranslation)
            "ur" -> context.getString(R.string.noUrduTranslation)
            else -> ""
        }

        return buildAnnotatedString {
            withStyle(
                SpanStyle(
                    fontStyle = FontStyle.Italic,
                )
            ) {
                append(message)
            }
        }
    }

    fun langCodeFromId(translationId: String): String {
        // Currently the id is itself the language code
        return translationId
    }

    fun contentLangCodes(preferredId: String): List<String> {
        return listOf(ARABIC_LANG, langCodeFromId(preferredId)).distinct()
    }

    fun metadataDisplayLangCode(
        preferredLangCode: String,
        appLanguage: String = appLocale().platformLocale.language,
    ): String {
        if (preferredLangCode != ARABIC_LANG && appLanguage == TURKISH_LANG) {
            return TURKISH_LANG
        }
        return preferredLangCode
    }

    fun metadataLangCodes(preferredLangCode: String): List<String> {
        return listOf(ARABIC_LANG, metadataDisplayLangCode(preferredLangCode), preferredLangCode).distinct()
    }

    fun gradeLangCodes(preferredLangCode: String): List<String> {
        return listOf(ENGLISH_LANG, langCodeFromId(preferredLangCode)).distinct()
    }
}
