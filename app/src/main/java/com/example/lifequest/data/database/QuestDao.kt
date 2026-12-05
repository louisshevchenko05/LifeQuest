package com.example.lifequest.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface QuestDao {

    @Query("SELECT * FROM quests")
    suspend fun getAllQuests(): List<QuestEntity>

    @Query("SELECT * FROM quests WHERE id = :questId")
    suspend fun getQuest(questId: String): QuestEntity?

    @Query("""
        SELECT * FROM quests
        WHERE deadline = :today
        OR (deadline IS NULL AND type = 'DAILY')
    """)
    suspend fun getTodayQuests(
        today: String
    ): List<QuestEntity>

    @Insert
    suspend fun insertQuest(quest: QuestEntity)

    @Update
    suspend fun updateQuest(quest: QuestEntity)

    @Query("DELETE FROM quests WHERE id = :questId")
    suspend fun deleteQuest(questId: String)
}