package com.example.lifequest.model

import java.util.Locale

data class RouletteSuggestion(

    val title: String,

    val description: String,

    val category: QuestCategory,

    val difficulty: QuestDifficulty,

    val sourceQuestId: String? = null

) {

    val activityKey: String
        get() = normalizeTitle(title)

    val xpReward: Int
        get() = difficulty.xpReward

    val goldReward: Int
        get() = difficulty.goldReward

    val isStarter: Boolean
        get() = sourceQuestId == null

    companion object {

        fun normalizeTitle(title: String): String {

            return title.trim()
                .lowercase(Locale.ROOT)
                .replace(Regex("\\s+"), " ")
        }
    }
}