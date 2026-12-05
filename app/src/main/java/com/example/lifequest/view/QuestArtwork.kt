package com.example.lifequest.view

import android.graphics.Color
import com.example.lifequest.R
import com.example.lifequest.model.QuestDifficulty

object QuestArtwork {

    fun getDifficultyBackground(
        difficulty: QuestDifficulty
    ): Int {

        return when (difficulty) {

            QuestDifficulty.EASY ->
                R.drawable.bg_difficulty_easy

            QuestDifficulty.MEDIUM ->
                R.drawable.bg_difficulty_medium

            QuestDifficulty.HARD ->
                R.drawable.bg_difficulty_hard

            QuestDifficulty.EPIC ->
                R.drawable.bg_difficulty_epic
        }
    }

    fun getDifficultyColor(
        difficulty: QuestDifficulty
    ): Int {

        return when (difficulty) {

            QuestDifficulty.EASY ->
                Color.parseColor("#85B77B")

            QuestDifficulty.MEDIUM ->
                Color.parseColor("#E8A65D")

            QuestDifficulty.HARD ->
                Color.parseColor("#C85555")

            QuestDifficulty.EPIC ->
                Color.parseColor("#A78BFA")
        }
    }

    fun getQuestBackground(
        isCompleted: Boolean
    ): Int {

        return if (isCompleted) {

            R.drawable.bg_quest_completed

        } else {

            R.drawable.bg_fantasy_panel_premium
        }
    }
}