package com.example.lifequest.data.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.lifequest.model.Quest
import com.example.lifequest.model.QuestCategory
import com.example.lifequest.model.QuestDifficulty
import com.example.lifequest.model.QuestType

@Entity(
    tableName = "quests",
    indices = [
        Index(value = ["type"]),
        Index(value = ["isCompleted"]),
        Index(value = ["deadline"])
    ]
)
data class QuestEntity(

    @PrimaryKey
    val id: String,

    val title: String,
    val description: String,

    val category: String,
    val difficulty: String,
    val type: String,

    val deadline: String?,

    val isCompleted: Boolean,

    val createdAt: Long,

    val completedAt: Long?,

    val rewardClaimed: Boolean,

    val periodKey: String? = null,

    @ColumnInfo(defaultValue = "0")
    val isRandomizable: Boolean = false

) {

    fun toQuest(): Quest {

        return Quest(

            id = id,

            title = title,
            description = description,

            category = QuestCategory.valueOf(category),

            difficulty = QuestDifficulty.valueOf(difficulty),

            type = QuestType.valueOf(type),

            deadline = deadline,

            isCompleted = isCompleted,

            createdAt = createdAt,

            completedAt = completedAt,

            rewardClaimed = rewardClaimed,

            periodKey = periodKey,
            isRandomizable = isRandomizable
        )
    }

    companion object {

        fun fromQuest(quest: Quest): QuestEntity {

            return QuestEntity(

                id = quest.id,

                title = quest.title,
                description = quest.description,

                category = quest.category.name,

                difficulty = quest.difficulty.name,

                type = quest.type.name,

                deadline = quest.deadline,

                isCompleted = quest.isCompleted,

                createdAt = quest.createdAt,

                completedAt = quest.completedAt,

                rewardClaimed = quest.rewardClaimed,

                periodKey = quest.periodKey,
                isRandomizable = quest.isRandomizable
            )
        }
    }
}