package com.alhikma.android.db.relations

import androidx.room3.Embedded
import androidx.room3.Ignore
import androidx.room3.Relation
import com.alhikma.android.db.entities.v2.CollectionEntity
import com.alhikma.android.db.entities.v2.CollectionTranslationEntity
import com.alhikma.android.ui.utils.reader.TranslationUtils.metadataDisplayLangCode

data class CollectionWithTranslation(
    @Embedded
    val collection: CollectionEntity,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["collection_id"],
    )
    val translations: List<CollectionTranslationEntity>,
) {
    @Ignore
    var isDownloaded = true

    fun getTranslation(langCode: String): CollectionTranslationEntity? {
        return translations.firstOrNull { it.lang == langCode }
    }


    fun getTitle(langCode: String): String? {
        val displayLang = metadataDisplayLangCode(langCode)
        return getTranslation(displayLang)?.title?.takeIf { it.isNotBlank() }
            ?: getTranslation(langCode)?.title?.takeIf { it.isNotBlank() }
    }

    fun getTitlePair(langCode: String): String {
        val translatedTitle = getTitle(langCode) ?: return ""
        val arTitle = getTitle("ar")

        return if (arTitle != null) "$translatedTitle ($arTitle)" else translatedTitle
    }

    fun getIntro(langCode: String): String? {
        return getTranslation(langCode)?.intro?.takeIf { it.isNotEmpty() }
    }

    fun getDescription(langCode: String): String? {
        return getTranslation(langCode)?.description?.takeIf { it.isNotEmpty() }
    }
}
