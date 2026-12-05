package com.example.lifequest.model

data class Equipment(

    val id: String,

    val name: String,

    val description: String,

    val symbol: String,

    val type: EquipmentType,

    val rarity: EquipmentRarity,

    val price: Int,

    val requiredLevel: Int,

    val bonusCategory: QuestCategory,

    val bonusPoints: Int

) {

    val bonusDescription: String
        get() =
            "+$bonusPoints ${bonusCategory.displayName}"
}