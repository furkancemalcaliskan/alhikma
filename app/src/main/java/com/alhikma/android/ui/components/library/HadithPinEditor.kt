package com.alhikma.android.ui.components.library

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alhikma.android.R
import com.alhikma.android.ui.components.common.TextInput
import com.alhikma.android.ui.components.dialogs.BottomSheet
import com.alhikma.android.ui.utils.preferences.HadithPin
import com.alhikma.android.ui.utils.preferences.HadithPinPreferences
import java.io.IOException
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException

@Composable
internal fun HadithPinEditor(
    onClose: () -> Unit,
    pin: HadithPin? = null,
    hadithId: String? = null,
) {
    var title by rememberSaveable(pin?.id) { mutableStateOf(pin?.title.orEmpty()) }
    var color by rememberSaveable(pin?.id) { mutableStateOf(pin?.color) }
    var icon by rememberSaveable(pin?.id) { mutableStateOf(pin?.icon) }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    BottomSheet(
        isOpen = true,
        onDismiss = { if (!saving) onClose() },
        title = stringResource(if (pin == null) R.string.new_hadith_pin else R.string.edit),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            TextInput(
                modifier = Modifier.fillMaxWidth(),
                value = title,
                onValueChange = { title = it },
                maxLines = 1,
                label = stringResource(R.string.hadith_pin_title),
            )
            CollectionStylePickers(color, icon, onColorChange = { color = it }, onIconChange = { icon = it })
        }

        Button(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            enabled = title.isNotBlank() && !saving,
            onClick = {
                saving = true
                scope.launch {
                    try {
                        persistHadithPinChange(context) {
                            if (pin == null) HadithPinPreferences.create(title, color, icon, hadithId)
                            else HadithPinPreferences.edit(pin.id, title, color, icon)
                            onClose()
                        }
                    } finally {
                        saving = false
                    }
                }
            },
        ) {
            Text(stringResource(if (pin == null) R.string.create else R.string.update))
        }
    }
}

internal suspend fun persistHadithPinChange(context: Context, change: suspend () -> Unit) {
    try {
        change()
    } catch (_: IOException) {
        Toast.makeText(context, R.string.hadith_pin_save_error, Toast.LENGTH_SHORT).show()
    } catch (_: SerializationException) {
        Toast.makeText(context, R.string.hadith_pin_save_error, Toast.LENGTH_SHORT).show()
    }
}
