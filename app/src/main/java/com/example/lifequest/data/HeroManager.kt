package com.example.lifequest.data

import android.content.Context
import com.example.lifequest.data.database.HeroEntity
import com.example.lifequest.data.database.LifeQuestDatabase
import com.example.lifequest.model.Hero

class HeroManager(context: Context) {

    private val database =
        LifeQuestDatabase.getDatabase(context)

    private val heroDao =
        database.heroDao()

    suspend fun hasHero(): Boolean {

        return heroDao.getHero() != null
    }

    suspend fun saveHero(hero: Hero) {

        heroDao.saveHero(
            HeroEntity.fromHero(hero)
        )
    }

    suspend fun getHero(): Hero? {

        return heroDao.getHero()?.toHero()
    }

    suspend fun hasClaimedReward(
        questId: String
    ): Boolean {

        return database.rewardClaimDao()
            .hasClaimed(questId)
    }
}