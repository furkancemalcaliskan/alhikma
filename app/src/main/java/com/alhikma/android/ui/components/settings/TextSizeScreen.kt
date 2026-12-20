package com.alhikma.android.ui.components.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.text.parseAsHtml
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alhikma.android.R
import com.alhikma.android.db.entities.v2.HadithBlockType
import com.alhikma.android.ui.components.common.AppBar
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

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.background)
            .padding(vertical = 12.dp, horizontal = 16.dp)
    ) {
        HadithTextPreview(
            translationId,
            textSizePercent,
            key == KEY_TEXT_SIZE_PER_ARABIC,
        )
    }
}

@Composable
fun HadithTextPreview(
    translationId: String,
    sizePercent: Int,
    isArabic: Boolean,
) {
    val previewText = if (isArabic) {
        "مَنْ صَامَ رَمَضَانَ إِيمَانًا وَاحْتِسَابًا غُفِرَ لَهُ مَا تَقَدَّمَ مِنْ ذَنْبِهِ"
    } else {
        translatedPreview(translationId)
    }

    val style = if (isArabic) {
        getArabicTextStyle(
            params = ArabicTextStyleParams(
                sizePercent = sizePercent,
            )
        )
    } else {
        getTranslationTextStyle(
            params = TranslationTextStyleParams(
                translationId = translationId,
                sizePercent = sizePercent,
            )
        )
    }

    Text(
        previewText,
        modifier = Modifier.fillMaxWidth(),
        style = style,
    )
}

@Composable
private fun translatedPreview(
    translationId: String,
    appViewModel: AppViewModel = hiltViewModel(),
): String {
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
        }.orEmpty()
    }
}
