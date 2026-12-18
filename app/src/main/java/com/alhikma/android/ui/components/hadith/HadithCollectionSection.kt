package com.alhikma.android.ui.components.hadith

import androidx.annotation.StringRes
import com.alhikma.android.R
import com.alhikma.android.helpers.HadithHelper

internal data class CollectionCardInfo(
    val id: String,
    @StringRes val compiler: Int,
)

internal enum class HadithCollectionSection(
    @StringRes val label: Int,
    val collections: List<CollectionCardInfo>,
) {
    TWO_SAHIHS(
        label = R.string.hadith_tab_two_sahihs,
        collections = listOf(
            CollectionCardInfo("bukhari", R.string.collection_compiler_bukhari),
            CollectionCardInfo("muslim", R.string.collection_compiler_muslim),
        ),
    ),
    SUNAN_AND_MUWATTA(
        label = R.string.hadith_tab_sunan_muwatta,
        collections = listOf(
            CollectionCardInfo("nasai", R.string.collection_compiler_nasai),
            CollectionCardInfo("abudawud", R.string.collection_compiler_abudawud),
            CollectionCardInfo("tirmidhi", R.string.collection_compiler_tirmidhi),
            CollectionCardInfo("ibnmajah", R.string.collection_compiler_ibnmajah),
            CollectionCardInfo("malik", R.string.collection_compiler_malik),
        ),
    ),
    SELECTIONS(
        label = R.string.hadith_tab_selections,
        collections = listOf(
            CollectionCardInfo(HadithHelper.FORTY_COLLECTION_ID, R.string.collection_compiler_nawawi),
            CollectionCardInfo("riyadussalihin", R.string.collection_compiler_nawawi),
        ),
    ),
}
