package com.alhikma.android.ui.models

import androidx.compose.ui.text.AnnotatedString
import com.alhikma.android.db.interfaces.HadithMethods
import com.alhikma.android.db.relations.ChapterWithTranslation
import com.alhikma.android.db.relations.HadithWithContents
import com.alhikma.android.helpers.HadithGradeText

data class HadithChapterUi(
    val chapter: ChapterWithTranslation,
    val titles: List<AnnotatedString>,
    val intros: List<AnnotatedString>,
)

sealed class ReaderLayoutItem {
    abstract val key: String

    data class HadithUI(
        val hwc: HadithWithContents,
        val chapterUi: HadithChapterUi?,
        // based on user preferences
        val parsedArabicText: AnnotatedString?,
        val parsedTranslationText: AnnotatedString?,
        val hasNarratorsChain: Boolean,
        val visibleNumbering: AnnotatedString,
        val gradeText: HadithGradeText?,
        val showDivider: Boolean = true,
        override val key: String,
    ) : ReaderLayoutItem(), HadithMethods by hwc
}
