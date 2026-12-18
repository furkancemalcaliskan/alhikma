package com.alhikma.android.ui.components.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.alhikma.android.R
import com.alhikma.android.db.entities.userdata.v2.UserBookmark
import com.alhikma.android.ui.components.dialogs.BottomSheetMenu
import com.alhikma.android.ui.components.dialogs.BottomSheetMenuItem
import com.alhikma.android.ui.components.library.AddToCollectionSheet
import com.alhikma.android.ui.components.library.BookmarkViewerData
import com.alhikma.android.ui.components.library.BookmarkViewerSheet
import com.alhikma.android.ui.components.reader.HadithMenuAction
import com.alhikma.android.ui.search.HadithSearchResult
import com.alhikma.android.ui.utils.extension.copyToClipboard
import com.alhikma.android.ui.utils.message.MessageUtils
import com.alhikma.android.ui.viewModels.UserDataViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@Composable
private fun Items(
    isBookmarked: Boolean,
    onItemClick: (HadithMenuAction) -> Unit,
) {
    BottomSheetMenuItem(
        text = stringResource(R.string.copy_hadith_number),
        icon = R.drawable.ic_clipboard,
    ) {
        onItemClick(HadithMenuAction.COPY_HADITH_NUMBER)
    }
    BottomSheetMenuItem(
        text = if (isBookmarked) stringResource(R.string.added_to_bookmarks) else stringResource(R.string.add_to_bookmarks),
        icon = if (isBookmarked) R.drawable.ic_bookmark_check else R.drawable.ic_bookmark_plus,
    ) {
        onItemClick(HadithMenuAction.ADD_TO_BOOKMARK)
    }
    BottomSheetMenuItem(
        text = stringResource(R.string.add_to_collection),
        icon = R.drawable.ic_library,
    ) {
        onItemClick(HadithMenuAction.ADD_TO_COLLECTION)
    }
}

@Composable
fun HadithSearchItemMenu(
    item: HadithSearchResult,
    isOpen: Boolean,
    onClose: () -> Unit,
    viewModel: UserDataViewModel = hiltViewModel(),
) {
    val isBookmarked by viewModel
        .isBookmarked(item.hadithId)
        .collectAsState()

    var addToCollectionRequest by remember { mutableStateOf<String?>(null) }
    var bookmarkViewerData by remember { mutableStateOf<BookmarkViewerData?>(null) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val copiedMessage = stringResource(R.string.copied_to_clipboard)

    BookmarkViewerSheet(bookmarkViewerData) {
        bookmarkViewerData = null
    }

    AddToCollectionSheet(addToCollectionRequest) {
        addToCollectionRequest = null
    }

    BottomSheetMenu(
        title = item.numbering.toString(),
        isOpen = isOpen,
        onDismiss = onClose,
        headerArrangement = Arrangement.Start,
    ) {
        Items(
            isBookmarked,
        ) { actionType ->
            when (actionType) {
                HadithMenuAction.ADD_TO_COLLECTION -> {
                    addToCollectionRequest = item.hadithId
                }

                HadithMenuAction.ADD_TO_BOOKMARK -> {
                    scope.launch {
                        if (!isBookmarked) {
                            viewModel.repo.addUserBookmark(
                                UserBookmark(
                                    hadithId = item.hadithId,
                                    remark = "",
                                )
                            )
                        }

                        withContext(Dispatchers.Main) {
                            bookmarkViewerData = BookmarkViewerData(
                                hadithId = item.hadithId,
                                openInReader = true,
                            )
                        }
                    }
                }

                HadithMenuAction.COPY_HADITH_NUMBER -> {
                    context.copyToClipboard(item.numbering.toString())

                    MessageUtils.showClipboardMessage(
                        context,
                        text = copiedMessage,
                    )
                }

                else -> {}
            }

            onClose()
        }
    }
}
