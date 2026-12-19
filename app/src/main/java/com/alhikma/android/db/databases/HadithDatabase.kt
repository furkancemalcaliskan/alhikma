package com.alhikma.android.db.databases

import androidx.room3.DaoReturnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.TypeConverters
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter
import com.alhikma.android.db.converters.HadithDbConverters
import com.alhikma.android.db.dao.HadithDao
import com.alhikma.android.db.dao.HadithImportDao
import com.alhikma.android.db.dao.HadithSearchDao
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

@Database(
    entities = [
        CollectionEntity::class,
        CollectionTranslationEntity::class,
        BookEntity::class,
        BookTranslationEntity::class,
        ChapterEntity::class,
        ChapterTranslationEntity::class,
        HadithEntity::class,
        HadithContentEntity::class,
        HadithReferenceEntity::class,
        HadithRelatedEntity::class,
        HadithGradeEntity::class,
        HadithNarratorEntity::class,
    ],
    version = 2,
)
@TypeConverters(HadithDbConverters::class)
@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)
abstract class HadithDatabase : RoomDatabase() {
    abstract val hadithDao: HadithDao
    abstract val searchDao: HadithSearchDao
    abstract val importDao: HadithImportDao
}
