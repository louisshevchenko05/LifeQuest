package com.example.lifequest.data

import com.example.lifequest.model.AdventureRegion

object RegionCatalog {

    const val STARTER_REGION_ID = "starter_village"

    val regions = listOf(

        AdventureRegion(
            "starter_village",
            "Starter Village",
            "A peaceful village where every adventure begins.",
            "🏡",
            1,
            "forest_guardian",
            0.23f,
            0.85f
        ),

        AdventureRegion(
            "whispering_forest",
            "Whispering Forest",
            "An ancient forest filled with mysterious creatures.",
            "🌲",
            5,
            "shadow_wolf",
            0.70f,
            0.69f
        ),

        AdventureRegion(
            "crystal_caverns",
            "Crystal Caverns",
            "Hidden underground chambers illuminated by magical crystals.",
            "💎",
            8,
            "stone_golem",
            0.29f,
            0.53f
        ),

        AdventureRegion(
            "frozen_highlands",
            "Frozen Highlands",
            "A snowy mountain range that challenges even experienced travelers.",
            "❄️",
            12,
            "frost_wyrm",
            0.70f,
            0.37f
        ),

        AdventureRegion(
            "ember_fortress",
            "Ember Fortress",
            "A ruined fortress surrounded by eternal flames.",
            "🏰",
            16,
            "infernal_knight",
            0.27f,
            0.21f
        ),

        AdventureRegion(
            "dragons_summit",
            "Dragon's Summit",
            "The legendary peak where the final guardian awaits.",
            "🐉",
            20,
            "ancient_dragon",
            0.66f,
            0.09f
        )
    )

    fun getById(id: String): AdventureRegion? {
        return regions.find { it.id == id }
    }

    fun getByBossId(bossId: String): AdventureRegion? {
        return regions.find { it.bossId == bossId }
    }
}