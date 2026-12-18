package com.alhikma.android.helpers

import android.content.Context
import android.content.res.AssetManager
import androidx.room3.withWriteTransaction
import com.alhikma.android.Logger
import com.alhikma.android.db.databases.HadithDatabase
import com.alhikma.android.db.databases.HadithDatabaseLegacy
import com.alhikma.android.deliverable.v1.CorpusBundle
import com.alhikma.android.ui.utils.preferences.AppPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.FileNotFoundException
import java.util.zip.GZIPInputStream

private fun isGzipPayload(bytes: ByteArray): Boolean = bytes.size >= 2 && (bytes[0].toInt() and 0xff) == 0x1f && (bytes[1].toInt() and 0xff) == 0x8b

private fun AssetManager.readCorpusAssetBytes(basePath: String): Pair<String, ByteArray>? {
    for (extension in listOf(".pb.gz", ".pb")) {
        val path = basePath + extension

        try {
            open(path).use { return path to it.readBytes() }
        } catch (_: FileNotFoundException) {
        }
    }

    return null
}

private fun parseCorpusAsset(bytes: ByteArray): CorpusBundle =
    if (isGzipPayload(bytes)) {
        GZIPInputStream(ByteArrayInputStream(bytes)).use { CorpusBundle.parseFrom(it) }
    } else {
        CorpusBundle.parseFrom(bytes)
    }

object DatabaseHelper {
    const val TURKISH_CATALOG_VERSION = 2

    suspend fun upgradeFortyHadithCollection(context: Context, database: HadithDatabase) =
        withContext(Dispatchers.IO) {
            val collectionId = HadithHelper.FORTY_COLLECTION_ID
            val (_, rawBytes) = checkNotNull(
                context.assets.readCorpusAssetBytes("prebuilt-hadiths/$collectionId/corpus")
            ) { "Bundled Forty Hadith collection is missing" }
            val payload = requireNotNull(parseCorpusAsset(rawBytes).toImportPayloadOrNull())

            database.withWriteTransaction {
                database.importDao.deleteCollectionData(
                    collectionId,
                    keepBookId = HadithHelper.NAWAWI_FORTY_BOOK_ID,
                )
                database.importDao.insertCollectionTranslations(payload.collectionTranslations)
            }
            AppPreferences.setAssetHadithsImportedVersion(HadithHelper.PREBUILT_HADITHS_VERSION)
        }

    suspend fun populateTurkishCatalog(context: Context, database: HadithDatabase) =
        withContext(Dispatchers.IO) {
            val (_, rawBytes) = checkNotNull(context.assets.readCorpusAssetBytes("catalog/tr")) {
                "Bundled Turkish catalog is missing"
            }
            val bundle = parseCorpusAsset(rawBytes)
            check(bundle.corpusId == "tr" && bundle.contentVersion == TURKISH_CATALOG_VERSION) {
                "Unexpected bundled Turkish catalog version"
            }
            val catalog = requireNotNull(bundle.toImportPayloadOrNull())

            database.withWriteTransaction {
                // Fill empty slots without replacing titles from a newer downloaded package.
                val dao = database.importDao
                val (fortyTitles, otherTitles) = catalog.collectionTranslations.partition {
                    it.collectionId == HadithHelper.FORTY_COLLECTION_ID
                }
                dao.insertCollectionTranslations(fortyTitles)
                dao.insertMissingCollectionTranslations(otherTitles)
                dao.insertMissingBookTranslations(catalog.bookTranslations)
                catalog.chapterTranslations.chunked(500).forEach { chapters ->
                    dao.insertMissingChapterTranslations(chapters)
                }
            }

            AppPreferences.setTurkishCatalogVersion(TURKISH_CATALOG_VERSION)
        }

    suspend fun populateHadithDataFromAssets(
        context: Context,
        database: HadithDatabase,
        onProgress: ((Int) -> Unit)? = null,
    ) {
        val startTime = System.currentTimeMillis()
        Logger.d("Hadith v2 corpus import started")

        var importedAny = false
        val assets = context.applicationContext.assets
        val collections = HadithHelper.INCLUDED_COLLECTIONS.toList()
        val totalCollections = collections.size.coerceAtLeast(1)

        onProgress?.invoke(0)
        AppPreferences.setTurkishCatalogVersion(0)

        // Collections are processed sequentially so only one corpus lives in memory at a time,
        // preventing OOM on low-RAM devices. All DB writes are committed in a single write
        // transaction so the overall import remains fast (one fsync instead of N).
        withContext(Dispatchers.IO) {
            database.withWriteTransaction {
                collections.forEachIndexed { index, collectionId ->
                    val (assetPath, rawBytes) = assets.readCorpusAssetBytes("prebuilt-hadiths/$collectionId/corpus") ?: run {
                        Logger.d("DatabaseHelperV2: no corpus asset under prebuilt-hadiths/$collectionId")
                        onProgress?.invoke(((index + 1) * 100 / totalCollections).coerceIn(0, 100))
                        return@forEachIndexed
                    }

                    val bundle = try {
                        parseCorpusAsset(rawBytes)
                    } catch (e: Exception) {
                        Logger.d("DatabaseHelperV2: invalid protobuf for $assetPath: ${e.message}")
                        onProgress?.invoke(((index + 1) * 100 / totalCollections).coerceIn(0, 100))
                        return@forEachIndexed
                    }

                    if (bundle.corpusId.isNotBlank() && bundle.corpusId != collectionId) {
                        Logger.d(
                            "DatabaseHelperV2: corpus_id mismatch for $assetPath (folder=$collectionId, bundle=${bundle.corpusId})"
                        )
                    }

                    val payload = bundle.toImportPayloadOrNull() ?: run {
                        onProgress?.invoke(((index + 1) * 100 / totalCollections).coerceIn(0, 100))
                        return@forEachIndexed
                    }

                    database.importDao.deleteCollectionData(collectionId)
                    database.insertCorpusImportPayload(payload)
                    importedAny = true
                    onProgress?.invoke(((index + 1) * 100 / totalCollections).coerceIn(0, 100))
                }
            }
        }

        if (importedAny) {
            AppPreferences.setAssetHadithsImportedVersion(HadithHelper.PREBUILT_HADITHS_VERSION)
            Logger.d("Hadith v2 corpus import finished in ${System.currentTimeMillis() - startTime} ms")
        } else {
            Logger.d("Hadith v2 corpus import skipped (no corpus assets loaded)")
        }

        onProgress?.invoke(100)
    }

    suspend fun cleanupLegacyHadithData(legacy: HadithDatabaseLegacy) {
        for (id in getLegacyIncludedCollectionIds()) {
            legacy.hadithDao.deleteCollection(id)
        }
        Logger.d("DatabaseHelper: legacy hadith collections deleted")
    }
}

fun getLegacyIncludedCollectionIds(): List<Int> {
    /**
     * There were 6 legacy collections with integer Ids.
     * Mapped in order:
     * bukhari, muslim, nasai, abudawud, tirmidhi, ibnmajah
     */
    return (1..6).toList()
}
