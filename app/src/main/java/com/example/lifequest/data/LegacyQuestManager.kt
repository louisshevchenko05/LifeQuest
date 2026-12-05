package com.example.lifequest.data

import android.content.Context
import com.example.lifequest.model.Quest
import com.example.lifequest.model.QuestCategory
import com.example.lifequest.model.QuestDifficulty
import com.example.lifequest.model.QuestType
import com.example.lifequest.model.RewardResult
import org.json.JSONArray
import org.json.JSONObject

class LegacyQuestManager(context: Context) {

    private val appContext =
        context.applicationContext

    private val preferences =
        context.getSharedPreferences(
            "lifequest_quests",
            Context.MODE_PRIVATE
        )

    fun getAllQuests(): List<Quest> {

        val jsonString =
            preferences.getString("quests", "[]") ?: "[]"

        val jsonArray = JSONArray(jsonString)

        val quests = mutableListOf<Quest>()

        for (i in 0 until jsonArray.length()) {

            val obj = jsonArray.getJSONObject(i)

            val quest = Quest(

                id = obj.getString("id"),

                title = obj.getString("title"),

                description = obj.optString("description"),

                category = QuestCategory.valueOf(
                    obj.getString("category")
                ),

                difficulty = QuestDifficulty.valueOf(
                    obj.getString("difficulty")
                ),

                type = QuestType.valueOf(
                    obj.getString("type")
                ),

                deadline =
                    if (obj.isNull("deadline")) null
                    else obj.getString("deadline"),

                isCompleted =
                    obj.getBoolean("isCompleted"),

                createdAt =
                    obj.getLong("createdAt"),

                completedAt =
                    if (obj.isNull("completedAt")) null
                    else obj.getLong("completedAt"),

                rewardClaimed =
                    obj.optBoolean("rewardClaimed", false)
            )

            quests.add(quest)
        }

        return quests
    }

    private fun saveAllQuests(quests: List<Quest>) {

        val jsonArray = JSONArray()

        quests.forEach { quest ->

            val obj = JSONObject()

            obj.put("id", quest.id)
            obj.put("title", quest.title)
            obj.put("description", quest.description)
            obj.put("category", quest.category.name)
            obj.put("difficulty", quest.difficulty.name)
            obj.put("type", quest.type.name)

            obj.put(
                "deadline",
                quest.deadline ?: JSONObject.NULL
            )

            obj.put("isCompleted", quest.isCompleted)
            obj.put("createdAt", quest.createdAt)
            obj.put("rewardClaimed", quest.rewardClaimed)

            obj.put(
                "completedAt",
                quest.completedAt ?: JSONObject.NULL
            )

            jsonArray.put(obj)
        }

        preferences.edit()
            .putString("quests", jsonArray.toString())
            .apply()
    }

    fun addQuest(quest: Quest) {

        val quests = getAllQuests().toMutableList()

        quests.add(quest)

        saveAllQuests(quests)
    }

    fun updateQuest(updatedQuest: Quest) {

        val quests = getAllQuests().toMutableList()

        val index = quests.indexOfFirst {
            it.id == updatedQuest.id
        }

        if (index != -1) {

            quests[index] = updatedQuest

            saveAllQuests(quests)
        }
    }

    fun deleteQuest(questId: String) {

        val quests = getAllQuests().filter {
            it.id != questId
        }

        saveAllQuests(quests)
    }

    fun setQuestCompleted(

        questId: String,

        completed: Boolean

    ): RewardResult? {

        val quest = getAllQuests().find {
            it.id == questId
        } ?: return null

        // Ignore unnecessary status changes.

        if (quest.isCompleted == completed) return null

        val heroManager = LegacyHeroManager(appContext)

        var rewardResult: RewardResult? = null

        if (
            completed &&
            !quest.rewardClaimed &&
            !heroManager.hasClaimedReward(quest.id)
        ) {

            rewardResult =
                heroManager.claimQuestReward(quest)
        }

        val hasClaimed =
            quest.rewardClaimed ||
                    heroManager.hasClaimedReward(quest.id)

        val updatedQuest = quest.copy(

            isCompleted = completed,

            completedAt =
                if (completed) System.currentTimeMillis()
                else null,

            rewardClaimed = hasClaimed
        )

        updateQuest(updatedQuest)

        return rewardResult
    }

    fun getTodayQuests(): List<Quest> {

        return getAllQuests().filter {
            it.isDueToday()
        }
    }
}