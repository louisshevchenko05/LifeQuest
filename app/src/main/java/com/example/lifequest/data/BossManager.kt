package com.example.lifequest.data

import android.content.Context
import androidx.room.withTransaction
import com.example.lifequest.data.database.BossBattleEntity
import com.example.lifequest.data.database.HeroEntity
import com.example.lifequest.data.database.LifeQuestDatabase
import com.example.lifequest.logic.BattleEngine
import com.example.lifequest.logic.CombatCalculator
import com.example.lifequest.logic.EquipmentCalculator
import com.example.lifequest.logic.RegionCalculator
import com.example.lifequest.logic.RewardCalculator
import com.example.lifequest.model.BattleState
import com.example.lifequest.model.BattleStatus
import com.example.lifequest.model.BossRewardResult
import com.example.lifequest.model.RewardResult

class BossManager(context: Context) {

    private val database =
        LifeQuestDatabase.getDatabase(context)

    private val heroDao =
        database.heroDao()

    private val battleDao =
        database.bossBattleDao()

    private val equipmentManager =
        EquipmentManager(context)

    suspend fun getDefeatedBossIds(): Set<String> {

        return battleDao
            .getDefeatedBossIds()
            .toSet()
    }

    suspend fun getAttemptCount(
        bossId: String
    ): Int {

        return battleDao.getAttemptCount(bossId)
    }

    suspend fun createBattle(
        bossId: String
    ): BattleState? {

        return database.withTransaction {

            val boss =
                BossCatalog.getById(bossId)
                    ?: return@withTransaction null

            val hero =
                heroDao.getHero()?.toHero()
                    ?: return@withTransaction null

            if (hero.level < boss.requiredLevel) {
                return@withTransaction null
            }

            val region =
                RegionCatalog.getByBossId(boss.id)
                    ?: return@withTransaction null

            val defeatedIds =
                battleDao.getDefeatedBossIds().toSet()

            val regionUnlocked =
                RegionCalculator.isUnlocked(
                    region,
                    hero.level,
                    defeatedIds
                )

            if (!regionUnlocked) {
                return@withTransaction null
            }

            val currentRegionId =
                database.adventureStateDao()
                    .getState()
                    ?.currentRegionId
                    ?: RegionCatalog.STARTER_REGION_ID

            if (currentRegionId != region.id) {
                return@withTransaction null
            }

            val equipment =
                equipmentManager.getEquippedEquipment()

            val effective =
                EquipmentCalculator.calculate(
                    hero,
                    equipment
                )

            val stats =
                CombatCalculator.calculate(effective)

            BattleEngine.startBattle(
                boss,
                stats
            )
        }
    }

    suspend fun finishBattle(
        battleId: String,
        state: BattleState
    ): BossRewardResult {

        require(
            state.status != BattleStatus.ONGOING
        )

        return database
            .withTransaction<BossRewardResult> {

                val existingBattle =
                    battleDao.getBattle(battleId)

                if (existingBattle != null) {

                    return@withTransaction BossRewardResult(
                        victory = existingBattle.victory,
                        firstVictory =
                            existingBattle.victory &&
                                    existingBattle.xpEarned > 0,
                        xpEarned = existingBattle.xpEarned,
                        goldEarned = existingBattle.goldEarned
                    )
                }

                val boss =
                    BossCatalog.getById(state.boss.id)
                        ?: error("Boss not found")

                val hero =
                    heroDao.getHero()?.toHero()
                        ?: error("Character not found")

                val victory =
                    state.status ==
                            BattleStatus.VICTORY

                val firstVictory =
                    victory &&
                            !battleDao.hasDefeated(boss.id)

                var xpEarned = 0

                var goldEarned = 0

                var reward: RewardResult? = null

                if (firstVictory) {

                    val (updatedHero, result) =
                        RewardCalculator.calculateRewards(
                            hero = hero,
                            xpReward = boss.xpReward,
                            goldReward = boss.goldReward
                        )

                    heroDao.saveHero(
                        HeroEntity.fromHero(updatedHero)
                    )

                    xpEarned = result.xpEarned

                    goldEarned = result.goldEarned

                    reward = result
                }

                battleDao.insertBattle(
                    BossBattleEntity(
                        id = battleId,
                        bossId = boss.id,
                        victory = victory,
                        turns = state.turn,
                        completedAt =
                            System.currentTimeMillis(),
                        xpEarned = xpEarned,
                        goldEarned = goldEarned
                    )
                )

                BossRewardResult(
                    victory = victory,
                    firstVictory = firstVictory,
                    xpEarned = xpEarned,
                    goldEarned = goldEarned,
                    rewardResult = reward
                )
            }
    }
}