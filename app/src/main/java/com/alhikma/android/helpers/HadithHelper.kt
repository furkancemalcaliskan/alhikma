package com.alhikma.android.helpers

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.Color
import com.alhikma.android.R
import com.alhikma.android.db.entities.v2.HadithGradeEntity
import com.alhikma.android.db.entities.v2.HadithGradeType
import com.alhikma.android.db.relations.HadithWithContents

data class HadithGradeText(
    val type: HadithGradeType,
    val colors: Pair<Color, Color>,
    val label: String,
    val descriptions: List<String>,
)

object HadithHelper {
    const val PREBUILT_HADITHS_VERSION = 2
    const val FORTY_COLLECTION_ID = "forty"
    const val NAWAWI_FORTY_BOOK_ID = "forty_bnawawi40"

    val INCLUDED_COLLECTIONS: Set<String> = setOf(
        "bukhari",
        "muslim",
        "nasai",
        "abudawud",
        "tirmidhi",
        "ibnmajah",
        "malik",
        "riyadussalihin",
        FORTY_COLLECTION_ID,
    )

    fun isIncludedCollection(id: String): Boolean {
        return INCLUDED_COLLECTIONS.contains(id)
    }

    fun getHadithGradeText(ctx: Context, grade: HadithGradeEntity): HadithGradeText? {
        val gradeType = grade.gradeType

        val (labelRes, descRes) = when (gradeType) {
            HadithGradeType.SAHIH -> R.string.hadith_grade_sahih to R.string.hadith_grade_sahih_desc
            HadithGradeType.SAHIH_MAQTU -> R.string.hadith_grade_sahih_maqtu to R.string.hadith_grade_sahih_maqtu_desc
            HadithGradeType.SAHIH_MARFU -> R.string.hadith_grade_sahih_marfu to R.string.hadith_grade_sahih_marfu_desc
            HadithGradeType.SAHIH_MAUQUF -> R.string.hadith_grade_sahih_mauquf to R.string.hadith_grade_sahih_mauquf_desc
            HadithGradeType.SAHIH_MAUQUF_MARFU -> R.string.hadith_grade_sahih_mauquf_marfu to R.string.hadith_grade_sahih_mauquf_marfu_desc
            HadithGradeType.SAHIH_MUTAWATIR -> R.string.hadith_grade_sahih_mutawatir to R.string.hadith_grade_sahih_mutawatir_desc
            HadithGradeType.HASAN -> R.string.hadith_grade_hasan to R.string.hadith_grade_hasan_desc
            HadithGradeType.HASAN_SAHIH -> R.string.hadith_grade_hasan_sahih to R.string.hadith_grade_hasan_sahih_desc
            HadithGradeType.HASAN_MAQTU -> R.string.hadith_grade_hasan_maqtu to R.string.hadith_grade_hasan_maqtu_desc
            HadithGradeType.HASAN_MAUQUF -> R.string.hadith_grade_hasan_mauquf to R.string.hadith_grade_hasan_mauquf_desc
            HadithGradeType.HASAN_LI_GHAIRIH -> R.string.hadith_grade_hasan_li_ghairih to R.string.hadith_grade_hasan_li_ghairih_desc
            HadithGradeType.DAIF -> R.string.hadith_grade_daif to R.string.hadith_grade_daif_desc
            HadithGradeType.DAIF_JIDDAN -> R.string.hadith_grade_daif_jiddan to R.string.hadith_grade_daif_jiddan_desc
            HadithGradeType.DAIF_MAQTU -> R.string.hadith_grade_daif_maqtu to R.string.hadith_grade_daif_maqtu_desc
            HadithGradeType.DAIF_MAQTU_MUNKAR -> R.string.hadith_grade_daif_maqtu_munkar to R.string.hadith_grade_daif_maqtu_munkar_desc
            HadithGradeType.DAIF_MARFU -> R.string.hadith_grade_daif_marfu to R.string.hadith_grade_daif_marfu_desc
            HadithGradeType.DAIF_MAUQUF -> R.string.hadith_grade_daif_mauquf to R.string.hadith_grade_daif_mauquf_desc
            HadithGradeType.DAIF_MUNKAR -> R.string.hadith_grade_daif_munkar to R.string.hadith_grade_daif_munkar_desc
            HadithGradeType.DAIF_MURSAL -> R.string.hadith_grade_daif_mursal to R.string.hadith_grade_daif_mursal_desc
            HadithGradeType.MAQTU -> R.string.hadith_grade_maqtu to R.string.hadith_grade_maqtu_desc
            HadithGradeType.MAUQUF -> R.string.hadith_grade_mauquf to R.string.hadith_grade_mauquf_desc
            HadithGradeType.MUNKAR -> R.string.hadith_grade_munkar to R.string.hadith_grade_munkar_desc
            HadithGradeType.MAWDU -> R.string.hadith_grade_mawdu to R.string.hadith_grade_mawdu_desc
            HadithGradeType.SHADH -> R.string.hadith_grade_shadh to R.string.hadith_grade_shadh_desc
            HadithGradeType.SHADH_ANHA -> R.string.hadith_grade_shadh_anha to R.string.hadith_grade_shadh_anha_desc
            HadithGradeType.SHADH_MAQTU -> R.string.hadith_grade_shadh_maqtu to R.string.hadith_grade_shadh_maqtu_desc
            HadithGradeType.OTHER -> return null
        }

        val texts = Pair(
            ctx.getString(labelRes),
            ctx.getString(descRes),
        )

        val colors = when {
            gradeType.type.startsWith("sahih") -> Color(76, 175, 80) to Color.White
            gradeType.type.startsWith("hasan") -> Color(157, 145, 43) to Color.Black
            gradeType.type.startsWith("daif") -> Color(244, 67, 54) to Color.White
            else -> Color(158, 11, 0) to Color.White
        }

        return HadithGradeText(
            type = gradeType,
            colors = colors,
            label = ctx.getString(R.string.hadith_grade_label_format, texts.first),
            descriptions = listOf(
                grade.label,
                texts.second,
            ).filter { it.isNotEmpty() },
        )
    }

    fun shareHadith(
        context: Context,
        hwc: HadithWithContents,
        collectionName: String?,
        bookName: String?,
        translationLangCode: String,
    ) {
        val content = hwc.contents.firstOrNull { it.lang == translationLangCode } ?: return

        val textToShare = buildString {
            content.blocks.forEach {
                appendLine(it.text)
                appendLine()
            }

            appendLine("Reference:")
            appendLine("Hadith Number: ${hwc.hadith.number ?: ""}")

            if (!collectionName.isNullOrEmpty()) {
                appendLine(collectionName)
            }

            if (!bookName.isNullOrEmpty()) {
                appendLine("Book: $bookName")
            }
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, textToShare)
        }

        context.startActivity(
            Intent.createChooser(intent, "Share via")
        )
    }
}
