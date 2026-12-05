package com.example.lifequest.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inventory")
data class InventoryEntity(

    @PrimaryKey
    val equipmentId: String,

    val purchasedAt: Long
)