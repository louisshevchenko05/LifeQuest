package com.example.lifequest.model

data class ChartEntry(
    val label: String,
    val value: Int
)

data class ActivityHistoryItem(
    val title: String,
    val subtitle: String,
    val timestamp: Long,
    val xpEarned: Int,
    val goldEarned: Int,
    val isBossBattle: Boolean
)

data class ProductivityStatistics(

    val completedQuests: Int,

    val questXpEarned: Long,

    val questGoldEarned: Long,

    val activeDays: Int,

    val averagePerDay: Double,

    val rouletteCompletions: Int,

    val bossAttempts: Int,

    val bossVictories: Int,

    val bossXpEarned: Long,

    val bossGoldEarned: Long,

    val dailyActivity: List<ChartEntry>,

    val categoryDistribution: List<ChartEntry>,

    val difficultyDistribution: List<ChartEntry>,

    val attributeGrowth: List<ChartEntry>,

    val insights: List<String>,

    val history: List<ActivityHistoryItem>

) {

    val bossDefeats: Int
        get() = bossAttempts - bossVictories

    val bossWinRate: Double
        get() =
            if (bossAttempts == 0) {
                0.0
            } else {
                bossVictories * 100.0 / bossAttempts
            }
}