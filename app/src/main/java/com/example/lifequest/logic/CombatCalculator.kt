package com.example.lifequest.logic

import com.example.lifequest.model.CombatStats
import com.example.lifequest.model.EffectiveAttributes
import com.example.lifequest.model.HeroClass
import com.example.lifequest.model.QuestCategory

object CombatCalculator {

    fun calculate(
        attributes: EffectiveAttributes
    ): CombatStats {

        val hero = attributes.baseHero

        val strength =
            attributes.getEffective(
                QuestCategory.STRENGTH
            )

        val knowledge =
            attributes.getEffective(
                QuestCategory.KNOWLEDGE
            )

        val discipline =
            attributes.getEffective(
                QuestCategory.DISCIPLINE
            )

        val endurance =
            attributes.getEffective(
                QuestCategory.ENDURANCE
            )

        val vitality =
            attributes.getEffective(
                QuestCategory.VITALITY
            )

        val creativity =
            attributes.getEffective(
                QuestCategory.CREATIVITY
            )

        val maxHp =
            60 + endurance * 3 +
                    vitality * 4 + hero.level * 8

        val attack =
            8 + strength * 2 + hero.level * 2

        val defense =
            3 + discipline / 2 + hero.level

        val skillAttribute = when (hero.heroClass) {

            HeroClass.WARRIOR -> strength

            HeroClass.MAGE -> knowledge

            HeroClass.RANGER -> endurance

            HeroClass.HEALER -> vitality
        }

        val skillPower =
            20 + skillAttribute * 3 +
                    knowledge + hero.level * 3

        val recovery =
            15 + vitality * 2

        val criticalChance =
            (5 + creativity / 2).coerceAtMost(40)

        val skillName = when (hero.heroClass) {

            HeroClass.WARRIOR -> "Power Strike"

            HeroClass.MAGE -> "Arcane Blast"

            HeroClass.RANGER -> "Piercing Arrow"

            HeroClass.HEALER -> "Divine Light"
        }

        return CombatStats(
            maxHp = maxHp,
            attack = attack,
            defense = defense,
            skillPower = skillPower,
            recovery = recovery,
            criticalChance = criticalChance,
            skillName = skillName
        )
    }
}