package com.example.lifequest.data

import android.content.Context
import androidx.room.withTransaction
import com.example.lifequest.data.database.LifeQuestDatabase
import com.example.lifequest.data.database.QuestEntity
import com.example.lifequest.data.database.RouletteAcceptanceEntity
import com.example.lifequest.model.Quest
import com.example.lifequest.model.QuestCategory
import com.example.lifequest.model.QuestDifficulty
import com.example.lifequest.model.QuestType
import com.example.lifequest.model.RouletteResult
import com.example.lifequest.model.RouletteSuggestion
import java.time.LocalDate

class RouletteManager(context: Context) {

    private val database =
        LifeQuestDatabase.getDatabase(context)

    private val questManager =
        QuestManager(context)

    private val questDao =
        database.questDao()

    private val historyDao =
        database.questHistoryDao()

    private val rouletteDao =
        database.rouletteAcceptanceDao()

    private val rewardDao =
        database.rewardClaimDao()

    private suspend fun getPersonalSuggestions(
        quests: List<Quest>
    ): List<RouletteSuggestion> {

        val historyIds =
            historyDao.getAllHistory()
                .map { it.questId }
                .toSet()

        val suggestions =
            mutableListOf<RouletteSuggestion>()

        quests.forEach { quest ->

            val completedBefore =
                quest.isCompleted ||
                        quest.rewardClaimed ||
                        quest.id in historyIds ||
                        rewardDao.hasClaimed(quest.id)

            if (
                quest.isRandomizable &&
                completedBefore
            ) {

                suggestions.add(
                    RouletteSuggestion(

                        title = quest.title,

                        description = quest.description,

                        category = quest.category,

                        difficulty = quest.difficulty,

                        sourceQuestId = quest.id
                    )
                )
            }
        }

        return suggestions
    }

    suspend fun getSuggestions(

        category: QuestCategory? = null,

        difficulty: QuestDifficulty? = null,

        includeStarters: Boolean = false

    ): List<RouletteSuggestion> {

        return database.withTransaction {

            val quests =
                questManager.getAllQuests()

            val today =
                LocalDate.now().toString()

            val activeKeys =
                quests.filter {
                    !it.isCompleted
                }.map {

                    RouletteSuggestion.normalizeTitle(
                        it.title
                    )
                }.toSet()

            val acceptedKeys =
                rouletteDao.getAcceptedKeys(today)
                    .toSet()

            val personal =
                getPersonalSuggestions(quests)

            val candidates =
                if (includeStarters) {

                    personal +
                            StarterQuestCatalog.items

                } else {

                    personal
                }

            candidates.filter { suggestion ->

                suggestion.activityKey !in activeKeys &&

                        suggestion.activityKey !in acceptedKeys &&

                        (
                                category == null ||
                                        suggestion.category == category
                                ) &&

                        (
                                difficulty == null ||
                                        suggestion.difficulty == difficulty
                                )

            }.distinctBy {
                it.activityKey
            }
        }
    }

    suspend fun acceptSuggestion(

        suggestion: RouletteSuggestion

    ): RouletteResult {

        return database.withTransaction<RouletteResult> {

            val hero =
                database.heroDao().getHero()
                    ?: return@withTransaction RouletteResult.HERO_NOT_FOUND

            val quests =
                questManager.getAllQuests()

            val today =
                LocalDate.now().toString()

            val activityKey =
                suggestion.activityKey

            val acceptedKeys =
                rouletteDao.getAcceptedKeys(today)

            if (activityKey in acceptedKeys) {

                return@withTransaction RouletteResult.ALREADY_ACCEPTED_TODAY
            }

            val alreadyActive =
                quests.any { quest ->

                    !quest.isCompleted &&
                            RouletteSuggestion.normalizeTitle(
                                quest.title
                            ) == activityKey
                }

            if (alreadyActive) {

                return@withTransaction RouletteResult.ALREADY_ACTIVE
            }

            val eligibleSuggestions =
                getPersonalSuggestions(quests) +
                        StarterQuestCatalog.items

            if (suggestion !in eligibleSuggestions) {

                return@withTransaction RouletteResult.NO_LONGER_ELIGIBLE
            }

            val newQuest = Quest(

                title = suggestion.title,

                description = suggestion.description,

                category = suggestion.category,

                difficulty = suggestion.difficulty,

                type = QuestType.SIDE,

                deadline = today,

                isCompleted = false,

                rewardClaimed = false,

                periodKey = null,

                isRandomizable = false
            )

            questDao.insertQuest(
                QuestEntity.fromQuest(newQuest)
            )

            rouletteDao.insertAcceptance(
                RouletteAcceptanceEntity(

                    activityKey = activityKey,

                    date = today,

                    questId = newQuest.id
                )
            )

            RouletteResult.SUCCESS
        }
    }
}