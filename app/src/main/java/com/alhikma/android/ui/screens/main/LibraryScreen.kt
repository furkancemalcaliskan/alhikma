package com.alhikma.android.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alhikma.android.R
import com.alhikma.android.ui.LocalNavHostController
import com.alhikma.android.ui.components.common.AppBar
import com.alhikma.android.ui.components.common.Loader
import com.alhikma.android.ui.components.homepage.AppUpdateBanner
import com.alhikma.android.ui.components.homepage.TranslationUpdateBanner
import com.alhikma.android.ui.components.library.BookmarkViewerData
import com.alhikma.android.ui.components.library.BookmarkViewerSheet
import com.alhikma.android.ui.components.library.LibraryPreviewList
import com.alhikma.android.ui.components.library.LibrarySectionPins
import com.alhikma.android.ui.components.library.SectionEmptyMessage
import com.alhikma.android.ui.components.library.SectionHeaderViewAll
import com.alhikma.android.ui.components.library.SectionTitle
import com.alhikma.android.ui.models.userdata.ReadHistoryNormalized
import com.alhikma.android.ui.models.userdata.UserBookmarkNormalized
import com.alhikma.android.ui.theme.alpha
import com.alhikma.android.ui.utils.keys.Routes
import com.alhikma.android.ui.viewModels.LibraryPreview

@Composable
internal fun LibraryScreen(preview: LibraryPreview?) {
    Scaffold(
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
        ),
        topBar = {
            AppBar(title = stringResource(R.string.library), showNavigationIcon = false)
        },
    ) { paddingValues ->
        if (preview == null) {
            Box(Modifier.padding(paddingValues)) { Loader(fill = true) }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(top = 16.dp, bottom = 192.dp),
        ) {
            AppUpdateBanner()
            TranslationUpdateBanner()

            Column(
                modifier = Modifier.padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(30.dp),
            ) {
                LibraryReadHistory(preview.readHistory)
                LibraryBookmarks(preview.bookmarks)
                LibrarySectionPins(preview.pins)
                LibraryCollections(preview.collections)
            }
        }
    }
}

@Composable
private fun LibraryReadHistory(history: List<ReadHistoryNormalized>) {
    val navigator = LocalNavHostController.current

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(
            iconRes = R.drawable.ic_history,
            title = stringResource(R.string.continue_reading),
            headerRightContent = if (history.isEmpty()) null else {
                { SectionHeaderViewAll { navigator.navigate(Routes.READING_HISTORY) } }
            },
        )

        if (history.isEmpty()) {
            SectionEmptyMessage(stringResource(R.string.no_reading_history))
        } else {
            LibraryPreviewList(history) { item ->
                val bookId = item.ui.hwc?.bookId
                HistoryCard(
                    item = item,
                    active = item.item.hadithId == history.first().item.hadithId,
                    onOpen = {
                        if (bookId != null) navigator.navigate(Routes.READER.args(bookId, item.item.hadithId))
                    },
                )
            }
        }
    }
}

@Composable
private fun HistoryCard(item: ReadHistoryNormalized, active: Boolean, onOpen: () -> Unit) {
    Surface(
        color = if (active) colorScheme.surfaceContainer else androidx.compose.ui.graphics.Color.Transparent,
        tonalElevation = if (active) 2.dp else 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = item.ui.hwc != null, onClick = onOpen)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(if (active) 14.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = shapes.medium,
                color = if (active) colorScheme.primaryContainer else colorScheme.surfaceVariant.alpha(0.55f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_book_open),
                        contentDescription = null,
                        tint = if (active) colorScheme.onPrimaryContainer else colorScheme.primary,
                        modifier = Modifier.size(if (active) 20.dp else 18.dp),
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    item.ui.numbering,
                    style = typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    item.ui.bookTitle,
                    style = typography.bodyMedium,
                    color = colorScheme.onSurface.alpha(0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!active) LibraryPreviewChevron()
        }
    }
}

@Composable
private fun LibraryBookmarks(bookmarks: List<UserBookmarkNormalized>) {
    val navigator = LocalNavHostController.current
    var openHadithId by rememberSaveable { mutableStateOf<String?>(null) }

    BookmarkViewerSheet(openHadithId?.let { BookmarkViewerData(hadithId = it, openInReader = true) }) {
        openHadithId = null
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(
            iconRes = R.drawable.ic_bookmark,
            title = stringResource(R.string.bookmarks),
            headerRightContent = if (bookmarks.isEmpty()) null else {
                { SectionHeaderViewAll { navigator.navigate(Routes.BOOKMARKS) } }
            },
        )

        if (bookmarks.isEmpty()) {
            SectionEmptyMessage(stringResource(R.string.no_bookmarks))
        } else {
            LibraryPreviewList(bookmarks) { bookmark ->
                BookmarkCard(bookmark) { openHadithId = bookmark.item.hadithId }
            }
        }
    }
}

@Composable
private fun BookmarkCard(bookmark: UserBookmarkNormalized, onOpen: () -> Unit) {
    Column(
        modifier = Modifier
            .clickable(onClick = onOpen)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(12.dp),
                color = colorScheme.surfaceVariant.alpha(0.55f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_bookmark), contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    bookmark.ui.bookTitle,
                    style = typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    bookmark.ui.numbering,
                    style = typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
            LibraryPreviewChevron()
        }

        bookmark.item.remark.takeIf { it.isNotBlank() }?.let { note ->
            Text(
                text = buildAnnotatedString {
                    appendInlineContent("note_icon", "[⋯]")
                    append(" ")
                    append(note)
                },
                inlineContent = mapOf(
                    "note_icon" to InlineTextContent(
                        Placeholder(16.sp, 16.sp, PlaceholderVerticalAlign.Center),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.pencil_line),
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                        )
                    },
                ),
                style = typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 58.dp, top = 8.dp),
            )
        }
    }
}

@Composable
internal fun LibraryPreviewChevron() {
    Icon(
        painter = painterResource(R.drawable.ic_chevron_right),
        contentDescription = null,
        modifier = Modifier.size(18.dp),
        tint = colorScheme.onSurfaceVariant.alpha(0.65f),
    )
}
