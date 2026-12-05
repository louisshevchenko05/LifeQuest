package com.example.lifequest.model

data class ReminderSettings(

    val enabled: Boolean = false,

    val dailyEnabled: Boolean = true,

    val deadlineEnabled: Boolean = true,

    val streakEnabled: Boolean = true,

    val rouletteEnabled: Boolean = false,

    val dailyHour: Int = 9,

    val dailyMinute: Int = 0
)