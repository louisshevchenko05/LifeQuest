package com.example.lifequest.logic

import com.example.lifequest.model.Hero
import com.example.lifequest.model.QuestCategory

object AttributeProfile {

    fun getAttributes(
        hero: Hero
    ): List<Pair<QuestCategory, Int>> {

        return listOf(

            QuestCategory.STRENGTH to hero.strength,

            QuestCategory.KNOWLEDGE to hero.knowledge,

            QuestCategory.DISCIPLINE to hero.discipline,

            QuestCategory.ENDURANCE to hero.endurance,

            QuestCategory.VITALITY to hero.vitality,

            QuestCategory.CREATIVITY to hero.creativity
        )
    }

    fun getTotalPoints(hero: Hero): Int {

        return getAttributes(hero).sumOf {
            it.second
        }
    }

    fun getStrongestAttribute(
        hero: Hero
    ): QuestCategory {

        val attributes = getAttributes(hero)

        val highestValue =
            attributes.maxOf { it.second }

        val strongest = attributes.filter {
            it.second == highestValue
        }

        // Prefer the class specialty if tied.

        return strongest.firstOrNull {

            it.first == hero.heroClass.specialty

        }?.first ?: strongest.first().first
    }

    fun getMasteryRank(points: Int): String {

        return when {

            points >= 100 -> "Master"

            points >= 70 -> "Expert"

            points >= 40 -> "Adept"

            points >= 20 -> "Apprentice"

            else -> "Novice"
        }
    }

    fun getSpecializationTitle(
        hero: Hero
    ): String {

        return when (
            getStrongestAttribute(hero)
        ) {

            QuestCategory.STRENGTH -> "Champion"

            QuestCategory.KNOWLEDGE -> "Scholar"

            QuestCategory.DISCIPLINE -> "Sentinel"

            QuestCategory.ENDURANCE -> "Pathfinder"

            QuestCategory.VITALITY -> "Guardian"

            QuestCategory.CREATIVITY -> "Artificer"
        }
    }
}