package com.example.lifequest.data

import android.content.Context
import androidx.room.withTransaction
import com.example.lifequest.data.database.HeroEntity
import com.example.lifequest.data.database.LifeQuestDatabase
import com.example.lifequest.data.database.MigrationStateEntity
import com.example.lifequest.data.database.QuestEntity
import com.example.lifequest.data.database.RewardClaimEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DataMigrationManager(context: Context) {

    private val appContext =
        context.applicationContext

    private val database =
        LifeQuestDatabase.getDatabase(appContext)

    suspend fun migrateIfNeeded() {

        withContext(Dispatchers.IO) {

            database.withTransaction {

                val migrationKey =
                    "shared_preferences_to_room_v1"

                val migrationDao =
                    database.migrationStateDao()

                if (migrationDao.isCompleted(migrationKey)) {

                    return@withTransaction
                }

                val legacyHeroManager =
                    LegacyHeroManager(appContext)

                val legacyQuestManager =
                    LegacyQuestManager(appContext)

                // Migrate existing hero.

                val oldHero =
                    legacyHeroManager.getHero()

                if (oldHero != null) {

                    database.heroDao().saveHero(
                        HeroEntity.fromHero(oldHero)
                    )
                }

                // Read previously claimed reward IDs.

                val oldHeroPreferences =
                    appContext.getSharedPreferences(
                        "lifequest_hero",
                        Context.MODE_PRIVATE
                    )

                val rewardedIds =
                    oldHeroPreferences.getStringSet(
                        "rewarded_quest_ids",
                        emptySet()
                    )?.toMutableSet()
                        ?: mutableSetOf()

                // Migrate existing quests.

                val oldQuests =
                    legacyQuestManager.getAllQuests()

                oldQuests.forEach { quest ->

                    if (quest.rewardClaimed) {

                        rewardedIds.add(quest.id)
                    }
                }

                oldQuests.forEach { quest ->

                    val migratedQuest = quest.copy(

                        rewardClaimed =
                            rewardedIds.contains(quest.id)
                    )

                    database.questDao().insertQuest(
                        QuestEntity.fromQuest(migratedQuest)
                    )
                }

                // Migrate all reward claims,
                // including claims from deleted quests.

                rewardedIds.forEach { questId ->

                    database.rewardClaimDao().insertClaim(
                        RewardClaimEntity(questId)
                    )
                }

                // Record successful migration.

                migrationDao.insertState(
                    MigrationStateEntity(migrationKey)
                )
            }
        }
    }
}