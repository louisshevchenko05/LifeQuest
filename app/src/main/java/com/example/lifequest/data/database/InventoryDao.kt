package com.example.lifequest.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface InventoryDao {

    @Query("SELECT * FROM inventory ORDER BY purchasedAt DESC")
    suspend fun getAllItems(): List<InventoryEntity>

    @Query("SELECT equipmentId FROM inventory")
    suspend fun getOwnedIds(): List<String>

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM inventory
            WHERE equipmentId = :equipmentId
        )
    """)
    suspend fun isOwned(
        equipmentId: String
    ): Boolean

    @Insert
    suspend fun insertItem(item: InventoryEntity)
}