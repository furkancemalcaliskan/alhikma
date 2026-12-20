package com.alhikma.android.ui.components.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.text.parseAsHtml
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alhikma.android.R
import com.alhikma.android.db.entities.v2.HadithBlockType
import com.alhikma.android.ui.components.common.AppBar
import com.alhikma.android.ui.components.reader.readerSurfaceColors
import com.alhikma.android.ui.theme.ReaderContentTheme
import com.alhikma.android.ui.theme.ReaderPalette
import com.alhikma.android.ui.utils.preferences.HadithTextOption
import com.alhikma.android.ui.utils.preferences.ReaderPreferences
import com.alhikma.android.ui.utils.preferences.ReaderPreferences.KEY_TEXT_SIZE_PER_ARABIC
import com.alhikma.android.ui.utils.preferences.ReaderPreferences.KEY_TEXT_SIZE_PER_TRANSLATION
import com.alhikma.android.ui.utils.reader.TranslationUtils
import com.alhikma.android.ui.utils.shared_preference.DataStoreManager
import com.alhikma.android.ui.utils.shared_preference.PrefKey
import com.alhikma.android.ui.utils.text.ArabicTextStyleParams
import com.alhikma.android.ui.utils.text.TranslationTextStyleParams
import com.alhikma.android.ui.utils.text.getArabicTextStyle
import com.alhikma.android.ui.utils.text.getTranslationTextStyle
import com.alhikma.android.ui.viewModels.AppViewModel
import kotlinx.coroutines.launch


private const val PREVIEW_HADITH_ID = "nasai_urn_1122120"
private const val PREVIEW_ARABIC = "مَنْ صَامَ رَمَضَانَ إِيمَانًا وَاحْتِسَابًا غُفِرَ لَهُ مَا تَقَدَّمَ مِنْ ذَنْبِهِ"
private const val PREVIEW_ENGLISH = "Whoever fasts Ramadan out of faith and seeking reward will have their past sins forgiven."

@Composable
fun TextSizeScreen() {
    val translationId = ReaderPreferences.observeHadithTranslation()

    Scaffold(
        topBar = { AppBar(stringResource(R.string.text_sizes)) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            TextSizeSlider(
                KEY_TEXT_SIZE_PER_ARABIC,
                R.string.arabic_text_size,
                translationId,
            )

            TextSizeSlider(
                KEY_TEXT_SIZE_PER_TRANSLATION,
                R.string.translation_text_size,
                translationId,
            )
        }
    }
}

@Composable
private fun TextSizeSlider(key: PrefKey<Int>, title: Int, translationId: String) {
    val coroutineScope = rememberCoroutineScope()
    val textSizePercent = DataStoreManager.observe(key)

    val min = 50f
    val max = 200f
    val steps = max.toInt() - min.toInt()

    ListItemCategoryLabel(stringResource(title))

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Slider(
            modifier = Modifier.weight(1f),
            value = textSizePercent.toFloat(),
            onValueChange = {
                coroutineScope.launch {
                    DataStoreManager.write(key, it.toInt())
                }
            },
            valueRange = min..max, steps = steps,
        )

        Text(
            text = "${textSizePercent}%",
            modifier = Modifier.padding(start = 10.dp),
            style = MaterialTheme.typography.labelSmall,
        )
    }

    ReaderPreviewSurface(ReaderPreferences.observeReaderPalette()) {
        HadithTextPreview(translationId, textSizePercent, key == KEY_TEXT_SIZE_PER_ARABIC)
    }
}

@Composable
internal fun ReaderThemePreview(palette: ReaderPalette) {
    val translationId = ReaderPreferences.observeHadithTranslation()
    val textOption = ReaderPreferences.observeHadithTextOption()

    ReaderPreviewSurface(palette) {
        if (textOption != HadithTextOption.ONLY_TRANSLATION) {
            HadithTextPreview(
                translationId = translationId,
                sizePercent = ReaderPreferences.observeTextSizePercentArabic(),
                isArabic = true,
            )
        }
        if (textOption != HadithTextOption.ONLY_ARABIC) {
            HadithTextPreview(
                translationId = translationId,
                sizePercent = ReaderPreferences.observeTextSizePercentTranslation(),
                isArabic = false,
            )
        }
    }
}

@Composable
private fun ReaderPreviewSurface(palette: ReaderPalette, content: @Composable () -> Unit) {
    ReaderContentTheme(palette) {
        val colors = readerSurfaceColors()
        Surface(
            color = colors.containerColor,
            contentColor = colors.contentColor,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                content()
            }
        }
    }
}

@Composable
fun HadithTextPreview(
    translationId: String,
    sizePercent: Int,
    isArabic: Boolean,
) {
    val translation = if (isArabic) null else translatedPreview(translationId)
    val style = if (isArabic) {
        getArabicTextStyle(
            params = ArabicTextStyleParams(
                sizePercent = sizePercent,
            )
        )
    } else {
        getTranslationTextStyle(
            params = TranslationTextStyleParams(
                translationId = translation?.language ?: TranslationUtils.ENGLISH_LANG,
                sizePercent = sizePercent,
            )
        )
    }

    Text(
        translation?.text ?: PREVIEW_ARABIC,
        modifier = Modifier.fillMaxWidth(),
        style = style,
    )
}

private data class PreviewTranslation(val language: String, val text: String)

@Composable
private fun translatedPreview(
    translationId: String,
    appViewModel: AppViewModel = hiltViewModel(),
): PreviewTranslation {
    val langCode = TranslationUtils.langCodeFromId(translationId)
    val languages = remember(langCode) { listOf(langCode, TranslationUtils.ENGLISH_LANG).distinct() }
    val dao = appViewModel.repo.dao
    val contents by remember(dao, languages) {
        dao.observeHadithContents(PREVIEW_HADITH_ID, languages)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    return remember(contents, languages) {
        languages.firstNotNullOfOrNull { language ->
            contents.firstOrNull { it.lang == language }?.blocks.orEmpty()
                .asSequence()
                .filter { it.type == HadithBlockType.MATN }
                .mapNotNull { it.text?.parseAsHtml()?.toString()?.trim() }
                .filter { it.isNotEmpty() }
                .joinToString(" ")
                .takeIf { it.isNotEmpty() }
                ?.let { PreviewTranslation(language, it) }
        } ?: PreviewTranslation(TranslationUtils.ENGLISH_LANG, PREVIEW_ENGLISH)
    }
}
