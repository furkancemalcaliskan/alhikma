package com.alhikma.android.db.databases

import androidx.room3.AutoMigration
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.TypeConverters
import com.alhikma.android.db.converters.UserDbConverters
import com.alhikma.android.db.dao.UserDataDao
import com.alhikma.android.db.entities.userdata.v2.ReadHistory
import com.alhikma.android.db.entities.userdata.v2.UserBookmark
import com.alhikma.android.db.entities.userdata.v2.UserCollection
import com.alhikma.android.db.entities.userdata.v2.UserCollectionItem

@Database(
    entities = [
        UserCollection::class,
        UserCollectionItem::class,
        UserBookmark::class,
        ReadHistory::class,
    ],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
@TypeConverters(UserDbConverters::class)
abstract class UserDatabase : RoomDatabase() {
    abstract val dao: UserDataDao
}
