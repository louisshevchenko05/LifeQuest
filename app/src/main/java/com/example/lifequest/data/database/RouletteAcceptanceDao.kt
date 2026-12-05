package com.example.lifequest.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface RouletteAcceptanceDao {

    @Query("""
        SELECT activityKey
        FROM roulette_acceptances
        WHERE date = :date
    """)
    suspend fun getAcceptedKeys(
        date: String
    ): List<String>

    @Insert
    suspend fun insertAcceptance(
        acceptance: RouletteAcceptanceEntity
    )

    @Query("""
    SELECT DISTINCT questId
    FROM roulette_acceptances
""")
    suspend fun getAcceptedQuestIds(): List<String>
}