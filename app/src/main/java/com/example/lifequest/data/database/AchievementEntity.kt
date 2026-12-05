package com.example.lifequest.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "achievements")
data class AchievementEntity(

    @PrimaryKey
    val achievementId: String,

    val unlockedAt: Long
)