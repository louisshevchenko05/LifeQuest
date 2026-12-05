package com.example.lifequest

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.lifequest.data.AchievementManager
import com.example.lifequest.data.StatisticsManager
import com.example.lifequest.model.AchievementProgress
import com.example.lifequest.model.ProductivityStatistics
import com.example.lifequest.model.StatisticsPeriod
import com.example.lifequest.model.StreakInfo
import com.example.lifequest.view.StatisticsRenderer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class StatsFragment :
    Fragment(R.layout.fragment_stats) {

    private lateinit var manager: AchievementManager

    private lateinit var statusSpinner: Spinner

    private lateinit var categorySpinner: Spinner

    private var achievements:
            List<AchievementProgress> = emptyList()

    private var refreshJob: Job? = null

    private lateinit var statisticsManager:
            StatisticsManager

    private lateinit var statisticsRenderer:
            StatisticsRenderer

    private var statisticsJob: Job? = null

    private var statisticsData:
            ProductivityStatistics? = null

    private var selectedSection = 0

    private var historyLimit = 50

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(
            view,
            savedInstanceState
        )

        manager =
            AchievementManager(requireContext())

        statusSpinner =
            view.findViewById(
                R.id.spinnerAchievementStatus
            )

        categorySpinner =
            view.findViewById(
                R.id.spinnerAchievementCategory
            )

        setupFilters()

        statisticsManager =
            StatisticsManager(requireContext())

        statisticsRenderer =
            StatisticsRenderer(requireContext())

        setupStatisticsNavigation(view)

        if (
            resources.configuration.smallestScreenWidthDp >= 600
        ) {

            val achievementContainer =
                view.findViewById<LinearLayout>(
                    R.id.layoutAchievementList
                )

            achievementContainer.addOnLayoutChangeListener {
                    _,
                    left,
                    _,
                    right,
                    _,
                    oldLeft,
                    _,
                    oldRight,
                    _ ->

                val newWidth = right - left

                val oldWidth = oldRight - oldLeft

                if (
                    newWidth > 0 &&
                    getAchievementColumnCount(newWidth) !=
                    getAchievementColumnCount(oldWidth)
                ) {

                    achievementContainer.post {

                        if (this.view === view) {

                            renderAchievements()
                        }
                    }
                }
            }
        }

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

                        refreshStats()
                    }
                }
            }
        }
    }

    override fun onResume() {

        super.onResume()

        refreshStats()
    }

    private fun setupFilters() {

        val statuses = listOf(
            "All Achievements",
            "Unlocked",
            "Locked"
        )

        val categories = listOf(
            "All Categories",
            "Quests",
            "Streaks",
            "Character",
            "Equipment",
            "Roulette",
            "Adventure"
        )

        val statusAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            statuses
        )

        statusAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        statusSpinner.adapter = statusAdapter

        val categoryAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categories
        )

        categoryAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        categorySpinner.adapter = categoryAdapter

        val listener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    renderAchievements()
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                    // No action required.
                }
            }

        statusSpinner.onItemSelectedListener =
            listener

        categorySpinner.onItemSelectedListener =
            listener
    }

    private fun refreshStats() {

        refreshStatistics()

        refreshJob?.cancel()

        refreshJob =
            viewLifecycleOwner.lifecycleScope.launch {

                try {

                    achievements =
                        manager.refreshAchievements()

                    val streak =
                        manager.getStreakInfo()

                    renderStreak(streak)

                    renderOverview()

                    renderAchievements()

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    android.util.Log.e(
                        "LifeQuestStats",
                        "Unable to load achievements",
                        e
                    )

                    Toast.makeText(
                        requireContext(),
                        "Unable to load statistics.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }

    private fun renderStreak(streak: StreakInfo) {

        val currentView = view ?: return

        val dayWord =
            if (streak.currentStreak == 1) {
                "day"
            } else {
                "days"
            }

        currentView.findViewById<TextView>(
            R.id.textCurrentStreak
        ).text =
            "${streak.currentStreak} $dayWord"

        currentView.findViewById<TextView>(
            R.id.textLongestStreak
        ).text =
            "Personal Best: ${streak.longestStreak} days"

        currentView.findViewById<TextView>(
            R.id.textStreakMessage
        ).text = when {

            streak.today in streak.activeDates ->
                "✓ Today's activity is recorded. Keep it up!"

            streak.currentStreak > 0 ->
                "Complete a quest today to maintain your streak."

            else ->
                "Complete a quest to begin a new streak."
        }

        renderCalendar(streak)
    }

    private fun renderCalendar(streak: StreakInfo) {

        val currentView = view ?: return

        val container =
            currentView.findViewById<LinearLayout>(
                R.id.layoutStreakCalendar
            )

        container.removeAllViews()

        val formatter =
            DateTimeFormatter.ofPattern(
                "EEE",
                Locale.ENGLISH
            )

        for (offset in 6 downTo 0) {

            val date =
                streak.today.minusDays(
                    offset.toLong()
                )

            val active =
                date in streak.activeDates

            val column =
                LinearLayout(requireContext()).apply {

                    orientation = LinearLayout.VERTICAL

                    gravity = Gravity.CENTER

                    layoutParams =
                        LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1f
                        )
                }

            val dayText =
                TextView(requireContext()).apply {

                    text = date.format(formatter)

                    textSize = 11f

                    gravity = Gravity.CENTER

                    setTextColor(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.text_secondary
                        )
                    )
                }

            val marker =
                TextView(requireContext()).apply {

                    text = if (active) "✓" else "–"

                    textSize = 20f

                    gravity = Gravity.CENTER

                    val isTablet =
                        resources.configuration.smallestScreenWidthDp >= 600

                    layoutParams =
                        LinearLayout.LayoutParams(
                            if (isTablet) {
                                LinearLayout.LayoutParams.MATCH_PARENT
                            } else {
                                dp(34)
                            },
                            dp(34)
                        ).apply {

                            topMargin = dp(6)

                            if (isTablet) {

                                marginStart = dp(2)

                                marginEnd = dp(2)
                            }
                        }

                    setBackgroundResource(
                        R.drawable.bg_hero_portrait
                    )

                    setTextColor(
                        ContextCompat.getColor(
                            requireContext(),

                            if (active)
                                R.color.success_green
                            else
                                R.color.text_secondary
                        )
                    )

                    contentDescription =
                        "$date: " +
                                if (active) {
                                    "Quest completed"
                                } else {
                                    "No completion recorded"
                                }
                }

            val dateText =
                TextView(requireContext()).apply {

                    text = date.dayOfMonth.toString()

                    textSize = 11f

                    gravity = Gravity.CENTER

                    setPadding(0, dp(4), 0, 0)

                    setTextColor(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.text_secondary
                        )
                    )
                }

            column.addView(dayText)

            column.addView(marker)

            column.addView(dateText)

            container.addView(column)
        }
    }

    private fun renderOverview() {

        val currentView = view ?: return

        val unlocked =
            achievements.count {
                it.isUnlocked
            }

        val total = achievements.size

        currentView.findViewById<TextView>(
            R.id.textAchievementCount
        ).text =
            "$unlocked / $total achievements unlocked"

        currentView.findViewById<ProgressBar>(
            R.id.progressAchievements
        ).apply {

            max = maxOf(total, 1)

            progress = unlocked
        }
    }

    private fun getAchievementColumnCount(
        availableWidth: Int
    ): Int {

        val isTablet =
            resources.configuration.smallestScreenWidthDp >= 600

        if (!isTablet) return 2

        val minimumCardWidth =
            dp(200).coerceAtLeast(1)

        return (availableWidth / minimumCardWidth)
            .coerceIn(1, 3)
    }

    private fun renderAchievements() {

        val currentView = view ?: return

        val container =
            currentView.findViewById<LinearLayout>(
                R.id.layoutAchievementList
            )

        container.removeAllViews()

        val category =
            categorySpinner.selectedItem?.toString()

        val filtered =
            achievements.filter { item ->

                val statusMatches =
                    when (statusSpinner.selectedItemPosition) {

                        1 -> item.isUnlocked

                        2 -> !item.isUnlocked

                        else -> true
                    }

                val categoryMatches =
                    categorySpinner.selectedItemPosition <= 0 ||
                            item.achievement.category == category

                statusMatches && categoryMatches

            }.sortedWith(
                compareByDescending<AchievementProgress> {
                    it.isUnlocked
                }.thenByDescending {
                    it.progressPercent
                }
            )

        currentView.findViewById<TextView>(
            R.id.textAchievementEmpty
        ).visibility =
            if (filtered.isEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }

        val columnCount =
            getAchievementColumnCount(container.width)

        filtered.chunked(columnCount).forEach { pair ->

            val row =
                LinearLayout(requireContext()).apply {

                    orientation = LinearLayout.HORIZONTAL

                    layoutParams =
                        LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                }

            pair.forEach { item ->

                val card =
                    createAchievementCard(
                        row,
                        item
                    )

                row.addView(card)
            }

            repeat(columnCount - pair.size) {

                val spacer = View(requireContext())

                spacer.layoutParams =
                    LinearLayout.LayoutParams(
                        0,
                        1,
                        1f
                    ).apply {
                        setMargins(dp(4), 0, dp(4), 0)
                    }

                row.addView(spacer)
            }

            container.addView(row)
        }
    }

    private fun createAchievementCard(
        parent: LinearLayout,
        item: AchievementProgress
    ): View {

        val card = layoutInflater.inflate(
            R.layout.item_achievement,
            parent,
            false
        )

        card.layoutParams =
            LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {

                setMargins(
                    dp(4),
                    dp(4),
                    dp(4),
                    dp(8)
                )
            }

        card.findViewById<TextView>(
            R.id.textAchievementSymbol
        ).text =
            if (item.isUnlocked) {
                item.achievement.symbol
            } else {
                "🔒"
            }

        card.findViewById<TextView>(
            R.id.textAchievementName
        ).text = item.achievement.name

        card.findViewById<TextView>(
            R.id.textAchievementDescription
        ).text = item.achievement.description

        val status =
            card.findViewById<TextView>(
                R.id.textAchievementStatus
            )

        status.text =
            if (item.isUnlocked) {

                "✓ Unlocked"

            } else {

                "${item.displayProgress} / " +
                        item.achievement.target
            }

        status.setTextColor(
            ContextCompat.getColor(
                requireContext(),

                if (item.isUnlocked)
                    R.color.success_green
                else
                    R.color.text_secondary
            )
        )

        card.findViewById<ProgressBar>(
            R.id.progressAchievement
        ).progress = item.progressPercent

        val date =
            item.unlockedAt?.let {

                Instant.ofEpochMilli(it)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                    .format(
                        DateTimeFormatter.ofPattern(
                            "MMM d, yyyy",
                            Locale.ENGLISH
                        )
                    )
            }

        card.findViewById<TextView>(
            R.id.textAchievementDate
        ).text =
            if (date != null) {
                "Unlocked $date"
            } else {
                "Not yet unlocked"
            }

        card.alpha =
            if (item.isUnlocked) 1f else 0.8f

        return card
    }

    private fun dp(value: Int): Int {

        return (
                value * resources.displayMetrics.density
                ).toInt()
    }

    override fun onDestroyView() {

        refreshJob?.cancel()

        statisticsJob?.cancel()

        statisticsData = null

        super.onDestroyView()
    }

    private fun setupStatisticsNavigation(
        view: View
    ) {

        val periodSpinner =
            view.findViewById<Spinner>(
                R.id.spinnerStatisticsPeriod
            )

        val historySpinner =
            view.findViewById<Spinner>(
                R.id.spinnerStatisticsHistoryType
            )

        val periods =
            StatisticsPeriod.values().toList()

        val periodAdapter =
            ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                periods
            )

        periodAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        periodSpinner.adapter = periodAdapter

        val historyAdapter =
            ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                listOf(
                    "All Activities",
                    "Quest Completions",
                    "Boss Battles"
                )
            )

        historyAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        historySpinner.adapter = historyAdapter

        view.findViewById<Button>(
            R.id.buttonStatsOverview
        ).setOnClickListener {

            selectStatisticsSection(0)
        }

        view.findViewById<Button>(
            R.id.buttonStatsAchievements
        ).setOnClickListener {

            selectStatisticsSection(1)
        }

        view.findViewById<Button>(
            R.id.buttonStatsHistory
        ).setOnClickListener {

            selectStatisticsSection(2)
        }

        periodSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    historyLimit = 50

                    refreshStatistics()
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                    // No action required.
                }
            }

        historySpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    historyLimit = 50

                    renderStatisticsSection()
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                    // No action required.
                }
            }

        selectStatisticsSection(selectedSection)
    }

    private fun selectStatisticsSection(
        section: Int
    ) {

        val currentView = view ?: return

        selectedSection = section

        currentView.findViewById<View>(
            R.id.layoutStatisticsOverview
        ).visibility =
            if (section == 0) {
                View.VISIBLE
            } else {
                View.GONE
            }

        currentView.findViewById<View>(
            R.id.layoutStatisticsAchievements
        ).visibility =
            if (section == 1) {
                View.VISIBLE
            } else {
                View.GONE
            }

        currentView.findViewById<View>(
            R.id.layoutStatisticsHistory
        ).visibility =
            if (section == 2) {
                View.VISIBLE
            } else {
                View.GONE
            }

        currentView.findViewById<View>(
            R.id.spinnerStatisticsPeriod
        ).visibility =
            if (section == 1) {
                View.GONE
            } else {
                View.VISIBLE
            }

        currentView.findViewById<View>(
            R.id.spinnerStatisticsHistoryType
        ).visibility =
            if (section == 2) {
                View.VISIBLE
            } else {
                View.GONE
            }

        val buttonIds = listOf(
            R.id.buttonStatsOverview,
            R.id.buttonStatsAchievements,
            R.id.buttonStatsHistory
        )

        buttonIds.forEachIndexed { index, buttonId ->

            val button =
                currentView.findViewById<Button>(
                    buttonId
                )

            val selected = index == section

            button.backgroundTintList =
                ColorStateList.valueOf(
                    ContextCompat.getColor(
                        requireContext(),
                        if (selected) {
                            R.color.primary_gold
                        } else {
                            R.color.surface_light
                        }
                    )
                )

            button.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    if (selected) {
                        R.color.background_dark
                    } else {
                        R.color.text_secondary
                    }
                )
            )
        }

        renderStatisticsSection()
    }

    private fun refreshStatistics() {

        val currentView = view ?: return

        val periodSpinner =
            currentView.findViewById<Spinner>(
                R.id.spinnerStatisticsPeriod
            )

        val period =
            periodSpinner.selectedItem
                    as? StatisticsPeriod
                ?: StatisticsPeriod.LAST_7_DAYS

        statisticsJob?.cancel()

        statisticsData = null

        val overview =
            currentView.findViewById<LinearLayout>(
                R.id.layoutStatisticsOverview
            )

        val history =
            currentView.findViewById<LinearLayout>(
                R.id.layoutStatisticsHistory
            )

        overview.removeAllViews()

        history.removeAllViews()

        overview.addView(
            TextView(requireContext()).apply {

                text = "Loading statistics..."

                setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.text_secondary
                    )
                )
            }
        )

        history.addView(
            TextView(requireContext()).apply {

                text = "Loading activity history..."

                setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.text_secondary
                    )
                )
            }
        )

        statisticsJob =
            viewLifecycleOwner.lifecycleScope.launch {

                try {

                    statisticsData =
                        statisticsManager.getStatistics(
                            period
                        )

                    renderStatisticsSection()

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    android.util.Log.e(
                        "LifeQuestStatistics",
                        "Unable to calculate statistics",
                        e
                    )

                    listOf(overview, history).forEach {

                        it.removeAllViews()

                        it.addView(
                            TextView(requireContext()).apply {

                                text =
                                    "Unable to load statistics. " +
                                            "Try reopening this tab."

                                setTextColor(
                                    ContextCompat.getColor(
                                        requireContext(),
                                        R.color.text_secondary
                                    )
                                )
                            }
                        )
                    }
                }
            }
    }

    private fun renderStatisticsSection() {

        val currentView = view ?: return

        val stats = statisticsData ?: return

        when (selectedSection) {

            0 -> {

                val container =
                    currentView.findViewById<LinearLayout>(
                        R.id.layoutStatisticsOverview
                    )

                statisticsRenderer.renderOverview(
                    container,
                    stats
                )
            }

            1 -> {

                // Existing Step 13 achievement views
                // are already managed by refreshStats().
            }

            2 -> {

                val container =
                    currentView.findViewById<LinearLayout>(
                        R.id.layoutStatisticsHistory
                    )

                val filter =
                    currentView.findViewById<Spinner>(
                        R.id.spinnerStatisticsHistoryType
                    ).selectedItemPosition

                statisticsRenderer.renderHistory(
                    container = container,
                    stats = stats,
                    filter = filter,
                    limit = historyLimit,
                    onLoadMore = {

                        historyLimit += 50

                        renderStatisticsSection()
                    }
                )
            }
        }
    }
}