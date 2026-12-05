package com.example.lifequest.model

data class EffectiveAttributes(

    val baseHero: Hero,

    val equipmentBonuses: Map<QuestCategory, Int>

) {

    fun getBonus(category: QuestCategory): Int {

        return equipmentBonuses[category] ?: 0
    }

    fun getBase(category: QuestCategory): Int {

        return when (category) {

            QuestCategory.STRENGTH ->
                baseHero.strength

            QuestCategory.KNOWLEDGE ->
                baseHero.knowledge

            QuestCategory.DISCIPLINE ->
                baseHero.discipline

            QuestCategory.ENDURANCE ->
                baseHero.endurance

            QuestCategory.VITALITY ->
                baseHero.vitality

            QuestCategory.CREATIVITY ->
                baseHero.creativity
        }
    }

    fun getEffective(category: QuestCategory): Int {

        return getBase(category) + getBonus(category)
    }

    val totalBase: Int
        get() = QuestCategory.values().sumOf {
            getBase(it)
        }

    val totalBonus: Int
        get() = equipmentBonuses.values.sum()

    val totalEffective: Int
        get() = totalBase + totalBonus
}