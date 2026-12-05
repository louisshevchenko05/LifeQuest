package com.example.lifequest.model

enum class QuestType(
    val displayName: String
) {

    DAILY("Daily"),

    WEEKLY("Weekly"),

    MAIN("Main"),

    SIDE("Side");

    override fun toString(): String {
        return displayName
    }
}