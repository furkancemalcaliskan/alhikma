package com.alhikma.android.ui.models

import com.alhikma.android.db.entities.hadith.HadithChapter
import com.alhikma.android.db.entities.hadith.entities.Hadith
import com.alhikma.android.db.entities.hadith.entities.HadithTranslation

@Deprecated("v2")
data class HadithWithTranslation(
    val hadith: Hadith,
    val translation: HadithTranslation?,
    val chapter: HadithChapter? = null,
)
