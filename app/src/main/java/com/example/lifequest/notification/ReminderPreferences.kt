package com.example.lifequest.notification

import android.content.Context
import com.example.lifequest.model.ReminderSettings
import java.time.LocalDate

class ReminderPreferences(context: Context) {

    private val preferences =
        context.applicationContext.getSharedPreferences(
            "lifequest_reminders",
            Context.MODE_PRIVATE
        )

    fun getSettings(): ReminderSettings {

        return ReminderSettings(

            enabled =
                preferences.getBoolean(
                    "enabled", false
                ),

            dailyEnabled =
                preferences.getBoolean(
                    "daily_enabled", true
                ),

            deadlineEnabled =
                preferences.getBoolean(
                    "deadline_enabled", true
                ),

            streakEnabled =
                preferences.getBoolean(
                    "streak_enabled", true
                ),

            rouletteEnabled =
                preferences.getBoolean(
                    "roulette_enabled", false
                ),

            dailyHour =
                preferences.getInt(
                    "daily_hour", 9
                ),

            dailyMinute =
                preferences.getInt(
                    "daily_minute", 0
                )
        )
    }

    fun saveSettings(settings: ReminderSettings) {

        preferences.edit()

            .putBoolean(
                "enabled",
                settings.enabled
            )

            .putBoolean(
                "daily_enabled",
                settings.dailyEnabled
            )

            .putBoolean(
                "deadline_enabled",
                settings.deadlineEnabled
            )

            .putBoolean(
                "streak_enabled",
                settings.streakEnabled
            )

            .putBoolean(
                "roulette_enabled",
                settings.rouletteEnabled
            )

            .putInt(
                "daily_hour",
                settings.dailyHour
            )

            .putInt(
                "daily_minute",
                settings.dailyMinute
            )

            .apply()
    }

    fun wasSentToday(
        type: String,
        today: LocalDate = LocalDate.now()
    ): Boolean {

        return preferences.getString(
            "last_sent_$type",
            null
        ) == today.toString()
    }

    fun markSent(
        type: String,
        today: LocalDate = LocalDate.now()
    ) {

        preferences.edit()

            .putString(
                "last_sent_$type",
                today.toString()
            )

            .commit()
    }
}