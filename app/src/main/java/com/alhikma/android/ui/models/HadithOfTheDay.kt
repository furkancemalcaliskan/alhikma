package com.alhikma.android.ui.models

import com.alhikma.android.db.relations.HadithWithContents

data class HadithOfTheDay(
    val hwc: HadithWithContents,
    var collectionName: String,
)
