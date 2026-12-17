package com.alhikma.android.ui.utils.workers

import android.net.Uri
import com.alhikma.android.api.JsonHelper
import com.alhikma.android.api.RetrofitInstance
import com.alhikma.android.db.entities.v2.HadithBlock
import com.alhikma.android.db.entities.v2.HadithBlockType
import com.alhikma.android.helpers.CorpusImportPayload
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import java.io.File
import java.io.IOException
import java.security.DigestInputStream
import java.security.MessageDigest
import java.util.zip.GZIPInputStream

@Serializable
private data class TurkishTranslationSources(
    val schemaVersion: Int,
    val lang: String,
    val contentVersion: Int,
    val packageSha256: String,
    val sourceRefsByHadithId: Map<String, List<String>>,
    val generatedDrafts: JsonObject,
)

private val sourceReference = Regex("[a-z]+:[A-Za-z0-9][A-Za-z0-9 .,-]*")

/** Store attribution beside the translated text so it remains available offline. */
internal suspend fun CorpusImportPayload.withTurkishAttribution(
    packageFile: File,
    contentVersion: Int,
): CorpusImportPayload {
    val response = RetrofitInstance.content.downloadTurkishTranslationSources()
    val body = response.body()
        ?: throw IOException("Turkish translation source download failed: HTTP ${response.code()}")
    val sources = body.use {
        GZIPInputStream(it.byteStream()).bufferedReader().use { reader ->
            JsonHelper.json.decodeFromString<TurkishTranslationSources>(reader.readText())
        }
    }

    val digest = MessageDigest.getInstance("SHA-256")
    DigestInputStream(packageFile.inputStream().buffered(), digest).use { input ->
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        while (input.read(buffer) != -1) {
            // Reading the stream updates the digest.
        }
    }
    val packageHash = digest.digest().joinToString("") { "%02x".format(it) }
    check(sources.schemaVersion == 1 && sources.lang == "tr" &&
        sources.contentVersion == contentVersion && sources.packageSha256.equals(packageHash, ignoreCase = true)
    ) { "The Turkish translation source index does not match the package" }

    check(collections.isEmpty() && books.isEmpty() && chapters.isEmpty() && hadiths.isEmpty() &&
        hadithReferences.isEmpty() && hadithRelated.isEmpty() && hadithNarrators.isEmpty()
    ) { "Turkish translations must use the bundled hadith data and references" }

    val sourceIds = sources.sourceRefsByHadithId.keys
    val draftIds = sources.generatedDrafts.keys
    val contentIds = hadithContents.mapTo(hashSetOf()) { it.hadithId }
    check(hadithContents.isNotEmpty() && hadithContents.size == contentIds.size &&
        hadithContents.all { it.lang == "tr" } && sourceIds.none(draftIds::contains) &&
        contentIds == sourceIds + draftIds
    ) { "The Turkish translation source index has inconsistent hadith IDs" }

    return copy(hadithContents = hadithContents.map { content ->
        val attribution = if (content.hadithId in draftIds) {
            listOf(HadithBlock(HadithBlockType.TRANSLATION_DRAFT.type))
        } else {
            val refs = sources.sourceRefsByHadithId.getValue(content.hadithId)
            check(refs.isNotEmpty() && refs.all(sourceReference::matches)) {
                "Invalid Turkish translation source reference for ${content.hadithId}"
            }
            refs.distinct().map { reference ->
                HadithBlock(
                    HadithBlockType.TRANSLATION_SOURCE.type,
                    "https://sunnetimiz.com/${Uri.encode(reference, ":")}",
                )
            }
        }
        content.copy(blocksJson = JsonHelper.json.encodeToString(content.blocks + attribution))
    })
}
