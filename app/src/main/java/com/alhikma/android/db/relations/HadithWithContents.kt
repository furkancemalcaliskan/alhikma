package com.alhikma.android.db.relations

import androidx.room3.Embedded
import androidx.room3.Relation
import com.alhikma.android.db.entities.v2.HadithContentEntity
import com.alhikma.android.db.entities.v2.HadithEntity
import com.alhikma.android.db.entities.v2.HadithGradeEntity
import com.alhikma.android.db.interfaces.HadithMethods

data class HadithWithContents(
    @Embedded
    val hadith: HadithEntity,
    @Relation(
        entity = HadithContentEntity::class,
        parentColumns = ["id"],
        entityColumns = ["hadith_id"],
    )
    val contents: List<HadithContentEntity>,
    @Relation(
        entity = HadithGradeEntity::class,
        parentColumns = ["id"],
        entityColumns = ["hadith_id"],
    )
    val grades: List<HadithGradeEntity>,
) : HadithMethods {
    override val collectionId get() = hadith.collectionId
    override val bookId get() = hadith.bookId
    override val hadithId get() = hadith.id
}
