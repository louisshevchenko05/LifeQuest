package com.example.lifequest.model

data class AchievementProgress(
    val achievement: Achievement,
    val currentValue: Int,
    val unlockedAt: Long? = null
) {

    val isUnlocked: Boolean
        get() = unlockedAt != null

    val displayProgress: Int
        get() = if (isUnlocked) {
            achievement.target
        } else {
            currentValue.coerceIn(
                0,
                achievement.target
            )
        }

    val progressPercent: Int
        get() =
            displayProgress * 100 / achievement.target
}