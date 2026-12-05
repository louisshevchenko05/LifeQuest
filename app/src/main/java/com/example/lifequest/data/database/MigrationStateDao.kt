package com.example.lifequest.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface MigrationStateDao {

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM migration_state
            WHERE `key` = :migrationKey
        )
    """)
    suspend fun isCompleted(
        migrationKey: String
    ): Boolean

    @Insert
    suspend fun insertState(
        state: MigrationStateEntity
    )
}