package com.example.lifequest.data.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface EquippedItemDao {

    @Query("SELECT * FROM equipped_items")
    suspend fun getAllEquipped(): List<EquippedItemEntity>

    @Query("""
        SELECT * FROM equipped_items
        WHERE slot = :slot
    """)
    suspend fun getEquippedItem(
        slot: String
    ): EquippedItemEntity?

    @Upsert
    suspend fun equipItem(
        item: EquippedItemEntity
    )

    @Query("""
        DELETE FROM equipped_items
        WHERE slot = :slot
    """)
    suspend fun unequipItem(slot: String)

    @Query("DELETE FROM equipped_items")
    suspend fun unequipAll()
}