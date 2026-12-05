package com.example.lifequest.data

import com.example.lifequest.model.Boss

object BossCatalog {

    val bosses = listOf(

        Boss(
            "forest_guardian",
            "Root-Rot",
            "Keeper of the Permanent Nap.",
            "🌳",
            "Starter Village",
            3, 220, 22, 5, 150, 100
        ),

        Boss(
            "shadow_wolf",
            "Gloom-Snooze",
            "Hound of the Five-More-Minutes.",
            "🐺",
            "Whispering Forest",
            5, 340, 32, 8, 250, 160
        ),

        Boss(
            "stone_golem",
            "Deadweight",
            "Monolith of \"I'll Start Monday\".",
            "🗿",
            "Crystal Caverns",
            8, 500, 42, 14, 400, 250
        ),

        Boss(
            "frost_wyrm",
            "Chill-Pill",
            "Wyrm of Zero Urgency.",
            "❄️",
            "Frozen Highlands",
            12, 750, 55, 18, 600, 400
        ),

        Boss(
            "infernal_knight",
            "Sir Stalls-a-Lot",
            "Paladin of the Eternal Break.",
            "🔥",
            "Ember Fortress",
            16, 1050, 72, 24, 900, 600
        ),

        Boss(
            "ancient_dragon",
            "• Tiamat",
            "Five-Headed Queen of Excuses.",
            "🐉",
            "Dragon's Summit",
            20, 1500, 90, 30, 1500, 1000
        )
    )

    fun getById(id: String): Boss? {

        return bosses.find {
            it.id == id
        }
    }
}