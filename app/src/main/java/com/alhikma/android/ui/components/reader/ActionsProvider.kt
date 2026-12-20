package com.alhikma.android.ui.components.reader

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alhikma.android.R
import com.alhikma.android.helpers.HadithGradeText
import com.alhikma.android.ui.components.dialogs.BottomSheet
import com.alhikma.android.ui.components.library.BookmarkViewerData
import com.alhikma.android.ui.components.library.BookmarkViewerSheet
import com.alhikma.android.ui.components.library.AddToCollectionSheet
import com.alhikma.android.ui.components.reader.dialogs.HadithGradeInfoSheet
import com.alhikma.android.ui.components.reader.dialogs.HadithReferenceSheet
import com.alhikma.android.ui.components.reader.dialogs.NarratorsChainSheet
import com.alhikma.android.ui.components.reader.dialogs.QuickReference
import com.alhikma.android.ui.components.reader.dialogs.QuickReferenceData
import com.alhikma.android.ui.helpers.NavigationHelper
import com.alhikma.android.ui.models.QuranReference
import com.alhikma.android.ui.utils.preferences.HadithPinPreferences

data class HadithActions(
    val onHadithOption: (hadithId: String) -> Unit,
    val onAddToCollectionRequest: (hadithId: String) -> Unit,
    val onBookmarkViewerRequest: (BookmarkViewerData) -> Unit,
    val onNumberReferenceRequest: (hadithId: String) -> Unit,
    val onQuickReferenceRequest: (hadithId: String) -> Unit,
    val onQuranReferenceRequest: (QuranReference) -> Unit,
    val showGradeInfo: (gradeText: HadithGradeText) -> Unit,
    val showNarratorsChain: (hadithId: String) -> Unit,
)

val LocalHadithActions = staticCompositionLocalOf<HadithActions> {
    error("LocalHadithActions not provided")
}

@Composable
fun ActionsProvider(
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current

    var browserReference by remember { mutableStateOf<QuranReference.Discrete?>(null) }
    var activeNumberReferenceHadithId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeHadithMenuId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeGradeInfo by rememberSaveable { mutableStateOf<HadithGradeText?>(null) }
    var activeNarratorsChainHadithId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeQuickReference by remember { mutableStateOf<QuickReferenceData?>(null) }
    var addToCollectionRequest by remember { mutableStateOf<String?>(null) }
    var bookmarkViewerData by remember { mutableStateOf<BookmarkViewerData?>(null) }

    val pins by HadithPinPreferences.pins.collectAsStateWithLifecycle(initialValue = emptyList())
    CompositionLocalProvider(
        LocalHadithPins provides pins,
        LocalHadithActions provides HadithActions(
            onHadithOption = {
                activeHadithMenuId = it
            },
            onAddToCollectionRequest = {
                addToCollectionRequest = it
            },
            onBookmarkViewerRequest = {
                bookmarkViewerData = it
            },
            onNumberReferenceRequest = {
                activeNumberReferenceHadithId = it
            },
            onQuickReferenceRequest = { id ->
                activeQuickReference = QuickReferenceData(hadithIds = listOf(id))
            },
            onQuranReferenceRequest = { reference ->
                if (!NavigationHelper.openQuranReference(context, reference)) {
                    if (reference is QuranReference.Discrete) {
                        browserReference = reference
                    } else {
                        NavigationHelper.openQuranReferenceInBrowser(
                            context, reference.chapterNo, reference.verseArgument()
                        )
                    }
                }
            },
            showGradeInfo = {
                activeGradeInfo = it
            },
            showNarratorsChain = {
                activeNarratorsChainHadithId = it
            },
        )
    ) {
        content()

        HadithReferenceSheet(activeNumberReferenceHadithId) {
            activeNumberReferenceHadithId = null
        }

        HadithGradeInfoSheet(activeGradeInfo) {
            activeGradeInfo = null
        }

        NarratorsChainSheet(activeNarratorsChainHadithId) {
            activeNarratorsChainHadithId = null
        }

        HadithMenu(
            hadithId = activeHadithMenuId,
            onClose = {
                activeHadithMenuId = null
            },
        )

    }

    BottomSheet(
        isOpen = browserReference != null,
        onDismiss = { browserReference = null },
        title = stringResource(R.string.quran_references),
    ) {
        val reference = browserReference ?: return@BottomSheet
        Column(Modifier.padding(16.dp)) {
            reference.verses.sorted().forEach { verse ->
                TextButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        browserReference = null
                        NavigationHelper.openQuranReferenceInBrowser(
                            context, reference.chapterNo, verse.toString()
                        )
                    },
                ) {
                    Text("${reference.chapterNo}:$verse")
                }
            }
        }
    }

    QuickReference(activeQuickReference) {
        activeQuickReference = null
    }

    BookmarkViewerSheet(bookmarkViewerData) {
        bookmarkViewerData = null
    }

    AddToCollectionSheet(addToCollectionRequest) {
        addToCollectionRequest = null
    }
}
