package com.alhikma.android.db.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import com.alhikma.android.db.entities.v2.BookEntity
import com.alhikma.android.db.entities.v2.BookTranslationEntity
import com.alhikma.android.db.entities.v2.ChapterEntity
import com.alhikma.android.db.entities.v2.ChapterTranslationEntity
import com.alhikma.android.db.entities.v2.CollectionEntity
import com.alhikma.android.db.entities.v2.CollectionTranslationEntity
import com.alhikma.android.db.entities.v2.HadithContentEntity
import com.alhikma.android.db.entities.v2.HadithEntity
import com.alhikma.android.db.entities.v2.HadithGradeEntity
import com.alhikma.android.db.entities.v2.HadithNarratorEntity
import com.alhikma.android.db.entities.v2.HadithReferenceEntity
import com.alhikma.android.db.entities.v2.HadithRelatedEntity


private const val HADITHS_TO_DELETE =
    "SELECT id FROM hadiths WHERE collection_id = :collectionId AND (:keepBookId IS NULL OR book_id != :keepBookId)"
private const val CHAPTERS_TO_DELETE =
    "SELECT id FROM chapters WHERE collection_id = :collectionId AND (:keepBookId IS NULL OR book_id != :keepBookId)"
private const val BOOKS_TO_DELETE =
    "SELECT id FROM books WHERE collection_id = :collectionId AND (:keepBookId IS NULL OR id != :keepBookId)"

@Dao
interface HadithImportDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollections(entities: List<CollectionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollectionTranslations(entities: List<CollectionTranslationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(entities: List<BookEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookTranslations(entities: List<BookTranslationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(entities: List<ChapterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapterTranslations(entities: List<ChapterTranslationEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissingCollectionTranslations(entities: List<CollectionTranslationEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissingBookTranslations(entities: List<BookTranslationEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissingChapterTranslations(entities: List<ChapterTranslationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHadiths(entities: List<HadithEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHadithContents(entities: List<HadithContentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHadithReferences(entities: List<HadithReferenceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHadithRelated(entities: List<HadithRelatedEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHadithGrades(entities: List<HadithGradeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHadithNarrators(entities: List<HadithNarratorEntity>)

    @Query(
        """
        DELETE FROM hadith_related
        WHERE hadith_id IN ($HADITHS_TO_DELETE)
            OR related_hadith_id IN ($HADITHS_TO_DELETE)
        """
    )
    suspend fun deleteHadithRelatedForCollection(collectionId: String, keepBookId: String?)

    @Query(
        """
        DELETE FROM hadith_contents
        WHERE hadith_id IN ($HADITHS_TO_DELETE)
        """
    )
    suspend fun deleteHadithContentsForCollection(collectionId: String, keepBookId: String?)

    @Query(
        """
        DELETE FROM hadith_references
        WHERE hadith_id IN ($HADITHS_TO_DELETE)
        """
    )
    suspend fun deleteHadithReferencesForCollection(collectionId: String, keepBookId: String?)

    @Query(
        """
        DELETE FROM hadith_grades
        WHERE hadith_id IN ($HADITHS_TO_DELETE)
        """
    )
    suspend fun deleteHadithGradesForCollection(collectionId: String, keepBookId: String?)

    @Query(
        """
        DELETE FROM hadith_narrators
        WHERE hadith_id IN ($HADITHS_TO_DELETE)
        """
    )
    suspend fun deleteHadithNarratorsForCollection(collectionId: String, keepBookId: String?)

    @Query("DELETE FROM hadiths WHERE collection_id = :collectionId AND (:keepBookId IS NULL OR book_id != :keepBookId)")
    suspend fun deleteHadithsForCollection(collectionId: String, keepBookId: String?)

    @Query(
        """
        DELETE FROM chapter_translations
        WHERE chapter_id IN ($CHAPTERS_TO_DELETE)
        """
    )
    suspend fun deleteChapterTranslationsForCollection(collectionId: String, keepBookId: String?)

    @Query("DELETE FROM chapters WHERE collection_id = :collectionId AND (:keepBookId IS NULL OR book_id != :keepBookId)")
    suspend fun deleteChaptersForCollection(collectionId: String, keepBookId: String?)

    @Query(
        """
        DELETE FROM book_translations
        WHERE book_id IN ($BOOKS_TO_DELETE)
        """
    )
    suspend fun deleteBookTranslationsForCollection(collectionId: String, keepBookId: String?)

    @Query("DELETE FROM books WHERE collection_id = :collectionId AND (:keepBookId IS NULL OR id != :keepBookId)")
    suspend fun deleteBooksForCollection(collectionId: String, keepBookId: String?)

    @Query("DELETE FROM collection_translations WHERE collection_id = :collectionId")
    suspend fun deleteCollectionTranslations(collectionId: String)

    @Query("DELETE FROM collections WHERE id = :collectionId")
    suspend fun deleteCollection(collectionId: String)

    @Query("SELECT DISTINCT lang FROM hadith_contents WHERE lang IN (:langCodes)")
    suspend fun getDownloadedTranslations(langCodes: List<String>): List<String>

    @Query("DELETE FROM hadith_contents WHERE lang = :lang")
    suspend fun deleteHadithContentsForLang(lang: String)

    @Query("DELETE FROM hadith_grades WHERE lang = :lang")
    suspend fun deleteHadithGradesForLang(lang: String)

    @Query("DELETE FROM chapter_translations WHERE lang = :lang")
    suspend fun deleteChapterTranslationsForLang(lang: String)

    @Query("DELETE FROM book_translations WHERE lang = :lang")
    suspend fun deleteBookTranslationsForLang(lang: String)

    @Query("DELETE FROM collection_translations WHERE lang = :lang")
    suspend fun deleteCollectionTranslationsForLang(lang: String)

    @Transaction
    suspend fun deleteTranslationData(lang: String, keepTitles: Boolean = false) {
        deleteHadithContentsForLang(lang)
        deleteHadithGradesForLang(lang)
        if (!keepTitles) {
            deleteChapterTranslationsForLang(lang)
            deleteBookTranslationsForLang(lang)
            deleteCollectionTranslationsForLang(lang)
        }
    }

    @Transaction
    suspend fun deleteCollectionData(collectionId: String, keepBookId: String? = null) {
        deleteHadithRelatedForCollection(collectionId, keepBookId)
        deleteHadithContentsForCollection(collectionId, keepBookId)
        deleteHadithReferencesForCollection(collectionId, keepBookId)
        deleteHadithGradesForCollection(collectionId, keepBookId)
        deleteHadithNarratorsForCollection(collectionId, keepBookId)
        deleteHadithsForCollection(collectionId, keepBookId)
        deleteChapterTranslationsForCollection(collectionId, keepBookId)
        deleteChaptersForCollection(collectionId, keepBookId)
        deleteBookTranslationsForCollection(collectionId, keepBookId)
        deleteBooksForCollection(collectionId, keepBookId)
        if (keepBookId == null) {
            deleteCollectionTranslations(collectionId)
            deleteCollection(collectionId)
        }
    }
}
