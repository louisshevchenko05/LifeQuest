package com.example.lifequest.model

enum class QuestDifficulty(
    val displayName: String,
    val xpReward: Int,
    val goldReward: Int,
    val attributeReward: Int
) {

    EASY("Easy", 20, 10, 1),

    MEDIUM("Medium", 40, 20, 2),

    HARD("Hard", 60, 30, 3),

    EPIC("Epic", 100, 50, 4);

    override fun toString(): String {
        return displayName
    }
}