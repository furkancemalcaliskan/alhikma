package com.alhikma.android.db.databases

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.alhikma.android.db.dao.HadithDaoLegacy
import com.alhikma.android.db.entities.hadith.entities.HBook
import com.alhikma.android.db.entities.hadith.entities.HBookInfo
import com.alhikma.android.db.entities.hadith.entities.HChapter
import com.alhikma.android.db.entities.hadith.entities.HChapterInfo
import com.alhikma.android.db.entities.hadith.entities.HCollection
import com.alhikma.android.db.entities.hadith.entities.HCollectionInfo
import com.alhikma.android.db.entities.hadith.entities.Hadith
import com.alhikma.android.db.entities.hadith.entities.HadithTranslation

@Database(
    entities = [
        HCollection::class,
        HCollectionInfo::class,
        HBook::class,
        HBookInfo::class,
        HChapter::class,
        HChapterInfo::class,
        Hadith::class,
        HadithTranslation::class,
    ],
    version = 1,
)
@Deprecated("")
abstract class HadithDatabaseLegacy : RoomDatabase() {
    abstract val hadithDao: HadithDaoLegacy
}
