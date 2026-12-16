package com.alhikma.android.ui.components.hadith

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.alhikma.android.R
import com.alhikma.android.db.relations.CollectionWithTranslation
import com.alhikma.android.ui.utils.preferences.ReaderPreferences
import com.alhikma.android.ui.utils.text.textStyle
import com.alhikma.android.ui.viewModels.CollectionListViewModel

@Composable
internal fun HadithCollectionList(
    section: HadithCollectionSection,
    onCollectionClick: (collectionId: String) -> Unit,
    vm: CollectionListViewModel = hiltViewModel(),
) {
    val collections by vm.collections.collectAsState()
    val translationLangCode = ReaderPreferences.observeHadithTranslation()
    val collectionsById = remember(collections) { collections.associateBy { it.collection.id } }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        section.collections.forEach { info ->
            collectionsById[info.id]?.let { collection ->
                HadithCollectionItem(
                    cwt = collection,
                    translationLangCode = translationLangCode,
                    compiler = stringResource(info.compiler),
                    isSahih = section == HadithCollectionSection.TWO_SAHIHS,
                    onClick = { onCollectionClick(info.id) },
                )
            }
        }
    }
}

@Composable
private fun HadithCollectionItem(
    cwt: CollectionWithTranslation,
    translationLangCode: String,
    compiler: String,
    isSahih: Boolean,
    onClick: () -> Unit,
) {
    val arabicTitle = cwt.getTitle("ar")
    val translatedTitle = cwt.getTitle(translationLangCode)
    val title = translatedTitle ?: arabicTitle
    val titleLangCode = if (translatedTitle == null) "ar" else translationLangCode

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
        shadowElevation = 1.dp,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (title != null) {
                        Text(
                            text = title,
                            modifier = Modifier.weight(1f, fill = false),
                            style = textStyle(
                                langCode = titleLangCode,
                                fontSize = typography.titleMedium.fontSize,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colorScheme.onSurface,
                        )
                    }

                    if (isSahih) {
                        Icon(
                            painter = painterResource(R.drawable.ic_star),
                            contentDescription = stringResource(R.string.hadith_sahih_collection),
                            modifier = Modifier.size(16.dp),
                            tint = colorScheme.primary,
                        )
                    }
                }

                Text(
                    text = compiler,
                    style = typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                )
            }

            Box(modifier = Modifier.widthIn(max = 112.dp)) {
                CollectionIcon(
                    collectionId = cwt.collection.id,
                    height = 52.dp,
                    contentDescription = arabicTitle?.takeUnless { it == title },
                )
            }
        }
    }
}
