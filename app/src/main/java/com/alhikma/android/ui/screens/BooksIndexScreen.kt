package com.alhikma.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.alhikma.android.R
import com.alhikma.android.db.relations.BookWithTranslation
import com.alhikma.android.db.relations.CollectionWithTranslation
import com.alhikma.android.ui.LocalNavHostController
import com.alhikma.android.ui.components.common.ArtworkTopAppBar
import com.alhikma.android.ui.components.common.SearchTextField
import com.alhikma.android.ui.components.common.rememberArtworkTopAppBarScrollBehavior
import com.alhikma.android.ui.components.hadith.CollectionIcon
import com.alhikma.android.ui.components.reader.dialogs.AboutCollectionSheet
import com.alhikma.android.ui.components.reader.dialogs.BookItemCard
import com.alhikma.android.ui.safeNavigate
import com.alhikma.android.ui.utils.keys.Routes
import com.alhikma.android.ui.utils.preferences.ReaderPreferences
import com.alhikma.android.ui.utils.text.textStyle
import com.alhikma.android.ui.viewModels.BookListViewModel

private const val BOOK_SEARCH_GRID_KEY = "book_search"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BooksIndexScreen(collectionId: String) {
    val navController = LocalNavHostController.current
    val vm: BookListViewModel = hiltViewModel()
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val gridState = rememberLazyGridState()
    val scrollBehavior = rememberArtworkTopAppBarScrollBehavior()
    val translationLangCode = ReaderPreferences.observeHadithTranslation()

    LaunchedEffect(collectionId) {
        vm.setCollectionId(collectionId)
    }

    val collection = vm.cwt
    val localizedTitle = collection?.getTitle(translationLangCode)?.takeIf { it.isNotBlank() }
    val arabicTitle = collection?.getTitle("ar")
    val title = localizedTitle ?: arabicTitle
    val titleLangCode = if (localizedTitle == null) "ar" else translationLangCode

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            ArtworkTopAppBar(
                scrollBehavior = scrollBehavior,
                artwork = { height ->
                    CollectionIcon(
                        collectionId,
                        height = height,
                        contentDescription = arabicTitle?.takeUnless { it == title },
                    )
                },
                onBack = { navController.popBackStack() },
                title = {
                    if (title != null) {
                        Text(
                            text = title,
                            modifier = Modifier.semantics { heading() },
                            style = textStyle(
                                langCode = titleLangCode,
                                fontSize = typography.titleMedium.fontSize,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            textAlign = TextAlign.Center,
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        BooksGrid(
            modifier = Modifier
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues),
            collection = collection,
            books = vm.books,
            translationLangCode = translationLangCode,
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            gridState = gridState,
        )
    }
}

@Composable
private fun BooksGrid(
    modifier: Modifier,
    collection: CollectionWithTranslation?,
    books: List<BookWithTranslation>,
    translationLangCode: String,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    gridState: LazyGridState,
) {
    val navController = LocalNavHostController.current
    val totalBooks = books.size
    val totalHadiths = books.sumOf { it.hadithCount ?: 0 }

    val filteredBooks = remember(searchQuery, books) {
        if (searchQuery.isBlank()) books
        else {
            books.filter { bwt ->
                val searchString = buildString {
                    bwt.book.number?.let { append(it) }
                    bwt.translations.forEach { translation ->
                        translation.title?.let { append(it) }
                        translation.intro?.let { append(it) }
                        translation.notes?.let { append(it) }
                        translation.preamble?.let { append(it) }
                    }
                }

                searchString.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    BoxWithConstraints(modifier = modifier) {
        val columnCount = maxOf(1, (maxWidth / 300.dp).toInt())

        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(columnCount),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 128.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colorScheme.surfaceContainer)
                        .padding(horizontal = 25.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "${stringResource(R.string.totalBooks, totalBooks)} • ${stringResource(R.string.totalHadiths, totalHadiths)}",
                        style = typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )

                    if (collection != null) {
                        AboutCollectionSheet(collection)
                    }
                }
            }

            stickyHeader(key = BOOK_SEARCH_GRID_KEY) {
                Surface(color = colorScheme.background) {
                    SearchTextField(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        placeholder = stringResource(R.string.search_book),
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                    )
                }
            }

            items(
                count = filteredBooks.size,
                key = { index ->
                    val bwi = filteredBooks[index]
                    bwi.book.id
                },
            ) { index ->
                val bwt = filteredBooks[index]
                val leftPad = if (index % columnCount == 0) 16 else 0
                val rightPad = if (index % columnCount == columnCount - 1) 16 else 0

                BookItemCard(
                    translationLangCode = translationLangCode,
                    modifier = Modifier
                        .padding(top = if (index == 0) 6.dp else 0.dp)
                        .padding(start = leftPad.dp, end = rightPad.dp),
                    bwt = bwt,
                ) {
                    navController.safeNavigate(Routes.READER.args(bwt.book.id))
                }
            }
        }
    }
}

@Composable
fun BookMetaInfoCard(
    text: String,
) {
    Box(
        modifier = Modifier
            .clip(shapes.small)
            .background(colorScheme.background)
            .padding(PaddingValues(horizontal = 8.dp, vertical = 4.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = typography.bodyMedium,
        )
    }
}
