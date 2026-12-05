package com.example.lifequest.logic

import com.example.lifequest.model.QuestType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

object RecurrenceCalculator {

    fun isRecurring(type: QuestType): Boolean {

        return type == QuestType.DAILY ||
                type == QuestType.WEEKLY
    }

    fun getWeekStart(date: LocalDate): LocalDate {

        return date.with(
            TemporalAdjusters.previousOrSame(
                DayOfWeek.MONDAY
            )
        )
    }

    fun getWeekEnd(date: LocalDate): LocalDate {

        return getWeekStart(date).plusDays(6)
    }

    fun getPeriodKey(
        type: QuestType,
        date: LocalDate = LocalDate.now()
    ): String? {

        return when (type) {

            QuestType.DAILY ->
                date.toString()

            QuestType.WEEKLY ->
                getWeekStart(date).toString()

            else -> null
        }
    }

    fun getDeadline(
        type: QuestType,
        date: LocalDate = LocalDate.now()
    ): String? {

        return when (type) {

            QuestType.DAILY ->
                date.toString()

            QuestType.WEEKLY ->
                getWeekEnd(date).toString()

            else -> null
        }
    }

    fun getNextReset(
        type: QuestType,
        date: LocalDate = LocalDate.now()
    ): LocalDate? {

        return when (type) {

            QuestType.DAILY ->
                date.plusDays(1)

            QuestType.WEEKLY ->
                getWeekStart(date).plusWeeks(1)

            else -> null
        }
    }

    fun getRewardKey(
        questId: String,
        type: QuestType,
        periodKey: String?
    ): String {

        return when (type) {

            QuestType.DAILY ->
                "$questId:daily:${requireNotNull(periodKey)}"

            QuestType.WEEKLY ->
                "$questId:week:${requireNotNull(periodKey)}"

            else -> questId
        }
    }
}