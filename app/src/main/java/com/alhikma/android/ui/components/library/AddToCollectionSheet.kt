package com.alhikma.android.ui.components.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.alhikma.android.R
import com.alhikma.android.ui.components.common.Loader
import com.alhikma.android.ui.components.common.SearchTextField
import com.alhikma.android.ui.screens.main.CollectionsEmptyState
import com.alhikma.android.ui.viewModels.UserDataViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToCollectionSheet(
    hadithId: String?,
    onClose: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(true) { sheetValue ->
        when (sheetValue) {
            SheetValue.Hidden -> false
            SheetValue.Expanded,
            SheetValue.PartiallyExpanded,
                -> true
        }
    }

    if (hadithId == null) {
        return
    }

    ModalBottomSheet(
        onDismissRequest = {
            onClose()
        },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        properties = ModalBottomSheetProperties(
            shouldDismissOnBackPress = false,
        ),
        dragHandle = {},
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.add_to_collection),
                style = MaterialTheme.typography.titleMedium,
            )

        }

        Content(
            hadithId = hadithId,
            onClose = onClose,
        )
    }
}


@Composable
private fun Content(
    hadithId: String,
    onClose: () -> Unit,
    viewModel: UserDataViewModel = hiltViewModel(),
) {
    var showCreateCollectionSheet by remember { mutableStateOf(false) }

    CreateUpdateCollectionSheet(
        showCreateCollectionSheet,
        onClose = { showCreateCollectionSheet = false },
    )

    val userCollections by viewModel.userCollections.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var initialCollectionIds by remember(hadithId) { mutableStateOf<Set<Long>?>(null) }
    var selectedCollectionIds by remember(hadithId) { mutableStateOf<Set<Long>?>(null) }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(hadithId) {
        viewModel.repo.loadCollectionsForHadith(hadithId).collect { items ->
            initialCollectionIds = items.map { it.id }.toSet()
        }
    }

    val initial = initialCollectionIds
    val selected = selectedCollectionIds ?: initial.orEmpty()
    val isDeleting = !initial.isNullOrEmpty() && selected.isEmpty()

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            stringResource(R.string.select_collections),
            modifier = Modifier.padding(vertical = 8.dp),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )

        val collections = userCollections
        if (collections == null || initial == null) {
            Box(Modifier.padding(36.dp), contentAlignment = Alignment.Center) { Loader() }
        } else if (collections.isEmpty()) {
            CollectionsEmptyState(onCreateCollection = { showCreateCollectionSheet = true })
        } else {
            SearchTextField(value = query, onValueChange = { query = it })
            val visible = collections.filter { it.name.contains(query.trim(), ignoreCase = true) }
            if (visible.isEmpty()) {
                Text(
                    text = stringResource(R.string.noResults),
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(16.dp),
                )
            }

            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
                items(visible, key = { it.id }) { collection ->
                    val checked = collection.id in selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(
                                value = checked,
                                role = Role.Checkbox,
                                onValueChange = {
                                    selectedCollectionIds = if (checked) selected - collection.id
                                    else selected + collection.id
                                },
                            )
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = checked, onCheckedChange = null)
                        CollectionStyleBadge(collection.color, collection.icon, collectionIcon(null), size = 40.dp)
                        Column(Modifier.weight(1f)) {
                            Text(collection.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                pluralStringResource(R.plurals.library_hadith_count, collection.itemsCount, collection.itemsCount),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Button(
            modifier = Modifier.weight(1f),
            onClick = onClose,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        ) {
            Text(stringResource(R.string.cancel))
        }

        Button(
            modifier = Modifier.weight(1f),
            onClick = {
                if (initial == null || saving) return@Button
                saving = true
                scope.launch {
                    try {
                        viewModel.repo.dao.updateHadithCollectionMembership(
                            hadithId = hadithId,
                            add = selected - initial,
                            remove = initial - selected,
                        )
                        onClose()
                    } finally {
                        saving = false
                    }
                }
            },
            enabled = initial != null && selected != initial && !saving,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isDeleting) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                },

                contentColor = if (isDeleting) {
                    MaterialTheme.colorScheme.onError
                } else {
                    MaterialTheme.colorScheme.onPrimary
                },
            ),
        ) {
            Text(
                if (isDeleting) stringResource(R.string.remove)
                else if (initial.isNullOrEmpty()) stringResource(R.string.add_to_collection)
                else stringResource(R.string.update)
            )
        }
    }
}
