package com.alhikma.android.db.entities.userdata

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import com.alhikma.android.db.contracts.userdata.ReadHistoryContract
import com.alhikma.android.db.contracts.userdata.ReadHistoryContract.Columns
import java.util.Date

@Entity(
    tableName = ReadHistoryContract.TABLE_NAME,
    primaryKeys = [
        Columns.HADITH_COLLECTION_ID,
        Columns.HADITH_BOOK_ID,
        Columns.HADITH_NUMBER,
    ]
)
@Deprecated("")
data class ReadHistoryLegacy(
    @ColumnInfo(name = Columns.HADITH_COLLECTION_ID) val hadithCollectionId: Int,
    @ColumnInfo(name = Columns.HADITH_BOOK_ID) val hadithBookId: Int,
    @ColumnInfo(name = Columns.HADITH_NUMBER) val hadithNumber: String,
    @ColumnInfo(name = Columns.CREATED_AT) val createdAt: Date = Date(),
) {
    fun key(): String {
        return "$hadithCollectionId-$hadithBookId-$hadithNumber"
    }
}
