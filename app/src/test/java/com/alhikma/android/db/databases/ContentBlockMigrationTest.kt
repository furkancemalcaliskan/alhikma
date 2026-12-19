package com.alhikma.android.db.databases

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ContentBlockMigrationTest {
    @Test
    fun removesObsoleteBlocksAndPreservesSharedReferenceMarkup() {
        val source = """[{"type":"translation_source","text":"old attribution"},{"type":"translation","text":"<ref id='bukhari_urn_100020'>Hadith</ref> <qref chapter='2' verses='255'>Verse</qref>"},{"type":"note","text":"Note"},{"type":"translation_draft"}]"""
        val expected = """[{"type":"matn","text":"<ref id='bukhari_urn_100020'>Hadith</ref> <qref chapter='2' verses='255'>Verse</qref>"},{"type":"note","text":"Note"}]"""

        assertEquals(expected, normalizeStoredContentBlocks(source))
        assertNull(normalizeStoredContentBlocks(expected))
    }

    @Test
    fun preservesMalformedRowsAndOrdinaryText() {
        assertNull(normalizeStoredContentBlocks("not valid JSON"))
        assertNull(normalizeStoredContentBlocks("""[{"type":"matn","text":"translation_source"}]"""))
    }
}
