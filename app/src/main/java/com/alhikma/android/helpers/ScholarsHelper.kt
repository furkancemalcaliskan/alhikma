package com.alhikma.android.helpers

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.alhikma.android.R

object ScholarsHelper {
    @Composable
    fun getScholarRankName(rank: Int?): String? {
        return when (rank) {
            0 -> stringResource(R.string.scholar_rank_prophet)
            1 -> stringResource(R.string.scholar_rank_companion)
            2 -> stringResource(R.string.scholar_rank_follower)
            3 -> stringResource(R.string.scholar_rank_successor)
            4 -> stringResource(R.string.scholar_rank_3rd_century)
            5 -> stringResource(R.string.scholar_rank_4th_century)
            6 -> stringResource(R.string.scholar_rank_5th_century)
            else -> null
        }
    }

    @Composable
    fun getScholarRankColor(rank: Int?): Color {
        return when (rank) {
            0 -> MaterialTheme.colorScheme.primary
            1 -> Color.Magenta
            2 -> Color.Cyan
            3 -> Color.Yellow
            else -> Color.Blue
        }
    }

    @Composable
    fun getInterestNames(interests: String?): String {
        val names = ArrayList<String>()
        for (interest in interests.orEmpty().split(",")) {
            val name = when (interest.trim().toIntOrNull()) {
                1 -> R.string.scholar_interest_tafsir
                2 -> R.string.scholar_interest_recitation
                3 -> R.string.scholar_interest_hadith
                4 -> R.string.scholar_interest_narrator
                5 -> R.string.scholar_interest_fiqh
                6 -> R.string.scholar_interest_aqeedah
                7 -> R.string.scholar_interest_history
                8 -> R.string.scholar_interest_seerah
                9 -> R.string.scholar_interest_theology
                10 -> R.string.scholar_interest_medicine
                11 -> R.string.scholar_interest_science
                14 -> R.string.scholar_interest_poetry
                16 -> R.string.scholar_interest_commander
                17 -> R.string.scholar_interest_caliph
                18 -> R.string.scholar_interest_governor
                19 -> R.string.scholar_interest_judge
                20 -> R.string.scholar_interest_reformer
                21 -> R.string.scholar_interest_thinker
                22 -> R.string.scholar_interest_linguistics
                else -> null
            }
            if (name != null) names.add(stringResource(name))
        }
        return names.joinToString(", ")
    }
}
