package com.example.lifequest.logic

import com.example.lifequest.model.StreakInfo
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

object StreakCalculator {

    fun calculate(
        completionTimes: List<Long>,
        today: LocalDate = LocalDate.now(),
        zone: ZoneId = ZoneId.systemDefault()
    ): StreakInfo {

        val activeDates = completionTimes.map {

            Instant.ofEpochMilli(it)
                .atZone(zone)
                .toLocalDate()

        }.filter {

            !it.isAfter(today)

        }.toSet()

        val sortedDates = activeDates.sorted()

        var longest = 0
        var running = 0
        var previousDate: LocalDate? = null

        sortedDates.forEach { date ->

            running =
                if (previousDate?.plusDays(1) == date) {
                    running + 1
                } else {
                    1
                }

            longest = maxOf(longest, running)

            previousDate = date
        }

        var current = 0

        var cursor =
            if (today in activeDates) {
                today
            } else {
                today.minusDays(1)
            }

        while (cursor in activeDates) {

            current++

            cursor = cursor.minusDays(1)
        }

        return StreakInfo(
            currentStreak = current,
            longestStreak = longest,
            activeDates = activeDates,
            today = today
        )
    }
}