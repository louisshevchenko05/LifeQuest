package com.example.lifequest.data.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "quest_history",
    indices = [
        Index(value = ["questId"]),
        Index(value = ["completedAt"])
    ]
)
data class QuestHistoryEntity(

    @PrimaryKey
    val id: String,

    val questId: String,

    val title: String,

    val description: String,

    val category: String,

    val difficulty: String,

    val type: String,

    val completedAt: Long,

    val xpEarned: Int,

    val goldEarned: Int,

    val attributeEarned: Int,

    val classBonus: Int
)