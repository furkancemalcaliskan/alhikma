package com.alhikma.android.ui.components.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.alhikma.android.R
import com.alhikma.android.db.entities.userdata.v2.UserCollection
import com.alhikma.android.ui.components.common.TextInput
import com.alhikma.android.ui.components.dialogs.BottomSheet
import com.alhikma.android.ui.viewModels.UserDataViewModel
import kotlinx.coroutines.launch
import java.util.Date


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateUpdateCollectionSheet(
    isOpen: Boolean,
    onClose: () -> Unit,
    collectionToUpdate: UserCollection? = null,
) {
    BottomSheet(
        isOpen = isOpen,
        onDismiss = onClose,
        title = stringResource(
            if (collectionToUpdate != null) R.string.update_collection else R.string.create_collection
        ),
    ) {
        Content(
            collectionToUpdate = collectionToUpdate,
            onClose = onClose,
        )
    }
}

@Composable
private fun ColumnScope.Content(
    collectionToUpdate: UserCollection?,
    onClose: () -> Unit,
    viewModel: UserDataViewModel = hiltViewModel(),
) {
    var value by rememberSaveable(collectionToUpdate?.id) { mutableStateOf(collectionToUpdate?.name ?: "") }
    var description by rememberSaveable(collectionToUpdate?.id) { mutableStateOf(collectionToUpdate?.description ?: "") }
    var color by rememberSaveable(collectionToUpdate?.id) { mutableStateOf(collectionToUpdate?.color) }
    var icon by rememberSaveable(collectionToUpdate?.id) { mutableStateOf(collectionToUpdate?.icon) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f, false)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TextInput(
            modifier = Modifier.fillMaxWidth(),
            value = value,
            onValueChange = {
                value = it
            },
            maxLines = 1,
            label = stringResource(R.string.collection_name),
            placeholder = stringResource(R.string.collection_name_hint),
        )
        TextInput(
            modifier = Modifier.fillMaxWidth(),
            value = description,
            onValueChange = {
                description = it
            },
            maxLines = 5,
            minLines = 5,
            label = stringResource(R.string.description),
            placeholder = stringResource(R.string.collection_description_hint),
        )

        CollectionStylePickers(color, icon, onColorChange = { color = it }, onIconChange = { icon = it })
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorScheme.surfaceContainer)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Button(
            modifier = Modifier.weight(1f),
            onClick = onClose,
            colors = ButtonDefaults.buttonColors(
                containerColor = colorScheme.surfaceVariant,
                contentColor = colorScheme.onSurfaceVariant,
            ),
        ) {
            Text(stringResource(R.string.cancel))
        }

        Button(
            modifier = Modifier.weight(1f),
            onClick = {
                scope.launch {
                    if (collectionToUpdate != null) {
                        viewModel.repo.updateUserCollection(
                            collectionToUpdate.copy(
                                name = value.trim(),
                                description = if (description.isBlank()) null else description.trim(),
                                color = color,
                                icon = icon,
                                updatedAt = Date(),
                            )
                        )
                    } else {
                        viewModel.repo.addUserCollection(
                            UserCollection(
                                name = value.trim(),
                                description = if (description.isBlank()) null else description.trim(),
                                color = color,
                                icon = icon,
                            )
                        )
                    }

                    onClose()
                }
            },
            enabled = value.isNotBlank(),
        ) {
            Text(stringResource(if (collectionToUpdate != null) R.string.update else R.string.create))
        }
    }
}
