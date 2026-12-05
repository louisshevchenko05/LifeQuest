package com.example.lifequest.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface AchievementDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun unlockAchievement(
        achievement: AchievementEntity
    )

    @Query("SELECT * FROM achievements")
    suspend fun getAllUnlocked():
            List<AchievementEntity>

    @Query("SELECT COUNT(*) FROM achievements")
    suspend fun getUnlockedCount(): Int

    @Query("""
        SELECT COUNT(DISTINCT h.questId)
        FROM quest_history h
        INNER JOIN roulette_acceptances r
        ON h.questId = r.questId
    """)
    suspend fun getCompletedRouletteCount(): Int
}