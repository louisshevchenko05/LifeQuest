package com.example.lifequest.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "migration_state")
data class MigrationStateEntity(

    @PrimaryKey
    val key: String
)