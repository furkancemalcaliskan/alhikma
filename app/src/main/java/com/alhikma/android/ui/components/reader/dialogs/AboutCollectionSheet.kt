package com.alhikma.android.ui.components.reader.dialogs

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.alhikma.android.R
import com.alhikma.android.helpers.HadithHelper
import com.alhikma.android.ui.components.dialogs.BottomSheet
import com.alhikma.android.ui.components.dialogs.SimpleTooltip

@Composable
fun AboutCollectionSheet(collectionId: String, iconOnly: Boolean = false) {
    val descriptionRes = collectionDescription(collectionId) ?: return
    val label = stringResource(R.string.about_collection)
    var showSheet by rememberSaveable(collectionId) { mutableStateOf(false) }

    if (iconOnly) {
        SimpleTooltip(text = label) {
            IconButton(onClick = { showSheet = true }) {
                Icon(
                    painter = painterResource(R.drawable.ic_info),
                    contentDescription = label,
                )
            }
        }
    } else {
        Row(
            modifier = Modifier
                .padding(top = 20.dp)
                .clip(shapes.small)
                .background(colorScheme.surfaceVariant)
                .clickable(role = Role.Button) { showSheet = true }
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .alpha(0.8f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_info),
                contentDescription = null,
                tint = colorScheme.onSurface,
                modifier = Modifier
                    .padding(end = 5.dp)
                    .size(16.dp),
            )
            Text(text = label, style = typography.labelMedium)
        }
    }

    BottomSheet(
        isOpen = showSheet,
        onDismiss = { showSheet = false },
    ) {
        val description = stringResource(descriptionRes)
        val linkColor = colorScheme.primary
        val text = remember(description, linkColor) {
            AnnotatedString.fromHtml(
                htmlString = description,
                linkStyles = TextLinkStyles(
                    style = SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline),
                ),
            )
        }

        Text(
            text = text,
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 120.dp),
        )
    }
}

@StringRes
private fun collectionDescription(collectionId: String): Int? = when (collectionId) {
    "abudawud" -> R.string.collection_description_abudawud
    "bukhari" -> R.string.collection_description_bukhari
    HadithHelper.FORTY_COLLECTION_ID -> R.string.collection_description_forty
    "ibnmajah" -> R.string.collection_description_ibnmajah
    "malik" -> R.string.collection_description_malik
    "muslim" -> R.string.collection_description_muslim
    "nasai" -> R.string.collection_description_nasai
    "riyadussalihin" -> R.string.collection_description_riyadussalihin
    "tirmidhi" -> R.string.collection_description_tirmidhi
    else -> null
}
