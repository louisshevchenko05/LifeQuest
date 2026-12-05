package com.example.lifequest.model

data class AdventureProgress(

    val heroLevel: Int,

    val currentRegion: AdventureRegion,

    val unlockedRegionIds: Set<String>,

    val defeatedBossIds: Set<String>

) {

    fun isUnlocked(region: AdventureRegion): Boolean {

        return region.id in unlockedRegionIds
    }

    fun isConquered(region: AdventureRegion): Boolean {

        return region.bossId in defeatedBossIds
    }

    fun isCurrent(region: AdventureRegion): Boolean {

        return currentRegion.id == region.id
    }
}