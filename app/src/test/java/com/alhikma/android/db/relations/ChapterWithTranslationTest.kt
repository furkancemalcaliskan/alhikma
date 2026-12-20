package com.alhikma.android.db.relations

import com.alhikma.android.db.entities.v2.ChapterEntity
import com.alhikma.android.db.entities.v2.ChapterTranslationEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChapterWithTranslationTest {
    @Test
    fun omitsBlankAndGenericTitles() {
        val chapter = chapterWithTitles(
            "ar" to "بَابٌ\u200F.",
            "en" to "<b>Chapter:</b>",
            "bn" to "বাব",
            "fr" to "CHAPITRE",
            "tr" to "Bâb",
            "ur" to "باب",
        )

        listOf("ar", "en", "bn", "fr", "tr", "ur").forEach { lang ->
            assertNull(chapter.getTitle(lang))
        }
        assertNull(chapterWithTitles("ar" to "باب ‏)‏ ‏)‏").getTitle("ar"))
        assertNull(chapterWithTitles("ur" to "یہ ترجمۃ ال سے خالی ہے۔").getTitle("ur"))
        assertNull(chapterWithTitles("en" to "  ").getTitle("en"))
        assertNull(chapterWithTitles().getTitle("en"))
    }

    @Test
    fun preservesRealTitlesInTheirOriginalFormat() {
        val ar = "باب كيف كان بدء الوحي"
        val en = "<b>Chapter: The Beginning of Revelation</b>"
        val chapter = chapterWithTitles("ar" to ar, "en" to en)

        assertEquals(ar, chapter.getTitle("ar"))
        assertEquals(en, chapter.getTitle("en"))
        assertNull(chapter.getTitle("tr"))
    }

    private fun chapterWithTitles(vararg titles: Pair<String, String>): ChapterWithTranslation {
        val chapter = ChapterEntity("chapter", "collection", "book", "1")
        val translations = titles.map { (lang, title) ->
            ChapterTranslationEntity(chapter.id, lang, title, intro = null)
        }
        return ChapterWithTranslation(chapter, translations)
    }
}
