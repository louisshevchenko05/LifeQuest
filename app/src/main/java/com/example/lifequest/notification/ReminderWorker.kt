package com.example.lifequest.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.lifequest.data.AchievementManager
import com.example.lifequest.data.HeroManager
import com.example.lifequest.data.QuestManager
import com.example.lifequest.data.RouletteManager
import com.example.lifequest.model.QuestType
import kotlinx.coroutines.CancellationException
import java.time.LocalDate
import java.time.LocalTime

class ReminderWorker(
    context: Context,
    parameters: WorkerParameters
) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {

        val context = applicationContext

        val preferences =
            ReminderPreferences(context)

        val settings =
            preferences.getSettings()

        if (!settings.enabled) {
            return Result.success()
        }

        if (!NotificationHelper.hasPermission(context)) {
            return Result.success()
        }

        return try {

            val hero =
                HeroManager(context).getHero()

            if (hero == null) {
                return Result.success()
            }

            val today = LocalDate.now()

            val now = LocalTime.now()

            val tomorrow =
                today.plusDays(1)

            val quests =
                QuestManager(context).getAllQuests()

            val activeQuests =
                quests.filter {
                    !it.isCompleted
                }

            fun sendOnce(
                type: String,
                notificationId: Int,
                channelId: String,
                title: String,
                message: String,
                openRoulette: Boolean = false
            ) {

                if (
                    preferences.wasSentToday(
                        type,
                        today
                    )
                ) {

                    return
                }

                if (!preferences.getSettings().enabled) {
                    return
                }

                val sent =
                    NotificationHelper.showNotification(

                        context = context,

                        notificationId = notificationId,

                        channelId = channelId,

                        title = title,

                        message = message,

                        openRoulette = openRoulette
                    )

                if (sent) {

                    preferences.markSent(
                        type,
                        today
                    )
                }
            }

            // DAILY QUEST REMINDER

            val dailyTime = LocalTime.of(
                settings.dailyHour,
                settings.dailyMinute
            )

            if (
                settings.dailyEnabled &&
                !now.isBefore(dailyTime)
            ) {

                val dailyQuests =
                    activeQuests.filter {

                        it.type == QuestType.DAILY
                    }

                if (dailyQuests.isNotEmpty()) {

                    sendOnce(
                        type = "daily",
                        notificationId = 101,
                        channelId =
                            NotificationHelper.QUEST_CHANNEL,
                        title = "A New Day Begins!",
                        message =
                            "You have ${dailyQuests.size} " +
                                    "unfinished daily quest(s). " +
                                    "Your adventure awaits!"
                    )
                }
            }

            // UPCOMING DEADLINES

            if (
                settings.deadlineEnabled &&
                !now.isBefore(LocalTime.of(12, 0))
            ) {

                val upcoming =
                    activeQuests.filter { quest ->

                        val deadline =
                            quest.deadline?.let {

                                runCatching {
                                    LocalDate.parse(it)
                                }.getOrNull()
                            }

                        val oneTimeQuest =
                            quest.type == QuestType.MAIN ||
                                    quest.type == QuestType.SIDE

                        oneTimeQuest &&
                                (
                                        deadline == today ||
                                                deadline == tomorrow
                                        )
                    }.sortedBy {
                        it.deadline
                    }

                if (upcoming.isNotEmpty()) {

                    val first = upcoming.first()

                    val dueText =
                        if (
                            first.deadline ==
                            today.toString()
                        ) {

                            "today"

                        } else {

                            "tomorrow"
                        }

                    val additional =
                        if (upcoming.size > 1) {

                            " ${upcoming.size - 1} other " +
                                    "quest(s) also have upcoming deadlines."

                        } else {

                            ""
                        }

                    sendOnce(
                        type = "deadline",
                        notificationId = 102,
                        channelId =
                            NotificationHelper.QUEST_CHANNEL,
                        title = "Quest Deadline Approaching",
                        message =
                            "${first.title} is due $dueText." +
                                    additional
                    )
                }
            }

            // STREAK PROTECTION

            if (
                settings.streakEnabled &&
                !now.isBefore(LocalTime.of(20, 0)) &&
                !preferences.wasSentToday("streak", today)
            ) {

                val streak =
                    AchievementManager(context)
                        .getStreakInfo()

                val completedToday =
                    today in streak.activeDates

                if (
                    streak.currentStreak > 0 &&
                    !completedToday
                ) {

                    sendOnce(
                        type = "streak",
                        notificationId = 103,
                        channelId =
                            NotificationHelper.STREAK_CHANNEL,
                        title = "Keep Your Streak Alive!",
                        message =
                            "Complete a quest today to " +
                                    "maintain your " +
                                    "${streak.currentStreak}-day streak."
                    )
                }
            }

            // QUEST ROULETTE

            if (
                settings.rouletteEnabled &&
                !now.isBefore(LocalTime.of(17, 0)) &&
                activeQuests.isEmpty() &&
                !preferences.wasSentToday("roulette", today)
            ) {

                val suggestions =
                    RouletteManager(context)
                        .getSuggestions(
                            includeStarters = false
                        )

                if (suggestions.isNotEmpty()) {

                    sendOnce(
                        type = "roulette",
                        notificationId = 104,
                        channelId =
                            NotificationHelper.ROULETTE_CHANNEL,
                        title = "Let Fate Decide!",
                        message =
                            "Ready for another challenge? " +
                                    "Try Quest Roulette!",
                        openRoulette = true
                    )
                }
            }

            Result.success()

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            android.util.Log.e(
                "LifeQuestReminder",
                "Reminder check failed",
                e
            )

            Result.retry()
        }
    }
}