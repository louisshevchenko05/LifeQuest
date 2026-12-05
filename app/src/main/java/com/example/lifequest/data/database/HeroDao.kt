package com.example.lifequest.data.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface HeroDao {

    @Query("SELECT * FROM heroes WHERE id = 1")
    suspend fun getHero(): HeroEntity?

    @Upsert
    suspend fun saveHero(hero: HeroEntity)
}