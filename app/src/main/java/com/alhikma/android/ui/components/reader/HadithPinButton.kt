package com.alhikma.android.ui.components.reader

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alhikma.android.R
import com.alhikma.android.ui.components.dialogs.SimpleTooltip
import com.alhikma.android.ui.components.library.CollectionStyleBadge
import com.alhikma.android.ui.components.library.HadithPinEditor
import com.alhikma.android.ui.components.library.collectionColor
import com.alhikma.android.ui.components.library.collectionIcon
import com.alhikma.android.ui.components.library.persistHadithPinChange
import com.alhikma.android.ui.utils.preferences.HadithPin
import com.alhikma.android.ui.utils.preferences.HadithPinPreferences
import kotlinx.coroutines.launch

internal val LocalHadithPins = compositionLocalOf { emptyList<HadithPin>() }

@Composable
internal fun HadithPinButton(hadithId: String, containerColor: Color, contentColor: Color) {
    val pins = LocalHadithPins.current
    val currentPin = pins.firstOrNull { it.hadithId == hadithId }
    val label = currentPin?.title ?: stringResource(R.string.hadith_pins)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var menuOpen by remember(hadithId) { mutableStateOf(false) }
    var editorOpen by rememberSaveable(hadithId) { mutableStateOf(false) }

    Box {
        SimpleTooltip(text = label) {
            IconButton(
                onClick = { menuOpen = true },
                modifier = Modifier.size(32.dp).semantics { contentDescription = label },
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = currentPin?.let { collectionColor(it.color) } ?: containerColor,
                    contentColor = if (currentPin == null) contentColor else Color.White,
                ),
            ) {
                Icon(
                    painter = painterResource(currentPin?.icon?.let(::collectionIcon) ?: R.drawable.ic_hadith_pin),
                    contentDescription = null,
                    modifier = Modifier.padding(6.dp),
                )
            }
        }

        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.new_hadith_pin)) },
                leadingIcon = { Icon(painterResource(R.drawable.ic_hadith_pin), null) },
                onClick = {
                    menuOpen = false
                    editorOpen = true
                },
            )
            pins.forEach { pin ->
                DropdownMenuItem(
                    text = { Text(pin.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = {
                        CollectionStyleBadge(
                            pin.color, pin.icon, R.drawable.ic_hadith_pin, size = 24.dp,
                        )
                    },
                    onClick = {
                        menuOpen = false
                        scope.launch {
                            persistHadithPinChange(context) {
                                HadithPinPreferences.move(pin.id, hadithId)
                            }
                        }
                    },
                )
            }
        }
    }

    if (editorOpen) {
        HadithPinEditor(hadithId = hadithId, onClose = { editorOpen = false })
    }
}
