package com.example.lifequest.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface RewardClaimDao {

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM reward_claims
            WHERE questId = :questId
        )
    """)
    suspend fun hasClaimed(questId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertClaim(claim: RewardClaimEntity)

    @Query("SELECT * FROM reward_claims")
    suspend fun getAllClaims(): List<RewardClaimEntity>
}