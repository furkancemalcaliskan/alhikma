package com.alhikma.android.db.databases

import androidx.room3.migration.Migration
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private val retiredBlockTypes = setOf("translation_source", "translation_draft")

internal val MIGRATION_REMOVE_OBSOLETE_CONTENT_BLOCKS = Migration(1, 2) { connection ->
    connection.prepare(
        """
        SELECT rowid, blocks_json
        FROM hadith_contents
        WHERE rowid > ?
          AND (instr(blocks_json, '"translation_source"') > 0
            OR instr(blocks_json, '"translation_draft"') > 0
            OR instr(blocks_json, '"translation"') > 0)
        ORDER BY rowid
        LIMIT 256
        """.trimIndent(),
    ).use { select ->
        connection.prepare("UPDATE hadith_contents SET blocks_json = ? WHERE rowid = ?").use { update ->
            var lastRowId = Long.MIN_VALUE
            while (true) {
                select.bindLong(1, lastRowId)
                val rows = buildList {
                    while (select.step()) add(select.getLong(0) to select.getText(1))
                }
                select.reset()
                if (rows.isEmpty()) break

                for ((rowId, blocks) in rows) {
                    val retained = normalizeStoredContentBlocks(blocks) ?: continue
                    update.bindText(1, retained)
                    update.bindLong(2, rowId)
                    update.step()
                    update.reset()
                }
                lastRowId = rows.last().first
            }
        }
    }
}

internal fun normalizeStoredContentBlocks(blocks: String): String? {
    val parsed = runCatching { Json.parseToJsonElement(blocks) as? JsonArray }.getOrNull()
        ?: return null
    val retained = parsed.mapNotNull { block ->
        val fields = block as? JsonObject ?: return@mapNotNull block
        when ((fields["type"] as? JsonPrimitive)?.content) {
            in retiredBlockTypes -> null
            "translation" -> JsonObject(fields + ("type" to JsonPrimitive("matn")))
            else -> block
        }
    }
    val normalized = JsonArray(retained)
    return if (parsed == normalized) null else normalized.toString()
}
