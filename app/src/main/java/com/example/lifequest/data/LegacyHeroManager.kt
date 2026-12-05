package com.example.lifequest.data

import android.content.Context
import android.content.SharedPreferences
import com.example.lifequest.logic.RewardCalculator
import com.example.lifequest.model.Hero
import com.example.lifequest.model.HeroClass
import com.example.lifequest.model.Quest
import com.example.lifequest.model.RewardResult

class LegacyHeroManager(context: Context) {

    private val preferences = context.getSharedPreferences(
        "lifequest_hero",
        Context.MODE_PRIVATE
    )

    fun hasHero(): Boolean {
        return preferences.contains("name")
    }

    private fun heroEditor(
        hero: Hero
    ): SharedPreferences.Editor {

        return preferences.edit()

            .putString("name", hero.name)
            .putString("heroClass", hero.heroClass.name)

            .putInt("level", hero.level)
            .putInt("xp", hero.xp)
            .putInt("gold", hero.gold)

            .putInt("strength", hero.strength)
            .putInt("knowledge", hero.knowledge)
            .putInt("discipline", hero.discipline)
            .putInt("endurance", hero.endurance)
            .putInt("vitality", hero.vitality)
            .putInt("creativity", hero.creativity)
    }

    fun saveHero(hero: Hero) {

        heroEditor(hero).apply()
    }

    fun getHero(): Hero? {

        if (!hasHero()) return null

        val className = preferences.getString(
            "heroClass",
            "WARRIOR"
        ) ?: "WARRIOR"

        val heroClass = HeroClass.valueOf(className)

        return Hero(

            name = preferences.getString(
                "name",
                "Adventurer"
            ) ?: "Adventurer",

            heroClass = heroClass,

            level = preferences.getInt("level", 1),

            xp = preferences.getInt("xp", 0),

            gold = preferences.getInt("gold", 0),

            strength = preferences.getInt(
                "strength", heroClass.strength
            ),

            knowledge = preferences.getInt(
                "knowledge", heroClass.knowledge
            ),

            discipline = preferences.getInt(
                "discipline", heroClass.discipline
            ),

            endurance = preferences.getInt(
                "endurance", heroClass.endurance
            ),

            vitality = preferences.getInt(
                "vitality", heroClass.vitality
            ),

            creativity = preferences.getInt(
                "creativity", heroClass.creativity
            )
        )
    }

    fun hasClaimedReward(questId: String): Boolean {

        return preferences.getStringSet(
            "rewarded_quest_ids",
            emptySet()
        )?.contains(questId) == true
    }

    fun claimQuestReward(
        quest: Quest
    ): RewardResult? {

        // Prevent duplicate rewards.

        if (
            quest.rewardClaimed ||
            hasClaimedReward(quest.id)
        ) {
            return null
        }

        val hero = getHero() ?: return null

        val (updatedHero, result) =
            RewardCalculator.calculateRewards(

                hero = hero,

                xpReward = quest.xpReward,

                goldReward = quest.goldReward
            )

        val rewardedIds = preferences.getStringSet(
            "rewarded_quest_ids",
            emptySet()
        )?.toMutableSet() ?: mutableSetOf()

        rewardedIds.add(quest.id)

        // Save the updated hero and reward record together.

        heroEditor(updatedHero)
            .putStringSet(
                "rewarded_quest_ids",
                rewardedIds
            )
            .apply()

        return result
    }
}