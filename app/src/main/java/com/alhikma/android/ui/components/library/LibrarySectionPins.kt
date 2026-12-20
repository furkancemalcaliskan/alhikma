package com.alhikma.android.ui.components.library

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alhikma.android.R
import com.alhikma.android.ui.LocalNavHostController
import com.alhikma.android.ui.components.dialogs.AlertDialog
import com.alhikma.android.ui.components.dialogs.AlertDialogAction
import com.alhikma.android.ui.components.dialogs.AlertDialogActionStyle
import com.alhikma.android.ui.utils.keys.Routes
import com.alhikma.android.ui.utils.preferences.HadithPinPreferences
import com.alhikma.android.ui.viewModels.LibraryPin
import kotlinx.coroutines.launch

@Composable
internal fun LibrarySectionPins(pins: List<LibraryPin>) {
    var createOpen by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(
            iconRes = R.drawable.ic_hadith_pin,
            title = stringResource(R.string.hadith_pins),
            headerRightContent = {
                SectionCreateButton(stringResource(R.string.new_hadith_pin)) { createOpen = true }
            },
        )

        if (pins.isEmpty()) {
            SectionEmptyMessage(stringResource(R.string.no_hadith_pins))
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(pins, key = { it.pin.id }) { LibraryPinCard(it) }
            }
        }
    }

    if (createOpen) {
        HadithPinEditor(onClose = { createOpen = false })
    }
}

@Composable
private fun LibraryPinCard(entry: LibraryPin) {
    val pin = entry.pin
    val hadith = entry.hadith
    val bookId = hadith?.hwc?.bookId
    val navigator = LocalNavHostController.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var menuOpen by remember { mutableStateOf(false) }
    var editOpen by rememberSaveable { mutableStateOf(false) }
    var deleteOpen by rememberSaveable { mutableStateOf(false) }
    val subtitle = when {
        pin.hadithId == null -> AnnotatedString(stringResource(R.string.hadith_pin_unlinked))
        bookId != null -> hadith.numbering
        else -> AnnotatedString(stringResource(R.string.hadith_pin_unavailable))
    }

    Box {
        Surface(
            modifier = Modifier.width(200.dp),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Row(
                modifier = Modifier
                    .combinedClickable(
                        onClick = {
                            if (bookId == null || pin.hadithId == null) menuOpen = true
                            else navigator.navigate(Routes.READER.args(bookId, pin.hadithId))
                        },
                        onLongClick = { menuOpen = true },
                    )
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CollectionStyleBadge(pin.color, pin.icon, R.drawable.ic_hadith_pin)
                Column {
                    Text(pin.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.edit)) },
                leadingIcon = { Icon(painterResource(R.drawable.pencil_line), null) },
                onClick = {
                    menuOpen = false
                    editOpen = true
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.delete)) },
                leadingIcon = { Icon(painterResource(R.drawable.ic_delete), null) },
                onClick = {
                    menuOpen = false
                    deleteOpen = true
                },
            )
        }
    }

    if (editOpen) {
        HadithPinEditor(pin = pin, onClose = { editOpen = false })
    }
    AlertDialog(
        isOpen = deleteOpen,
        onClose = { deleteOpen = false },
        title = stringResource(R.string.delete),
        actions = listOf(
            AlertDialogAction(text = stringResource(R.string.cancel)),
            AlertDialogAction(
                text = stringResource(R.string.delete),
                style = AlertDialogActionStyle.Danger,
                onClick = {
                    scope.launch {
                        persistHadithPinChange(context) { HadithPinPreferences.delete(pin.id) }
                    }
                },
            ),
        ),
    ) {
        Text(pin.title)
    }
}
