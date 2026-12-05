package com.example.lifequest.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface BossBattleDao {

    @Insert
    suspend fun insertBattle(
        battle: BossBattleEntity
    )

    @Query("""
        SELECT * FROM boss_battles
        WHERE id = :battleId
    """)
    suspend fun getBattle(
        battleId: String
    ): BossBattleEntity?

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM boss_battles
            WHERE bossId = :bossId
            AND victory = 1
        )
    """)
    suspend fun hasDefeated(
        bossId: String
    ): Boolean

    @Query("""
        SELECT DISTINCT bossId
        FROM boss_battles
        WHERE victory = 1
    """)
    suspend fun getDefeatedBossIds():
            List<String>

    @Query("""
        SELECT * FROM boss_battles
        ORDER BY completedAt DESC
    """)
    suspend fun getAllBattles():
            List<BossBattleEntity>

    @Query("""
        SELECT COUNT(*) FROM boss_battles
        WHERE bossId = :bossId
    """)
    suspend fun getAttemptCount(
        bossId: String
    ): Int
}