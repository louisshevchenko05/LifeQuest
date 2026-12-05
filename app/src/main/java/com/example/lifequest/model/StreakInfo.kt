package com.example.lifequest.model

import java.time.LocalDate

data class StreakInfo(
    val currentStreak: Int,
    val longestStreak: Int,
    val activeDates: Set<LocalDate>,
    val today: LocalDate
)