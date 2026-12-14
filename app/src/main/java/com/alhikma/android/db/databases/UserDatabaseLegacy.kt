package com.alhikma.android.db.databases

import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.TypeConverters
import com.alhikma.android.db.dao.UserDataDaoLegacy
import com.alhikma.android.db.entities.userdata.ReadHistoryLegacy
import com.alhikma.android.db.entities.userdata.UserBookmarkLegacy
import com.alhikma.android.db.entities.userdata.UserCollectionLegacy
import com.alhikma.android.db.entities.userdata.UserCollectionItemLegacy
import com.alhikma.android.db.converters.UserDbConverters

@Deprecated("v2")
@Database(
    entities = [
        UserCollectionLegacy::class,
        UserCollectionItemLegacy::class,
        UserBookmarkLegacy::class,
        ReadHistoryLegacy::class,
    ],
    version = 1,
)
@TypeConverters(UserDbConverters::class)
abstract class UserDatabaseLegacy : RoomDatabase() {
    abstract val dao: UserDataDaoLegacy
}
