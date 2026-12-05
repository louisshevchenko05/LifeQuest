package com.example.lifequest.model

enum class StatisticsPeriod(
    val displayName: String,
    val days: Int?
) {

    LAST_7_DAYS("Last 7 Days", 7),

    LAST_30_DAYS("Last 30 Days", 30),

    ALL_TIME("All Time", null);

    override fun toString(): String {
        return displayName
    }
}