package com.example.lifequest.logic

import com.example.lifequest.data.RegionCatalog
import com.example.lifequest.model.AdventureRegion

object RegionCalculator {

    fun isUnlocked(
        region: AdventureRegion,
        heroLevel: Int,
        defeatedBossIds: Set<String>
    ): Boolean {

        val index = RegionCatalog.regions.indexOfFirst {
            it.id == region.id
        }

        if (index < 0) return false

        if (heroLevel < region.requiredLevel) {
            return false
        }

        return RegionCatalog.regions
            .take(index)
            .all {
                it.bossId in defeatedBossIds
            }
    }

    fun getUnlockedRegions(
        heroLevel: Int,
        defeatedBossIds: Set<String>
    ): List<AdventureRegion> {

        return RegionCatalog.regions.filter {

            isUnlocked(
                it,
                heroLevel,
                defeatedBossIds
            )
        }
    }

    fun getMissingRequirements(
        region: AdventureRegion,
        heroLevel: Int,
        defeatedBossIds: Set<String>
    ): List<String> {

        val requirements = mutableListOf<String>()

        if (heroLevel < region.requiredLevel) {

            requirements.add(
                "Reach Level ${region.requiredLevel}"
            )
        }

        val index = RegionCatalog.regions.indexOfFirst {
            it.id == region.id
        }

        if (index < 0) {
            return listOf("Unknown region")
        }

        RegionCatalog.regions
            .take(index)
            .filter {
                it.bossId !in defeatedBossIds
            }
            .forEach {

                requirements.add(
                    "Conquer ${it.name}"
                )
            }

        return requirements
    }
}