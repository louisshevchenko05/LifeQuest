package com.example.lifequest.model

data class RewardResult(

    val xpEarned: Int,

    val goldEarned: Int,

    val previousLevel: Int,

    val newLevel: Int,

    val currentXp: Int,

    val requiredXp: Int,

    val attributeCategory: QuestCategory? = null,

    val attributeEarned: Int = 0,

    val classBonus: Int = 0,

    val newlyUnlockedAchievements:
    List<Achievement> = emptyList()

) {

    val hasLeveledUp: Boolean
        get() = newLevel > previousLevel

    val levelsGained: Int
        get() = newLevel - previousLevel
}