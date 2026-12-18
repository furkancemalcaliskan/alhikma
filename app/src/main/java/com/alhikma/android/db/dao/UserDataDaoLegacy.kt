package com.alhikma.android.db.dao

import androidx.room3.Dao
import androidx.room3.Query
import com.alhikma.android.db.entities.userdata.ReadHistoryLegacy
import com.alhikma.android.db.entities.userdata.UserBookmarkLegacy
import com.alhikma.android.db.entities.userdata.UserCollectionLegacy
import com.alhikma.android.db.entities.userdata.UserCollectionItemLegacy

@Deprecated("")
@Dao
interface UserDataDaoLegacy {
    @Query("SELECT * FROM read_history")
    suspend fun getAllReadHistory(): List<ReadHistoryLegacy>

    @Query("SELECT * FROM user_bookmark")
    suspend fun getAllUserBookmarks(): List<UserBookmarkLegacy>

    @Query("SELECT * FROM user_collection")
    suspend fun getAllUserCollections(): List<UserCollectionLegacy>

    @Query("SELECT * FROM user_collection_item")
    suspend fun getAllUserCollectionItems(): List<UserCollectionItemLegacy>

}
