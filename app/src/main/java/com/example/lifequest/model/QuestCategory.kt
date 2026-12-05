package com.example.lifequest.model

enum class QuestCategory(
    val displayName: String,
    val symbol: String
) {

    STRENGTH("Strength", "⚔️"),

    KNOWLEDGE("Knowledge", "📚"),

    DISCIPLINE("Discipline", "🧹"),

    ENDURANCE("Endurance", "🏃"),

    VITALITY("Vitality", "❤️"),

    CREATIVITY("Creativity", "🎨");

    override fun toString(): String {
        return "$symbol $displayName"
    }
}