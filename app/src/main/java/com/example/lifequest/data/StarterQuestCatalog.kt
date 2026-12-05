package com.example.lifequest.data

import com.example.lifequest.model.QuestCategory
import com.example.lifequest.model.QuestDifficulty
import com.example.lifequest.model.RouletteSuggestion

object StarterQuestCatalog {

    val items = listOf(

        RouletteSuggestion(
            "Do a short workout",
            "Complete a comfortable exercise routine.",
            QuestCategory.STRENGTH,
            QuestDifficulty.EASY
        ),

        RouletteSuggestion(
            "Practice a skill",
            "Spend 30 minutes practicing a skill.",
            QuestCategory.KNOWLEDGE,
            QuestDifficulty.MEDIUM
        ),

        RouletteSuggestion(
            "Read 10 pages",
            "Read a book of your choice.",
            QuestCategory.KNOWLEDGE,
            QuestDifficulty.EASY
        ),

        RouletteSuggestion(
            "Organize your desk",
            "Tidy your workspace and remove clutter.",
            QuestCategory.DISCIPLINE,
            QuestDifficulty.EASY
        ),

        RouletteSuggestion(
            "Plan tomorrow",
            "Write down tomorrow's priorities.",
            QuestCategory.DISCIPLINE,
            QuestDifficulty.EASY
        ),

        RouletteSuggestion(
            "Take a short walk",
            "Enjoy a comfortable walk.",
            QuestCategory.ENDURANCE,
            QuestDifficulty.EASY
        ),

        RouletteSuggestion(
            "Go for a longer walk",
            "Spend some time walking outdoors.",
            QuestCategory.ENDURANCE,
            QuestDifficulty.MEDIUM
        ),

        RouletteSuggestion(
            "Prepare a healthy meal",
            "Prepare a nutritious meal for yourself.",
            QuestCategory.VITALITY,
            QuestDifficulty.MEDIUM
        ),

        RouletteSuggestion(
            "Take a relaxation break",
            "Spend 10 minutes resting without distractions.",
            QuestCategory.VITALITY,
            QuestDifficulty.EASY
        ),

        RouletteSuggestion(
            "Draw something",
            "Create a small drawing or sketch.",
            QuestCategory.CREATIVITY,
            QuestDifficulty.EASY
        ),

        RouletteSuggestion(
            "Work on a creative project",
            "Spend 30 minutes developing an idea.",
            QuestCategory.CREATIVITY,
            QuestDifficulty.MEDIUM
        ),

        RouletteSuggestion(
            "Work on a personal project",
            "Complete a focused project session.",
            QuestCategory.CREATIVITY,
            QuestDifficulty.HARD
        )
    )
}