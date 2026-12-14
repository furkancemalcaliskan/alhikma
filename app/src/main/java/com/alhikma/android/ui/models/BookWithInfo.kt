package com.alhikma.android.ui.models

import com.alhikma.android.db.entities.hadith.entities.HBook
import com.alhikma.android.db.entities.hadith.entities.HBookInfo

@Deprecated("v2")
data class BookWithInfo(
    val book: HBook,
    val info: HBookInfo?,
)
