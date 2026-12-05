package com.example.lifequest.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        HeroEntity::class,
        QuestEntity::class,
        RewardClaimEntity::class,
        MigrationStateEntity::class,
        InventoryEntity::class,
        EquippedItemEntity::class,
        QuestHistoryEntity::class,
        RouletteAcceptanceEntity::class,
        BossBattleEntity::class,
        AdventureStateEntity::class,
        AchievementEntity::class
    ],

    version = 8,

    exportSchema = false
)
abstract class LifeQuestDatabase : RoomDatabase() {

    abstract fun heroDao(): HeroDao

    abstract fun questDao(): QuestDao

    abstract fun rewardClaimDao(): RewardClaimDao

    abstract fun migrationStateDao(): MigrationStateDao

    abstract fun inventoryDao(): InventoryDao

    abstract fun equippedItemDao(): EquippedItemDao

    abstract fun questHistoryDao(): QuestHistoryDao

    abstract fun rouletteAcceptanceDao():
            RouletteAcceptanceDao

    abstract fun bossBattleDao(): BossBattleDao

    abstract fun adventureStateDao(): AdventureStateDao

    abstract fun achievementDao(): AchievementDao

    companion object {

        @Volatile
        private var INSTANCE: LifeQuestDatabase? = null

        private val MIGRATION_1_2 =
            object : Migration(1, 2) {

                override fun migrate(
                    db: SupportSQLiteDatabase
                ) {

                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS inventory (
                            equipmentId TEXT NOT NULL,
                            purchasedAt INTEGER NOT NULL,
                            PRIMARY KEY(equipmentId)
                        )
                        """.trimIndent()
                    )
                }
            }

        private val MIGRATION_2_3 =
            object : Migration(2, 3) {

                override fun migrate(
                    db: SupportSQLiteDatabase
                ) {

                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS equipped_items (
                            slot TEXT NOT NULL,
                            equipmentId TEXT NOT NULL,
                            PRIMARY KEY(slot),
                            FOREIGN KEY(equipmentId)
                                REFERENCES inventory(equipmentId)
                                ON UPDATE NO ACTION
                                ON DELETE CASCADE
                        )
                        """.trimIndent()
                    )

                    db.execSQL(
                        """
                        CREATE UNIQUE INDEX IF NOT EXISTS
                        index_equipped_items_equipmentId
                        ON equipped_items(equipmentId)
                        """.trimIndent()
                    )
                }
            }

        private val MIGRATION_3_4 =
            object : Migration(3, 4) {

                override fun migrate(
                    db: SupportSQLiteDatabase
                ) {

                    db.execSQL(
                        """
                ALTER TABLE quests
                ADD COLUMN periodKey TEXT
                """.trimIndent()
                    )

                    db.execSQL(
                        """
                CREATE TABLE IF NOT EXISTS quest_history (
                    id TEXT NOT NULL,
                    questId TEXT NOT NULL,
                    title TEXT NOT NULL,
                    description TEXT NOT NULL,
                    category TEXT NOT NULL,
                    difficulty TEXT NOT NULL,
                    type TEXT NOT NULL,
                    completedAt INTEGER NOT NULL,
                    xpEarned INTEGER NOT NULL,
                    goldEarned INTEGER NOT NULL,
                    attributeEarned INTEGER NOT NULL,
                    classBonus INTEGER NOT NULL,
                    PRIMARY KEY(id)
                )
                """.trimIndent()
                    )

                    db.execSQL(
                        """
                CREATE INDEX IF NOT EXISTS
                index_quest_history_questId
                ON quest_history(questId)
                """.trimIndent()
                    )

                    db.execSQL(
                        """
                CREATE INDEX IF NOT EXISTS
                index_quest_history_completedAt
                ON quest_history(completedAt)
                """.trimIndent()
                    )
                }
            }

        private val MIGRATION_4_5 =
            object : Migration(4, 5) {

                override fun migrate(
                    db: SupportSQLiteDatabase
                ) {

                    db.execSQL(
                        """
                ALTER TABLE quests
                ADD COLUMN isRandomizable
                INTEGER NOT NULL DEFAULT 0
                """.trimIndent()
                    )

                    db.execSQL(
                        """
                CREATE TABLE IF NOT EXISTS
                roulette_acceptances (
                    activityKey TEXT NOT NULL,
                    date TEXT NOT NULL,
                    questId TEXT NOT NULL,
                    PRIMARY KEY(activityKey, date)
                )
                """.trimIndent()
                    )
                }
            }

        private val MIGRATION_5_6 =
            object : Migration(5, 6) {

                override fun migrate(
                    db: SupportSQLiteDatabase
                ) {

                    db.execSQL(
                        """
                CREATE TABLE IF NOT EXISTS boss_battles (
                    id TEXT NOT NULL,
                    bossId TEXT NOT NULL,
                    victory INTEGER NOT NULL,
                    turns INTEGER NOT NULL,
                    completedAt INTEGER NOT NULL,
                    xpEarned INTEGER NOT NULL,
                    goldEarned INTEGER NOT NULL,
                    PRIMARY KEY(id)
                )
                """.trimIndent()
                    )

                    db.execSQL(
                        """
                CREATE INDEX IF NOT EXISTS
                index_boss_battles_bossId
                ON boss_battles(bossId)
                """.trimIndent()
                    )
                }
            }

        private val MIGRATION_6_7 =
            object : Migration(6, 7) {

                override fun migrate(
                    db: SupportSQLiteDatabase
                ) {

                    db.execSQL(
                        """
                CREATE TABLE IF NOT EXISTS adventure_state (
                    id INTEGER NOT NULL,
                    currentRegionId TEXT NOT NULL,
                    PRIMARY KEY(id)
                )
                """.trimIndent()
                    )
                }
            }

        private val MIGRATION_7_8 =
            object : Migration(7, 8) {

                override fun migrate(
                    db: SupportSQLiteDatabase
                ) {

                    db.execSQL(
                        """
                CREATE TABLE IF NOT EXISTS achievements (
                    achievementId TEXT NOT NULL,
                    unlockedAt INTEGER NOT NULL,
                    PRIMARY KEY(achievementId)
                )
                """.trimIndent()
                    )
                }
            }

        fun getDatabase(
            context: Context
        ): LifeQuestDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LifeQuestDatabase::class.java,
                    "lifequest_database"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8
                    )
                    .build()
                    .also {
                        INSTANCE = it
                    }
            }
        }
    }
}