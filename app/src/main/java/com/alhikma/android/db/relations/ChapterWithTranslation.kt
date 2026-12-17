package com.alhikma.android.db.relations

import androidx.room3.Embedded
import androidx.room3.Relation
import com.alhikma.android.db.entities.v2.ChapterEntity
import com.alhikma.android.db.entities.v2.ChapterTranslationEntity
import com.alhikma.android.ui.utils.reader.TranslationUtils.metadataDisplayLangCode

data class ChapterWithTranslation(
    @Embedded
    val chapter: ChapterEntity,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["chapter_id"],
    )
    val translations: List<ChapterTranslationEntity>,
) {
    fun getTranslation(langCode: String): ChapterTranslationEntity? {
        return translations.firstOrNull { it.lang == langCode }
    }

    fun getTitle(langCode: String): String? {
        val displayLang = metadataDisplayLangCode(langCode)
        return getTranslation(displayLang)?.title?.takeIf { it.isNotBlank() }
            ?: getTranslation(langCode)?.title?.takeIf { it.isNotBlank() }
    }

    fun getIntro(langCode: String): String? {
        return getTranslation(langCode)?.intro?.takeIf { it.isNotEmpty() }
    }
}
