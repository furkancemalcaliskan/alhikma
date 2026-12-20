package com.alhikma.android.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alhikma.android.R
import com.alhikma.android.db.entities.userdata.v2.UserCollection
import com.alhikma.android.db.entities.userdata.v2.UserCollectionWithCount
import com.alhikma.android.ui.LocalNavHostController
import com.alhikma.android.ui.components.common.AppBar
import com.alhikma.android.ui.components.common.Loader
import com.alhikma.android.ui.components.common.SearchTextField
import com.alhikma.android.ui.components.library.CollectionStyleBadge
import com.alhikma.android.ui.components.library.CreateUpdateCollectionSheet
import com.alhikma.android.ui.components.library.LibraryPreviewList
import com.alhikma.android.ui.components.library.SectionCreateButton
import com.alhikma.android.ui.components.library.SectionHeaderViewAll
import com.alhikma.android.ui.components.library.SectionTitle
import com.alhikma.android.ui.components.library.collectionIcon
import com.alhikma.android.ui.theme.alpha
import com.alhikma.android.ui.utils.formatDateTimeShort
import com.alhikma.android.ui.utils.keys.Routes
import com.alhikma.android.ui.viewModels.UserDataViewModel

@Composable
internal fun LibraryCollections(items: List<UserCollectionWithCount>) {
    val navigator = LocalNavHostController.current
    var createOpen by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(
            iconRes = R.drawable.ic_library,
            title = stringResource(R.string.my_collections),
            headerRightContent = if (items.isEmpty()) null else {
                { SectionHeaderViewAll { navigator.navigate(Routes.COLLECTIONS) } }
            },
        )

        if (items.isEmpty()) {
            CollectionsEmptyState(Modifier.padding(horizontal = 16.dp)) { createOpen = true }
        } else {
            LibraryPreviewList(items) { summary ->
                UserCollectionCard(summary.collection, summary.itemsCount) { collection ->
                    navigator.navigate(Routes.SINGLE_COLLECTION.args(collection.id, collection.name))
                }
            }
        }
    }

    CreateUpdateCollectionSheet(createOpen, onClose = { createOpen = false })
}

@Composable
internal fun CollectionsScreen(viewModel: UserDataViewModel = hiltViewModel()) {
    val navigator = LocalNavHostController.current
    val collections by viewModel.userCollections.collectAsStateWithLifecycle()
    var createOpen by rememberSaveable { mutableStateOf(false) }

    var query by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = { AppBar(title = stringResource(R.string.my_collections)) },
        bottomBar = {
            if (!collections.isNullOrEmpty()) {
                SectionCreateButton(
                    text = stringResource(R.string.new_collection),
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(24.dp),
                    onClick = { createOpen = true },
                )
            }
        },
    ) { padding ->
        val items = collections
        if (items == null) {
            Box(Modifier.padding(padding)) { Loader(fill = true) }
        } else if (items.isEmpty()) {
            CollectionsEmptyState(Modifier.padding(padding).padding(16.dp)) { createOpen = true }
        } else {
            val term = query.trim()
            val visible = remember(items, term) {
                items.filter { it.name.contains(term, ignoreCase = true) }
            }

            BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
                val columns = when {
                    maxWidth >= 840.dp -> 3
                    maxWidth >= 600.dp -> 2
                    else -> 1
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    stickyHeader {
                        SearchTextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier.fillMaxWidth().background(colorScheme.background),
                            leadingIcon = { Icon(painterResource(R.drawable.ic_search), null) },
                        )
                    }
                    if (visible.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text(stringResource(R.string.noResults), color = colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        items(visible, key = { it.id }) { collection ->
                            CollectionListCard(collection) {
                                navigator.navigate(Routes.SINGLE_COLLECTION.args(collection.id, collection.name))
                            }
                        }
                    }
                }
            }
        }
    }

    CreateUpdateCollectionSheet(createOpen, onClose = { createOpen = false })
}

@Composable
fun UserCollectionCard(
    collection: UserCollection,
    itemsCount: Int = collection.itemsCount,
    onClick: (UserCollection) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(collection) }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CollectionStyleBadge(collection.color, collection.icon, collectionIcon(null))
        Column(Modifier.weight(1f)) { CollectionCardText(collection.name, itemsCount) }
        LibraryPreviewChevron()
    }
}

@Composable
private fun CollectionListCard(collection: UserCollection, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = shapes.medium,
        color = colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            CollectionStyleBadge(collection.color, collection.icon, collectionIcon(null), size = 64.dp)
            Column(Modifier.weight(1f)) {
                CollectionCardText(collection.name, collection.itemsCount)
                Text(
                    text = formatDateTimeShort(collection.updatedAt),
                    modifier = Modifier.padding(top = 12.dp),
                    style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant.alpha(0.7f),
                    fontStyle = FontStyle.Italic,
                )
            }
        }
    }
}

@Composable
private fun CollectionCardText(name: String, itemsCount: Int) {
    Text(name, style = typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    Text(
        pluralStringResource(R.plurals.library_hadith_count, itemsCount, itemsCount),
        style = typography.bodyMedium,
        color = colorScheme.onSurfaceVariant,
    )
}

@Composable
fun CollectionsEmptyState(modifier: Modifier = Modifier, onCreateCollection: () -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, colorScheme.outlineVariant.alpha(0.6f), shapes.medium)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(R.string.no_collections),
            style = typography.bodyMedium,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        SectionCreateButton(stringResource(R.string.new_collection), onClick = onCreateCollection)
    }
}
