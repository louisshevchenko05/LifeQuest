package com.example.lifequest.data

import android.content.Context
import androidx.room.withTransaction
import com.example.lifequest.data.database.AchievementEntity
import com.example.lifequest.data.database.LifeQuestDatabase
import com.example.lifequest.logic.RegionCalculator
import com.example.lifequest.logic.StreakCalculator
import com.example.lifequest.model.AchievementProgress
import com.example.lifequest.model.StreakInfo

class AchievementManager(context: Context) {

    private val database =
        LifeQuestDatabase.getDatabase(context)

    private val achievementDao =
        database.achievementDao()

    private val historyDao =
        database.questHistoryDao()

    private val equipmentManager =
        EquipmentManager(context)

    suspend fun getStreakInfo(): StreakInfo {

        val history = historyDao.getAllHistory()

        return StreakCalculator.calculate(
            history.map { it.completedAt }
        )
    }

    suspend fun refreshAchievements(
        newlyUnlockedOnly: Boolean = false
    ): List<AchievementProgress> {

        return database.withTransaction {

            val hero =
                database.heroDao()
                    .getHero()
                    ?.toHero()
                    ?: return@withTransaction emptyList()

            val history =
                historyDao.getAllHistory()

            val streak =
                StreakCalculator.calculate(
                    history.map { it.completedAt }
                )

            val ownedCount =
                equipmentManager.getOwnedIds().size

            val equippedCount =
                equipmentManager
                    .getEquippedEquipment().size

            val rouletteCount =
                achievementDao
                    .getCompletedRouletteCount()

            val defeatedIds =
                database.bossBattleDao()
                    .getDefeatedBossIds()
                    .toSet()

            val defeatedCount =
                BossCatalog.bosses.count {
                    it.id in defeatedIds
                }

            val unlockedRegions =
                RegionCalculator.getUnlockedRegions(
                    hero.level,
                    defeatedIds
                ).size

            val lowestAttribute =
                minOf(
                    hero.strength,
                    hero.knowledge,
                    hero.discipline,
                    hero.endurance,
                    hero.vitality,
                    hero.creativity
                )

            val savedAchievements =
                achievementDao.getAllUnlocked()
                    .associateBy {
                        it.achievementId
                    }

            val results =
                mutableListOf<AchievementProgress>()

            AchievementCatalog.items.forEach { achievement ->

                val currentValue = when {

                    achievement.id.startsWith("quest_") ->
                        history.size

                    achievement.id.startsWith("streak_") ->
                        streak.longestStreak

                    achievement.id.startsWith("level_") ->
                        hero.level

                    achievement.id.startsWith("equipment_") ->
                        ownedCount

                    achievement.id == "equipped_4" ->
                        equippedCount

                    achievement.id.startsWith("roulette_") ->
                        rouletteCount

                    achievement.id.startsWith("boss_") ->
                        defeatedCount

                    achievement.id == "dragon_slayer" ->
                        if ("ancient_dragon" in defeatedIds) {
                            1
                        } else {
                            0
                        }

                    achievement.id == "region_6" ->
                        unlockedRegions

                    achievement.id == "knowledge_100" ->
                        hero.knowledge

                    achievement.id == "strength_100" ->
                        hero.strength

                    achievement.id == "attributes_50" ->
                        lowestAttribute

                    else -> 0
                }

                var unlockedAt =
                    savedAchievements[
                        achievement.id
                    ]?.unlockedAt

                if (
                    unlockedAt == null &&
                    currentValue >= achievement.target
                ) {

                    val time =
                        System.currentTimeMillis()

                    achievementDao.unlockAchievement(
                        AchievementEntity(
                            achievementId = achievement.id,
                            unlockedAt = time
                        )
                    )

                    unlockedAt = time
                }

                results.add(
                    AchievementProgress(
                        achievement = achievement,
                        currentValue = currentValue,
                        unlockedAt = unlockedAt
                    )
                )
            }

            if (newlyUnlockedOnly) {

                results.filter { progress ->

                    progress.isUnlocked &&
                            progress.achievement.id !in savedAchievements
                }

            } else {

                results
            }
        }
    }
}