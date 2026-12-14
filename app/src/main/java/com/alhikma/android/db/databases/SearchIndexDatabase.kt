package com.alhikma.android.db.databases

import androidx.room3.DaoReturnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter
import com.alhikma.android.db.dao.SearchIndexDao
import com.alhikma.android.db.entities.search.SearchContentEntity
import com.alhikma.android.db.entities.search.SearchFtsEntity
import com.alhikma.android.db.entities.search.SearchIndexMetaEntity

const val SEARCH_INDEX_DB_VERSION = 1

@Database(
    entities = [
        SearchContentEntity::class,
        SearchFtsEntity::class,
        SearchIndexMetaEntity::class,
    ],
    version = SEARCH_INDEX_DB_VERSION,
    exportSchema = false,
)
@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)
abstract class SearchIndexDatabase : RoomDatabase() {
    abstract val searchIndexDao: SearchIndexDao
}
