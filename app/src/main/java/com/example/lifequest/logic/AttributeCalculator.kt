package com.example.lifequest.logic

import com.example.lifequest.model.Hero
import com.example.lifequest.model.HeroClass
import com.example.lifequest.model.QuestCategory

object AttributeCalculator {

    fun getClassBonus(

        heroClass: HeroClass,

        category: QuestCategory

    ): Int {

        return if (
            heroClass.specialty == category
        ) {

            1

        } else {

            0
        }
    }

    fun calculatePoints(

        heroClass: HeroClass,

        category: QuestCategory,

        basePoints: Int

    ): Int {

        require(basePoints >= 0)

        return basePoints + getClassBonus(
            heroClass,
            category
        )
    }

    fun applyAttributeReward(

        hero: Hero,

        category: QuestCategory,

        points: Int

    ): Hero {

        require(points >= 0)

        return when (category) {

            QuestCategory.STRENGTH ->

                hero.copy(
                    strength = hero.strength + points
                )

            QuestCategory.KNOWLEDGE ->

                hero.copy(
                    knowledge = hero.knowledge + points
                )

            QuestCategory.DISCIPLINE ->

                hero.copy(
                    discipline = hero.discipline + points
                )

            QuestCategory.ENDURANCE ->

                hero.copy(
                    endurance = hero.endurance + points
                )

            QuestCategory.VITALITY ->

                hero.copy(
                    vitality = hero.vitality + points
                )

            QuestCategory.CREATIVITY ->

                hero.copy(
                    creativity = hero.creativity + points
                )
        }
    }
}