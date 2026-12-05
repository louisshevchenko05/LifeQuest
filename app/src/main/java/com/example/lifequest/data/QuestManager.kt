package com.example.lifequest.data

import android.content.Context
import androidx.room.withTransaction
import com.example.lifequest.data.database.HeroEntity
import com.example.lifequest.data.database.LifeQuestDatabase
import com.example.lifequest.data.database.QuestEntity
import com.example.lifequest.data.database.QuestHistoryEntity
import com.example.lifequest.data.database.RewardClaimEntity
import com.example.lifequest.logic.AttributeCalculator
import com.example.lifequest.logic.RecurrenceCalculator
import com.example.lifequest.logic.RewardCalculator
import com.example.lifequest.model.Quest
import com.example.lifequest.model.RewardResult
import java.time.LocalDate

class QuestManager(context: Context) {

    private val appContext =
        context.applicationContext

    private val database =
        LifeQuestDatabase.getDatabase(context)

    private val questDao =
        database.questDao()

    private val heroDao =
        database.heroDao()

    private val rewardDao =
        database.rewardClaimDao()

    private val historyDao =
        database.questHistoryDao()

    suspend fun getAllQuests(): List<Quest> {

        return database.withTransaction {

            val today = LocalDate.now()

            questDao.getAllQuests().map { entity ->

                synchronizeQuest(
                    entity.toQuest(),
                    today
                )
            }
        }
    }

    suspend fun addQuest(quest: Quest) {

        val today = LocalDate.now()

        val newQuest =
            if (RecurrenceCalculator.isRecurring(quest.type)) {

                quest.copy(

                    periodKey =
                        RecurrenceCalculator.getPeriodKey(
                            quest.type,
                            today
                        ),

                    deadline =
                        RecurrenceCalculator.getDeadline(
                            quest.type,
                            today
                        )
                )

            } else {

                quest.copy(periodKey = null)
            }

        questDao.insertQuest(
            QuestEntity.fromQuest(newQuest)
        )
    }

    suspend fun updateQuest(updatedQuest: Quest) {

        database.withTransaction {

            val storedQuest =
                questDao.getQuest(updatedQuest.id)
                    ?.toQuest()
                    ?: return@withTransaction

            val existingQuest = synchronizeQuest(
                storedQuest,
                LocalDate.now()
            )

            val safeQuest = existingQuest.copy(

                title = updatedQuest.title,

                description = updatedQuest.description,

                category = updatedQuest.category,

                difficulty = updatedQuest.difficulty,

                isRandomizable = updatedQuest.isRandomizable,

                deadline =
                    if (
                        RecurrenceCalculator.isRecurring(
                            existingQuest.type
                        )
                    ) {
                        existingQuest.deadline
                    } else {
                        updatedQuest.deadline
                    }
            )

            questDao.updateQuest(
                QuestEntity.fromQuest(safeQuest)
            )
        }
    }

    suspend fun deleteQuest(questId: String) {

        questDao.deleteQuest(questId)
    }

    suspend fun getTodayQuests(): List<Quest> {

        return database.withTransaction {

            val today = LocalDate.now()

            questDao.getAllQuests().forEach { entity ->

                synchronizeQuest(
                    entity.toQuest(),
                    today
                )
            }

            questDao.getTodayQuests(
                today.toString()
            ).map {
                it.toQuest()
            }
        }
    }

    suspend fun setQuestCompleted(

        questId: String,

        completed: Boolean

    ): RewardResult? {

        val result = database.withTransaction {

            val storedQuest =
                questDao.getQuest(questId)
                    ?.toQuest()
                    ?: return@withTransaction null

            val quest = synchronizeQuest(
                storedQuest,
                LocalDate.now()
            )

            if (quest.isCompleted == completed) {
                return@withTransaction null
            }

            val rewardKey =
                RecurrenceCalculator.getRewardKey(
                    quest.id,
                    quest.type,
                    quest.periodKey
                )

            var rewardClaimed =
                quest.rewardClaimed ||
                        rewardDao.hasClaimed(rewardKey)

            var rewardResult: RewardResult? = null

            val completionTime =
                System.currentTimeMillis()

            if (completed && !rewardClaimed) {

                val hero =
                    heroDao.getHero()?.toHero()
                        ?: error("No character found")

                // Calculate XP, gold and leveling.

                val (leveledHero, result) =
                    RewardCalculator.calculateRewards(

                        hero = hero,

                        xpReward = quest.xpReward,

                        goldReward = quest.goldReward
                    )

                // Calculate attribute rewards.

                val classBonus =
                    AttributeCalculator.getClassBonus(

                        heroClass = hero.heroClass,

                        category = quest.category
                    )

                val attributePoints =
                    AttributeCalculator.calculatePoints(

                        heroClass = hero.heroClass,

                        category = quest.category,

                        basePoints = quest.attributeReward
                    )

                val updatedHero =
                    AttributeCalculator.applyAttributeReward(

                        hero = leveledHero,

                        category = quest.category,

                        points = attributePoints
                    )

                // Save updated character.

                heroDao.saveHero(
                    HeroEntity.fromHero(updatedHero)
                )

                // Record this period's reward claim.

                rewardDao.insertClaim(
                    RewardClaimEntity(rewardKey)
                )

                // Save completion history.

                historyDao.insertHistory(

                    QuestHistoryEntity(

                        id = rewardKey,

                        questId = quest.id,

                        title = quest.title,

                        description = quest.description,

                        category = quest.category.name,

                        difficulty = quest.difficulty.name,

                        type = quest.type.name,

                        completedAt = completionTime,

                        xpEarned = result.xpEarned,

                        goldEarned = result.goldEarned,

                        attributeEarned = attributePoints,

                        classBonus = classBonus
                    )
                )

                rewardClaimed = true

                rewardResult = result.copy(

                    attributeCategory = quest.category,

                    attributeEarned = attributePoints,

                    classBonus = classBonus
                )
            }

            val updatedQuest = quest.copy(

                isCompleted = completed,

                completedAt =
                    if (completed)
                        completionTime
                    else
                        null,

                rewardClaimed = rewardClaimed
            )

            questDao.updateQuest(
                QuestEntity.fromQuest(updatedQuest)
            )

            rewardResult
        }

        if (result != null) {

            try {

                val newAchievements =
                    AchievementManager(appContext)
                        .refreshAchievements(
                            newlyUnlockedOnly = true
                        )
                        .map { progress ->
                            progress.achievement
                        }

                return result.copy(
                    newlyUnlockedAchievements =
                        newAchievements
                )

            } catch (e: kotlinx.coroutines.CancellationException) {

                throw e

            } catch (e: Exception) {

                android.util.Log.e(
                    "LifeQuestAchievements",
                    "Achievement refresh failed",
                    e
                )
            }
        }

        return result
    }
    private suspend fun synchronizeQuest(
        quest: Quest,
        today: LocalDate
    ): Quest {

        if (!RecurrenceCalculator.isRecurring(quest.type)) {
            return quest
        }

        val currentPeriod =
            RecurrenceCalculator.getPeriodKey(
                quest.type,
                today
            ) ?: return quest

        val currentDeadline =
            RecurrenceCalculator.getDeadline(
                quest.type,
                today
            )

        // First initialization of an older quest.

        if (quest.periodKey == null) {

            val previouslyClaimed =
                quest.rewardClaimed ||
                        rewardDao.hasClaimed(quest.id)

            if (previouslyClaimed) {

                val rewardKey =
                    RecurrenceCalculator.getRewardKey(
                        quest.id,
                        quest.type,
                        currentPeriod
                    )

                rewardDao.insertClaim(
                    RewardClaimEntity(rewardKey)
                )
            }

            val initializedQuest = quest.copy(
                periodKey = currentPeriod,
                deadline = currentDeadline,
                rewardClaimed = previouslyClaimed
            )

            questDao.updateQuest(
                QuestEntity.fromQuest(initializedQuest)
            )

            return initializedQuest
        }

        // Reset only when moving into a newer period.

        if (currentPeriod > quest.periodKey) {

            val rewardKey =
                RecurrenceCalculator.getRewardKey(
                    quest.id,
                    quest.type,
                    currentPeriod
                )

            val alreadyClaimed =
                rewardDao.hasClaimed(rewardKey)

            val resetQuest = quest.copy(

                periodKey = currentPeriod,

                deadline = currentDeadline,

                isCompleted = false,

                completedAt = null,

                rewardClaimed = alreadyClaimed
            )

            questDao.updateQuest(
                QuestEntity.fromQuest(resetQuest)
            )

            return resetQuest
        }

        return quest
    }
    suspend fun refreshRecurringQuests() {

        database.withTransaction {

            val today = LocalDate.now()

            questDao.getAllQuests().forEach { entity ->

                synchronizeQuest(
                    entity.toQuest(),
                    today
                )
            }
        }
    }
}