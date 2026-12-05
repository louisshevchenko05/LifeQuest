package com.example.lifequest.model

import java.time.LocalDate
import java.util.UUID

data class Quest(

    val id: String = UUID.randomUUID().toString(),

    val title: String,

    val description: String = "",

    val category: QuestCategory,

    val difficulty: QuestDifficulty,

    val type: QuestType,

    val deadline: String? = null,

    val isCompleted: Boolean = false,

    val createdAt: Long = System.currentTimeMillis(),

    val completedAt: Long? = null,

    val rewardClaimed: Boolean = false,

    val periodKey: String? = null,

    val isRandomizable: Boolean = false

) {

    val xpReward: Int
        get() = difficulty.xpReward

    val goldReward: Int
        get() = difficulty.goldReward

    val attributeReward: Int
        get() = difficulty.attributeReward

    fun isDueToday(): Boolean {

        return deadline == LocalDate.now().toString() ||
                (deadline == null && type == QuestType.DAILY)
    }

    fun isOverdue(): Boolean {

        if (isCompleted || deadline == null) return false

        return LocalDate.parse(deadline)
            .isBefore(LocalDate.now())
    }
}