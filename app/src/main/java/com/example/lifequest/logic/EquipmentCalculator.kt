package com.example.lifequest.logic

import com.example.lifequest.model.EffectiveAttributes
import com.example.lifequest.model.Equipment
import com.example.lifequest.model.EquipmentType
import com.example.lifequest.model.Hero
import com.example.lifequest.model.QuestCategory

object EquipmentCalculator {

    fun calculate(

        hero: Hero,

        equipped: Map<EquipmentType, Equipment>

    ): EffectiveAttributes {

        val bonuses =
            mutableMapOf<QuestCategory, Int>()

        equipped.values.forEach { equipment ->

            val category = equipment.bonusCategory

            val previousBonus =
                bonuses[category] ?: 0

            bonuses[category] =
                previousBonus + equipment.bonusPoints
        }

        return EffectiveAttributes(
            baseHero = hero,
            equipmentBonuses = bonuses.toMap()
        )
    }
}