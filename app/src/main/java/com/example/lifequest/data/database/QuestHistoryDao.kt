package com.example.lifequest.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface QuestHistoryDao {

    @Insert
    suspend fun insertHistory(
        history: QuestHistoryEntity
    )

    @Query("""
        SELECT * FROM quest_history
        ORDER BY completedAt DESC
    """)
    suspend fun getAllHistory():
            List<QuestHistoryEntity>

    @Query("""
        SELECT * FROM quest_history
        WHERE questId = :questId
        ORDER BY completedAt DESC
    """)
    suspend fun getQuestHistory(
        questId: String
    ): List<QuestHistoryEntity>

    @Query("""
        SELECT COUNT(*) FROM quest_history
    """)
    suspend fun getCompletionCount(): Int

    @Query("""
        SELECT * FROM quest_history
        WHERE completedAt >= :startTime
        AND completedAt < :endTime
        ORDER BY completedAt DESC
    """)
    suspend fun getHistoryBetween(
        startTime: Long,
        endTime: Long
    ): List<QuestHistoryEntity>
}