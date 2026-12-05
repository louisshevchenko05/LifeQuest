package com.example.lifequest.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reward_claims")
data class RewardClaimEntity(

    @PrimaryKey
    val questId: String
)