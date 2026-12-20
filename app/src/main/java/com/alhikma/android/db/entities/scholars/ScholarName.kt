package com.alhikma.android.db.entities.scholars

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey

@Entity(
    tableName = "scholar_names",
    primaryKeys = ["scholar_id", "language_tag"],
    foreignKeys = [
        ForeignKey(
            entity = Scholar::class,
            parentColumns = ["id"],
            childColumns = ["scholar_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class ScholarName(
    @ColumnInfo(name = "scholar_id") val scholarId: Int,
    @ColumnInfo(name = "language_tag", collate = ColumnInfo.NOCASE) val languageTag: String,
    @ColumnInfo(name = "display_name") val displayName: String,
)
