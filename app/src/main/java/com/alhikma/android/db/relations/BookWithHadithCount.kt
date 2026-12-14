package com.alhikma.android.db.relations

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import com.alhikma.android.db.entities.v2.BookEntity

data class BookWithHadithCount(
    @Embedded
    val book: BookEntity,
    @ColumnInfo(name = "hadith_count")
    val hadithCount: Int? = null,
)
