package com.alhikma.android.ui.utils.preferences

import androidx.datastore.preferences.core.stringPreferencesKey
import com.alhikma.android.api.JsonHelper
import com.alhikma.android.ui.utils.shared_preference.DataStoreManager
import java.util.UUID
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException

@Serializable
data class HadithPin(
    val id: String,
    val title: String,
    val hadithId: String? = null,
    val color: String? = null,
    val icon: String? = null,
)

object HadithPinPreferences {
    private val key = stringPreferencesKey("hadith_pins")
    private val json = JsonHelper.json

    val pins = DataStoreManager.flow(key, "[]").map { stored ->
        try {
            json.decodeFromString<List<HadithPin>>(stored)
        } catch (_: SerializationException) {
            emptyList()
        }
    }

    suspend fun create(title: String, color: String?, icon: String?, hadithId: String? = null) {
        val pin = HadithPin(UUID.randomUUID().toString(), title.trim(), hadithId, color, icon)
        update { it + pin }
    }

    suspend fun move(id: String, hadithId: String) {
        update { pins -> pins.map { if (it.id == id) it.copy(hadithId = hadithId) else it } }
    }

    suspend fun edit(id: String, title: String, color: String?, icon: String?) {
        update { pins ->
            pins.map { if (it.id == id) it.copy(title = title.trim(), color = color, icon = icon) else it }
        }
    }

    suspend fun delete(id: String) {
        update { pins -> pins.filterNot { it.id == id } }
    }

    private suspend fun update(transform: (List<HadithPin>) -> List<HadithPin>) {
        DataStoreManager.edit {
            val current = json.decodeFromString<List<HadithPin>>(this[key] ?: "[]")
            this[key] = json.encodeToString(transform(current))
        }
    }
}
