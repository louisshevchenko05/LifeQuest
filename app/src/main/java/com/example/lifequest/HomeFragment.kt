package com.example.lifequest

import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.lifequest.data.AchievementManager
import com.example.lifequest.data.AdventureManager
import com.example.lifequest.data.BossCatalog
import com.example.lifequest.data.HeroManager
import com.example.lifequest.data.QuestManager
import com.example.lifequest.data.RegionCatalog
import com.example.lifequest.logic.RecurrenceCalculator
import com.example.lifequest.logic.RegionCalculator
import com.example.lifequest.model.Quest
import com.example.lifequest.model.QuestType
import com.example.lifequest.view.CharacterArtwork
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale


class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var heroManager: HeroManager
    private var refreshJob: Job? = null

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(view, savedInstanceState)

        heroManager = HeroManager(requireContext())

        displayDate(view)

        setupNavigation(view)
        viewLifecycleOwner.lifecycleScope.launch {

            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.RESUMED
            ) {

                var previousDate = LocalDate.now()

                while (true) {

                    delay(1000L)

                    val currentDate = LocalDate.now()

                    if (currentDate != previousDate) {

                        previousDate = currentDate

                        refreshJob?.cancel()

                        refreshJob =
                            viewLifecycleOwner.lifecycleScope.launch {

                                displayHero(view)

                                displayDate(view)

                                displayDailyQuests(view)

                                displayWeeklyQuests(view)

                                displayAdventure(view)

                                displayRegionProgress(view)

                                displayStreakProgress(view)
                            }
                    }
                }
            }
        }
    }

    override fun onResume() {

        super.onResume()

        val currentView = view ?: return

        refreshJob?.cancel()

        refreshJob =
            viewLifecycleOwner.lifecycleScope.launch {

                displayHero(currentView)

                displayDate(currentView)

                displayDailyQuests(currentView)

                displayWeeklyQuests(currentView)

                displayAdventure(currentView)

                displayRegionProgress(currentView)

                displayStreakProgress(currentView)
            }
    }

    private suspend fun displayHero(view: View) {

        val hero = heroManager.getHero() ?: return

        view.findViewById<ImageView>(
            R.id.imageHomeHeroPortrait
        ).setImageResource(
            CharacterArtwork.getPortrait(
                hero.heroClass
            )
        )

        view.findViewById<TextView>(
            R.id.textWelcome
        ).text = "Welcome, ${hero.name}!"

        view.findViewById<TextView>(
            R.id.textHomeHeroSymbol
        ).text = hero.heroClass.symbol

        view.findViewById<TextView>(
            R.id.textHomeHeroName
        ).text = hero.name

        view.findViewById<TextView>(
            R.id.textHomeHeroClass
        ).text =
            "${hero.heroClass.displayName} · Level ${hero.level}"

        view.findViewById<TextView>(
            R.id.textHomeXp
        ).text = "${hero.xp} / ${hero.requiredXp} XP"

        view.findViewById<TextView>(
            R.id.textHomeGold
        ).text = "🪙 ${hero.gold} Gold"

        val xpProgressBar =
            view.findViewById<ProgressBar>(
                R.id.progressHomeXp
            )

        xpProgressBar.max = hero.requiredXp

        xpProgressBar.progress = hero.xp
    }

    private fun displayDate(view: View) {

        val today = LocalDate.now()

        val formatter = DateTimeFormatter.ofPattern(
            "EEEE, MMMM d",
            Locale.ENGLISH
        )

        view.findViewById<TextView>(
            R.id.textTodayDate
        ).text = today.format(formatter)
    }

    private suspend fun displayDailyQuests(view: View) {

        val questManager = QuestManager(requireContext())

        val todayQuests =
            questManager.getTodayQuests().filter {

                it.type != QuestType.WEEKLY
            }

        val completedQuests = todayQuests.count {
            it.isCompleted
        }

        val totalQuests = todayQuests.size

        view.findViewById<TextView>(
            R.id.textDailyProgress
        ).text = "$completedQuests / $totalQuests"

        val progressBar =
            view.findViewById<ProgressBar>(
                R.id.progressDailyQuests
            )

        progressBar.max = 100

        progressBar.progress =
            if (totalQuests > 0) {

                completedQuests * 100 / totalQuests

            } else {

                0
            }

        val emptyLayout =
            view.findViewById<View>(
                R.id.layoutEmptyQuests
            )

        val questList =
            view.findViewById<LinearLayout>(
                R.id.layoutHomeQuestList
            )

        emptyLayout.visibility =
            if (totalQuests == 0) View.VISIBLE
            else View.GONE

        questList.visibility =
            if (totalQuests > 0) View.VISIBLE
            else View.GONE

        questList.removeAllViews()

        val sortedQuests = todayQuests.sortedWith(

            compareBy<Quest> {
                it.isCompleted
            }.thenByDescending {
                it.createdAt
            }
        )

        sortedQuests.take(3).forEach { quest ->

            val questText = TextView(requireContext())

            val symbol =
                if (quest.isCompleted) "✓"
                else quest.category.symbol

            questText.text =
                "$symbol  ${quest.title}"

            questText.textSize = 16f

            questText.setTextColor(
                ContextCompat.getColor(

                    requireContext(),

                    if (quest.isCompleted)
                        R.color.text_secondary
                    else
                        R.color.text_primary
                )
            )

            if (quest.isCompleted) {

                questText.paintFlags =
                    questText.paintFlags or
                            Paint.STRIKE_THRU_TEXT_FLAG
            }

            val padding =
                (12 * resources.displayMetrics.density)
                    .toInt()

            questText.setPadding(
                0,
                padding,
                0,
                padding
            )

            questList.addView(questText)
        }

        if (totalQuests > 3) {

            val moreText = TextView(requireContext())

            moreText.text =
                "+${totalQuests - 3} more quests"

            moreText.textSize = 13f

            moreText.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.primary_gold
                )
            )

            questList.addView(moreText)
        }
    }

    private fun displayAdventure(view: View) {

        // Temporary values until the Adventure system.

        view.findViewById<TextView>(
            R.id.textCurrentRegion
        ).text = "Starter Village"

        view.findViewById<TextView>(
            R.id.textRegionDescription
        ).text = "Your journey begins here."
    }

    private fun setupNavigation(view: View) {

        view.findViewById<Button>(
            R.id.buttonViewCharacter
        ).setOnClickListener {

            (activity as? MainActivity)
                ?.navigateToTab(R.id.nav_character)
        }

        view.findViewById<Button>(
            R.id.buttonOpenQuests
        ).setOnClickListener {

            (activity as? MainActivity)
                ?.navigateToTab(R.id.nav_quests)
        }

        view.findViewById<Button>(
            R.id.buttonOpenAdventure
        ).setOnClickListener {

            (activity as? MainActivity)
                ?.navigateToTab(R.id.nav_adventure)
        }

        view.findViewById<Button>(
            R.id.buttonSurpriseMe
        ).setOnClickListener {

            val intent = Intent(

                requireContext(),

                QuestRouletteActivity::class.java
            )

            intent.putExtra("auto_roll", true)

            startActivity(intent)
        }

        view.findViewById<Button>(
            R.id.buttonNotificationSettings
        ).setOnClickListener {

            val intent = Intent(

                requireContext(),

                NotificationSettingsActivity::class.java
            )

            startActivity(intent)
        }
    }

    private suspend fun displayWeeklyQuests(
        view: View
    ) {

        val questManager =
            QuestManager(requireContext())

        val weeklyQuests =
            questManager.getAllQuests().filter {

                it.type == QuestType.WEEKLY
            }

        val completedCount =
            weeklyQuests.count {
                it.isCompleted
            }

        val totalCount =
            weeklyQuests.size

        view.findViewById<TextView>(
            R.id.textWeeklyProgress
        ).text =
            "$completedCount / $totalCount"

        val progressBar =
            view.findViewById<ProgressBar>(
                R.id.progressWeeklyQuests
            )

        progressBar.max = 100

        progressBar.progress =
            if (totalCount > 0) {

                completedCount * 100 / totalCount

            } else {

                0
            }

        val today = LocalDate.now()

        val start =
            RecurrenceCalculator.getWeekStart(today)

        val end =
            RecurrenceCalculator.getWeekEnd(today)

        val formatter =
            DateTimeFormatter.ofPattern(
                "MMM d, yyyy",
                Locale.ENGLISH
            )

        view.findViewById<TextView>(
            R.id.textWeeklyDateRange
        ).text =
            "${start.format(formatter)} – " +
                    end.format(formatter)

        val container =
            view.findViewById<LinearLayout>(
                R.id.layoutHomeWeeklyQuestList
            )

        container.removeAllViews()

        view.findViewById<View>(
            R.id.textWeeklyEmpty
        ).visibility =
            if (weeklyQuests.isEmpty())
                View.VISIBLE
            else
                View.GONE

        val sortedQuests =
            weeklyQuests.sortedBy {
                it.isCompleted
            }

        sortedQuests.take(3).forEach { quest ->

            val questText =
                TextView(requireContext())

            val symbol =
                if (quest.isCompleted)
                    "✓"
                else
                    quest.category.symbol

            questText.text =
                "$symbol  ${quest.title}"

            questText.textSize = 16f

            questText.setTextColor(
                ContextCompat.getColor(
                    requireContext(),

                    if (quest.isCompleted)
                        R.color.text_secondary
                    else
                        R.color.text_primary
                )
            )

            if (quest.isCompleted) {

                questText.paintFlags =
                    questText.paintFlags or
                            Paint.STRIKE_THRU_TEXT_FLAG
            }

            val padding =
                (8 * resources.displayMetrics.density)
                    .toInt()

            questText.setPadding(
                0,
                padding,
                0,
                padding
            )

            container.addView(questText)
        }

        if (totalCount > 3) {

            val moreText =
                TextView(requireContext())

            moreText.text =
                "+${totalCount - 3} more weekly quests"

            moreText.textSize = 13f

            moreText.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.primary_gold
                )
            )

            container.addView(moreText)
        }
    }

    private suspend fun displayRegionProgress(
        view: View
    ) {

        val state =
            AdventureManager(requireContext())
                .getProgress() ?: return

        val region = state.currentRegion

        val defeatedCount =
            RegionCatalog.regions.count {

                state.isConquered(it)
            }

        val totalRegions =
            RegionCatalog.regions.size

        view.findViewById<TextView>(
            R.id.textHomeCurrentRegion
        ).text =
            "${region.symbol} ${region.name}"

        view.findViewById<TextView>(
            R.id.textHomeRegionProgress
        ).text =
            "Regions Unlocked: " +
                    "${state.unlockedRegionIds.size} / " +
                    "$totalRegions\n" +
                    "Guardians Defeated: " +
                    "$defeatedCount / $totalRegions"

        view.findViewById<ProgressBar>(
            R.id.progressHomeAdventure
        ).apply {

            max = totalRegions

            progress = defeatedCount
        }

        val nextRegion =
            RegionCatalog.regions.firstOrNull {

                !state.isConquered(it)
            }

        val objective =
            if (nextRegion == null) {

                "🏆 All guardians defeated!\n" +
                        "You have conquered the world of LifeQuest."

            } else {

                val requirements =
                    RegionCalculator.getMissingRequirements(
                        nextRegion,
                        state.heroLevel,
                        state.defeatedBossIds
                    )

                val boss =
                    BossCatalog.getById(
                        nextRegion.bossId
                    )

                when {

                    requirements.isNotEmpty() -> {

                        "Next Objective:\n" +
                                requirements.joinToString("\n")
                    }

                    boss != null &&
                            state.heroLevel < boss.requiredLevel -> {

                        "Next Objective:\n" +
                                "Reach Level ${boss.requiredLevel}"
                    }

                    !state.isCurrent(nextRegion) -> {

                        "Next Objective:\n" +
                                "Travel to ${nextRegion.name}"
                    }

                    else -> {

                        "Next Objective:\n" +
                                "Defeat ${boss?.name ?: "the guardian"}"
                    }
                }
            }

        view.findViewById<TextView>(
            R.id.textHomeNextObjective
        ).text = objective
    }
    private suspend fun displayStreakProgress(
        view: View
    ) {

        val manager =
            AchievementManager(requireContext())

        val achievements =
            manager.refreshAchievements()

        val streak =
            manager.getStreakInfo()

        val dayWord =
            if (streak.currentStreak == 1) {
                "day"
            } else {
                "days"
            }

        view.findViewById<TextView>(
            R.id.textHomeStreak
        ).text =
            "${streak.currentStreak} $dayWord"

        view.findViewById<TextView>(
            R.id.textHomeBestStreak
        ).text =
            "Personal Best: ${streak.longestStreak} days"

        view.findViewById<TextView>(
            R.id.textHomeStreakStatus
        ).text = when {

            streak.today in streak.activeDates ->
                "✓ Today's streak is secured!"

            streak.currentStreak > 0 ->
                "Complete a quest to keep your streak alive."

            else ->
                "Your next completed quest starts a new streak."
        }

        val unlocked =
            achievements.count {
                it.isUnlocked
            }

        view.findViewById<TextView>(
            R.id.textHomeAchievementCount
        ).text =
            "🏆 Achievements: $unlocked / ${achievements.size}"
    }
}