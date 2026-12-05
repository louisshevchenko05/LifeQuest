package com.example.lifequest.data.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface AdventureStateDao {

    @Query("""
        SELECT * FROM adventure_state
        WHERE id = 1
    """)
    suspend fun getState(): AdventureStateEntity?

    @Upsert
    suspend fun saveState(
        state: AdventureStateEntity
    )
}