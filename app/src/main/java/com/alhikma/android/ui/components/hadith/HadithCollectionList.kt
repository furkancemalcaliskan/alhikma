package com.alhikma.android.ui.components.hadith

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.alhikma.android.R
import com.alhikma.android.db.entities.v2.CollectionType
import com.alhikma.android.db.relations.CollectionWithTranslation
import com.alhikma.android.ui.utils.preferences.ReaderPreferences
import com.alhikma.android.ui.utils.text.textStyle
import com.alhikma.android.ui.viewModels.CollectionListViewModel

@Composable
fun HadithCollectionList(
    onCollectionClick: (collectionId: String) -> Unit,
    vm: CollectionListViewModel = hiltViewModel(),
) {
    val collections by vm.collections.collectAsState()
    val translationLangCode = ReaderPreferences.observeHadithTranslation()

    val grouped by remember {
        derivedStateOf {
            collections.groupBy { it.collection.type }
        }
    }

    val decorationTint = colorScheme.primary

    Column(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 150.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        grouped.forEach { (type, items) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center
            ) {
                Image(
                    painterResource(R.drawable.vector_1),
                    contentDescription = null,
                    modifier = Modifier.height(24.dp),
                    colorFilter = ColorFilter.tint(decorationTint)
                )

                Text(
                    when (type) {
                        CollectionType.COLLECTION -> stringResource(R.string.primaryCollections)
                        CollectionType.SELECTION -> stringResource(R.string.selection)
                    },
                    style = typography.titleSmall,
                    color = colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp),
                    textAlign = TextAlign.Center
                )

                Image(
                    painterResource(R.drawable.vector_1),
                    contentDescription = null,
                    modifier = Modifier
                        .height(24.dp)
                        .scale(-1f, 1f),
                    colorFilter = ColorFilter.tint(decorationTint)
                )
            }

            items.forEach { collection ->
                HadithCollectionItem(
                    cwt = collection,
                    translationLangCode = translationLangCode,
                ) {
                    onCollectionClick(collection.collection.id)
                }
            }
        }

    }
}

@Composable
private fun HadithCollectionItem(
    cwt: CollectionWithTranslation,
    translationLangCode: String,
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
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (title != null) {
                    Text(
                        text = title,
                        style = textStyle(
                            langCode = titleLangCode,
                            fontSize = typography.titleMedium.fontSize,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colorScheme.onSurface,
                    )
                }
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
