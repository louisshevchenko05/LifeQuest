package com.example.lifequest.data.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "boss_battles",
    indices = [
        Index(value = ["bossId"])
    ]
)
data class BossBattleEntity(

    @PrimaryKey
    val id: String,

    val bossId: String,

    val victory: Boolean,

    val turns: Int,

    val completedAt: Long,

    val xpEarned: Int,

    val goldEarned: Int
)