package com.example.lifequest.data

import android.content.Context
import androidx.room.withTransaction
import com.example.lifequest.data.database.LifeQuestDatabase
import com.example.lifequest.model.ActivityHistoryItem
import com.example.lifequest.model.ChartEntry
import com.example.lifequest.model.ProductivityStatistics
import com.example.lifequest.model.StatisticsPeriod
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

class StatisticsManager(context: Context) {

    private val database =
        LifeQuestDatabase.getDatabase(context)

    private val historyDao =
        database.questHistoryDao()

    private val bossDao =
        database.bossBattleDao()

    private val rouletteDao =
        database.rouletteAcceptanceDao()

    suspend fun getStatistics(
        period: StatisticsPeriod
    ): ProductivityStatistics {

        return database.withTransaction {

            val zone = ZoneId.systemDefault()

            val today = LocalDate.now(zone)

            fun toDate(timestamp: Long): LocalDate {

                return Instant.ofEpochMilli(timestamp)
                    .atZone(zone)
                    .toLocalDate()
            }

            val allQuests =
                historyDao.getAllHistory().filter {

                    !toDate(it.completedAt).isAfter(today)
                }

            val allBattles =
                bossDao.getAllBattles().filter {

                    !toDate(it.completedAt).isAfter(today)
                }

            val earliestQuest =
                allQuests.minOfOrNull {
                    toDate(it.completedAt)
                }

            val earliestBattle =
                allBattles.minOfOrNull {
                    toDate(it.completedAt)
                }

            val earliestDate =
                listOfNotNull(
                    earliestQuest,
                    earliestBattle
                ).minOrNull() ?: today

            val startDate =
                period.days?.let {

                    today.minusDays(it.toLong() - 1)

                } ?: earliestDate

            val quests =
                allQuests.filter {

                    !toDate(it.completedAt)
                        .isBefore(startDate)
                }

            val battles =
                allBattles.filter {

                    !toDate(it.completedAt)
                        .isBefore(startDate)
                }

            val rouletteIds =
                rouletteDao.getAcceptedQuestIds()
                    .toSet()

            val rouletteCompletions =
                quests.count {
                    it.questId in rouletteIds
                }

            val completionsByDate =
                quests.groupingBy {

                    toDate(it.completedAt)

                }.eachCount()

            val totalDays =
                ChronoUnit.DAYS.between(
                    startDate,
                    today
                ) + 1

            val dailyActivity =
                createActivityChart(
                    startDate,
                    totalDays,
                    completionsByDate
                )

            val categoryDistribution =
                quests.groupingBy {
                    it.category
                }.eachCount()
                    .map {

                        ChartEntry(
                            formatName(it.key),
                            it.value
                        )
                    }.sortedByDescending {
                        it.value
                    }

            val difficultyDistribution =
                quests.groupingBy {
                    it.difficulty
                }.eachCount()
                    .map {

                        ChartEntry(
                            formatName(it.key),
                            it.value
                        )
                    }.sortedByDescending {
                        it.value
                    }

            val attributeGrowth =
                quests.groupBy {
                    it.category
                }.map { (category, records) ->

                    ChartEntry(
                        formatName(category),
                        records.sumOf {
                            it.attributeEarned
                        }
                    )

                }.sortedByDescending {
                    it.value
                }

            val average =
                quests.size.toDouble() /
                        totalDays.coerceAtLeast(1)

            val victories =
                battles.count {
                    it.victory
                }

            val insights =
                mutableListOf<String>()

            if (quests.isEmpty()) {

                insights.add(
                    "Complete a quest to begin " +
                            "collecting productivity insights."
                )

            } else {

                val topCategory =
                    categoryDistribution.first()

                insights.add(
                    "Your most completed category is " +
                            "${topCategory.label}, with " +
                            "${topCategory.value} completions."
                )

                val busiestDate =
                    completionsByDate.maxByOrNull {
                        it.value
                    }

                if (busiestDate != null) {

                    val formatter =
                        DateTimeFormatter.ofPattern(
                            "MMM d, yyyy",
                            Locale.ENGLISH
                        )

                    insights.add(
                        "Your most productive date was " +
                                busiestDate.key.format(formatter) +
                                ", with ${busiestDate.value} quests."
                    )
                }

                insights.add(
                    "You were active on " +
                            "${completionsByDate.size} of " +
                            "$totalDays days."
                )

                insights.add(
                    "You completed an average of " +
                            String.format(
                                Locale.US,
                                "%.1f",
                                average
                            ) +
                            " quests per day."
                )
            }

            if (battles.isNotEmpty()) {

                val rate =
                    victories * 100.0 / battles.size

                insights.add(
                    "You won $victories of " +
                            "${battles.size} completed boss battles " +
                            "(${rate.toInt()}% win rate)."
                )
            }

            val questHistory =
                quests.map {

                    val source =
                        if (it.questId in rouletteIds) {
                            "Roulette"
                        } else {
                            formatName(it.type)
                        }

                    ActivityHistoryItem(
                        title = it.title,
                        subtitle =
                            "$source · " +
                                    formatName(it.category) +
                                    " · " +
                                    formatName(it.difficulty),
                        timestamp = it.completedAt,
                        xpEarned = it.xpEarned,
                        goldEarned = it.goldEarned,
                        isBossBattle = false
                    )
                }

            val bossHistory =
                battles.map {

                    val bossName =
                        BossCatalog.getById(it.bossId)
                            ?.name
                            ?: it.bossId

                    ActivityHistoryItem(
                        title = bossName,
                        subtitle =
                            if (it.victory) {
                                "Boss victory · ${it.turns} turns"
                            } else {
                                "Boss defeat · ${it.turns} turns"
                            },
                        timestamp = it.completedAt,
                        xpEarned = it.xpEarned,
                        goldEarned = it.goldEarned,
                        isBossBattle = true
                    )
                }

            ProductivityStatistics(

                completedQuests = quests.size,

                questXpEarned =
                    quests.sumOf {
                        it.xpEarned.toLong()
                    },

                questGoldEarned =
                    quests.sumOf {
                        it.goldEarned.toLong()
                    },

                activeDays = completionsByDate.size,

                averagePerDay = average,

                rouletteCompletions = rouletteCompletions,

                bossAttempts = battles.size,

                bossVictories = victories,

                bossXpEarned =
                    battles.sumOf {
                        it.xpEarned.toLong()
                    },

                bossGoldEarned =
                    battles.sumOf {
                        it.goldEarned.toLong()
                    },

                dailyActivity = dailyActivity,

                categoryDistribution =
                    categoryDistribution,

                difficultyDistribution =
                    difficultyDistribution,

                attributeGrowth = attributeGrowth,

                insights = insights,

                history =
                    (questHistory + bossHistory)
                        .sortedByDescending {
                            it.timestamp
                        }
            )
        }
    }

    private fun createActivityChart(
        startDate: LocalDate,
        totalDays: Long,
        completions: Map<LocalDate, Int>
    ): List<ChartEntry> {

        val bucketSize =
            ((totalDays + 29) / 30)
                .coerceAtLeast(1)

        val bucketCount =
            ((totalDays + bucketSize - 1) / bucketSize)
                .toInt()

        val counts =
            IntArray(bucketCount)

        completions.forEach { (date, count) ->

            val offset =
                ChronoUnit.DAYS.between(
                    startDate,
                    date
                )

            val index =
                (offset / bucketSize).toInt()

            if (index in counts.indices) {

                counts[index] += count
            }
        }

        val formatter =
            DateTimeFormatter.ofPattern(
                "M/d",
                Locale.ENGLISH
            )

        return counts.mapIndexed { index, count ->

            val date =
                startDate.plusDays(
                    index * bucketSize
                )

            ChartEntry(
                date.format(formatter),
                count
            )
        }
    }

    private fun formatName(value: String): String {

        return value.lowercase(Locale.ROOT)
            .replace('_', ' ')
            .replaceFirstChar {
                it.uppercase(Locale.ROOT)
            }
    }
}