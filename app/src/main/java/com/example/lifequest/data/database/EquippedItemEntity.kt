package com.example.lifequest.data.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "equipped_items",

    foreignKeys = [
        ForeignKey(
            entity = InventoryEntity::class,
            parentColumns = ["equipmentId"],
            childColumns = ["equipmentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],

    indices = [
        Index(
            value = ["equipmentId"],
            unique = true
        )
    ]
)
data class EquippedItemEntity(

    @PrimaryKey
    val slot: String,

    val equipmentId: String
)