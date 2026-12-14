package com.alhikma.android.db.entities.hadith

import androidx.room3.Embedded
import androidx.room3.Relation
import com.alhikma.android.db.contracts.ChapterContract
import com.alhikma.android.db.contracts.ChapterInfoContract
import com.alhikma.android.db.entities.hadith.entities.HChapter
import com.alhikma.android.db.entities.hadith.entities.HChapterInfo

@Deprecated("v2")
data class HadithChapter(
    @Embedded val chapter: HChapter,
    @Relation(
        parentColumns = [ChapterContract.Columns.ID],
        entityColumns = [ChapterInfoContract.Columns.CHAPTER_ID],
    )
    val info: HChapterInfo
)
