package com.alhikma.android.db.relations

import androidx.room3.Embedded
import androidx.room3.Relation
import com.alhikma.android.db.entities.v2.ChapterEntity
import com.alhikma.android.db.entities.v2.ChapterTranslationEntity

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
        val title = getTranslation(langCode)?.title ?: return null
        val plain = title.replace(titleMarkup, "").replace(titleFormatting, "").trim()
        return title.takeIf { plain.any(Char::isLetterOrDigit) && !chapterPlaceholder.matches(plain) }
    }

    fun getIntro(langCode: String): String? {
        return getTranslation(langCode)?.intro?.takeIf { it.isNotBlank() }
    }
}

private val titleMarkup = Regex("<[^>]*>")
private val titleFormatting = Regex("[\\p{Cf}\\u0640\\u064B-\\u065F\\u0670]")
private val chapterPlaceholder = Regex(
    "(?:chapter|chaper|chapitre|bâb|bab|bölüm|باب|الباب|বাব|অধ্যায়|" +
        "یہ\\s+ترجمۃ\\s+ال(?:باب)?\\s+سے\\s+خالی\\s+ہے)[\\s\\p{P}]*",
    RegexOption.IGNORE_CASE,
)
