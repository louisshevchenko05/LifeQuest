package com.example.lifequest.data

import android.content.Context
import androidx.room.withTransaction
import com.example.lifequest.data.database.AdventureStateEntity
import com.example.lifequest.data.database.LifeQuestDatabase
import com.example.lifequest.logic.RegionCalculator
import com.example.lifequest.model.AdventureProgress

class AdventureManager(context: Context) {

    private val database =
        LifeQuestDatabase.getDatabase(context)

    private val heroDao =
        database.heroDao()

    private val bossDao =
        database.bossBattleDao()

    private val adventureDao =
        database.adventureStateDao()

    suspend fun getProgress(): AdventureProgress? {

        return database.withTransaction<AdventureProgress?> {

            val hero =
                heroDao.getHero()?.toHero()
                    ?: return@withTransaction null

            val defeatedIds =
                bossDao.getDefeatedBossIds().toSet()

            val unlockedRegions =
                RegionCalculator.getUnlockedRegions(
                    hero.level,
                    defeatedIds
                )

            val unlockedIds =
                unlockedRegions.map { it.id }.toSet()

            val savedState =
                adventureDao.getState()

            val savedRegion =
                savedState?.currentRegionId?.let {
                    RegionCatalog.getById(it)
                }

            val currentRegion =
                if (
                    savedRegion != null &&
                    savedRegion.id in unlockedIds
                ) {
                    savedRegion
                } else {
                    RegionCatalog.regions.first()
                }

            if (
                savedState?.currentRegionId !=
                currentRegion.id
            ) {

                adventureDao.saveState(
                    AdventureStateEntity(
                        currentRegionId = currentRegion.id
                    )
                )
            }

            AdventureProgress(
                heroLevel = hero.level,
                currentRegion = currentRegion,
                unlockedRegionIds = unlockedIds,
                defeatedBossIds = defeatedIds
            )
        }
    }

    suspend fun travelTo(regionId: String): Boolean {

        return database.withTransaction<Boolean> {

            val region =
                RegionCatalog.getById(regionId)
                    ?: return@withTransaction false

            val hero =
                heroDao.getHero()?.toHero()
                    ?: return@withTransaction false

            val defeatedIds =
                bossDao.getDefeatedBossIds().toSet()

            val unlocked =
                RegionCalculator.isUnlocked(
                    region,
                    hero.level,
                    defeatedIds
                )

            if (!unlocked) {
                return@withTransaction false
            }

            adventureDao.saveState(
                AdventureStateEntity(
                    currentRegionId = region.id
                )
            )

            true
        }
    }
}