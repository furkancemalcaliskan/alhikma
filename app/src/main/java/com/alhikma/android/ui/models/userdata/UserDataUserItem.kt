package com.alhikma.android.ui.models.userdata

import androidx.compose.ui.text.AnnotatedString
import com.alhikma.android.db.entities.userdata.v2.ReadHistory
import com.alhikma.android.db.entities.userdata.v2.UserBookmark
import com.alhikma.android.db.entities.userdata.v2.UserCollectionItem
import com.alhikma.android.db.relations.HadithWithContents

data class UserDataUserItem(
    val hwc: HadithWithContents?,
    val numbering: AnnotatedString,
    val bookTitle: String,
    val langCode: String,
    val translationText: AnnotatedString?,
) {
    override fun toString(): String {
        return "numbering=${numbering}, bookTitle=${bookTitle}"
    }
}

data class ReadHistoryNormalized(
    val item: ReadHistory,
    val ui: UserDataUserItem,
)

data class UserCollectionItemNormalized(
    val item: UserCollectionItem,
    val ui: UserDataUserItem,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is UserCollectionItemNormalized) return false
        return item.hadithId == other.item.hadithId
    }

    override fun hashCode(): Int = item.hadithId.hashCode()
}

data class UserBookmarkNormalized(
    val item: UserBookmark,
    val ui: UserDataUserItem,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is UserBookmarkNormalized) return false
        return item.hadithId == other.item.hadithId
    }

    override fun hashCode(): Int = item.hadithId.hashCode()
}
