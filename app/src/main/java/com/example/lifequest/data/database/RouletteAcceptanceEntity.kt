package com.example.lifequest.data.database

import androidx.room.Entity

@Entity(
    tableName = "roulette_acceptances",
    primaryKeys = ["activityKey", "date"]
)
data class RouletteAcceptanceEntity(

    val activityKey: String,

    val date: String,

    val questId: String
)