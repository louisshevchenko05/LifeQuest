package com.example.lifequest.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "adventure_state")
data class AdventureStateEntity(

    @PrimaryKey
    val id: Int = 1,

    val currentRegionId: String
)