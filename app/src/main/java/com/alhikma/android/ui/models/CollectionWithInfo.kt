package com.alhikma.android.ui.models

import com.alhikma.android.db.entities.hadith.entities.HCollection
import com.alhikma.android.db.entities.hadith.entities.HCollectionInfo

@Deprecated("v2")
data class CollectionWithInfo(
    val collection: HCollection,
    val info: HCollectionInfo?,
    var isDownloaded: Boolean? = null,
)
