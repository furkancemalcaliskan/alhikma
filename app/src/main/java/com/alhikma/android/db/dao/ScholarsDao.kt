package com.alhikma.android.db.dao

import androidx.paging.PagingSource
import androidx.room3.Dao
import androidx.room3.Query
import com.alhikma.android.db.entities.scholars.Scholar
import com.alhikma.android.db.relations.NarratorDisplay

@Dao
interface ScholarsDao {
    @Query(
        """
        SELECT scholar.id, COALESCE(
            (
                SELECT name.display_name
                FROM scholar_names AS name
                WHERE name.scholar_id = scholar.id AND name.language_tag IN (:languageTags)
                ORDER BY LENGTH(name.language_tag) DESC
                LIMIT 1
            ),
            scholar.short_name
        ) AS displayName, scholar.arabic, scholar.rank
        FROM scholars AS scholar
        WHERE scholar.id IN (:ids)
        """,
    )
    suspend fun getNarratorDisplays(
        ids: List<Int>,
        languageTags: List<String>,
    ): List<NarratorDisplay>

    @Query("SELECT * from scholars WHERE id = :id")
    suspend fun getScholarById(id: Int): Scholar?

    @Query("SELECT * from scholars WHERE id IN (:ids) ORDER BY rank ASC")
    suspend fun getScholarsByIds(ids: List<Int>): List<Scholar>


    // search books in collectionIds
    @Query(
        """
            SELECT 
                *
            FROM scholars
            WHERE 
                short_name LIKE '%' || :query || '%'
                OR full_name LIKE '%' || :query || '%'
                OR kunya LIKE '%' || :query || '%'
                OR city LIKE '%' || :query || '%'
                OR birth_place LIKE '%' || :query || '%'
        """
    )
    fun searchScholars(query: String): PagingSource<Int, Scholar>
}
