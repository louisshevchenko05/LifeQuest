package com.example.lifequest.logic

import com.example.lifequest.model.Hero
import com.example.lifequest.model.RewardResult

object RewardCalculator {

    fun calculateRewards(

        hero: Hero,

        xpReward: Int,

        goldReward: Int

    ): Pair<Hero, RewardResult> {

        require(xpReward >= 0)
        require(goldReward >= 0)

        val previousLevel = hero.level

        var currentLevel = hero.level

        var currentXp = hero.xp + xpReward

        val currentGold = hero.gold + goldReward

        var requiredXp =
            hero.copy(level = currentLevel).requiredXp

        // Continue leveling up while enough XP exists.

        while (currentXp >= requiredXp) {

            currentXp -= requiredXp

            currentLevel++

            requiredXp =
                hero.copy(level = currentLevel).requiredXp
        }

        val updatedHero = hero.copy(

            level = currentLevel,

            xp = currentXp,

            gold = currentGold
        )

        val result = RewardResult(

            xpEarned = xpReward,

            goldEarned = goldReward,

            previousLevel = previousLevel,

            newLevel = currentLevel,

            currentXp = currentXp,

            requiredXp = requiredXp
        )

        return Pair(updatedHero, result)
    }
}