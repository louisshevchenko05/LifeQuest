package com.example.lifequest.view

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.lifequest.R
import com.example.lifequest.model.ChartEntry
import com.example.lifequest.model.ProductivityStatistics
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

class StatisticsRenderer(
    private val context: Context
) {

    private fun dp(value: Int): Int {

        return (
                value *
                        context.resources.displayMetrics.density
                ).toInt()
    }

    private fun color(resource: Int): Int {

        return ContextCompat.getColor(
            context,
            resource
        )
    }

    private fun text(
        value: String,
        size: Float = 14f,
        colorResource: Int = R.color.text_primary,
        bold: Boolean = false
    ): TextView {

        return TextView(context).apply {

            this.text = value

            textSize = size

            setTextColor(color(colorResource))

            if (bold) {

                setTypeface(
                    typeface,
                    Typeface.BOLD
                )
            }

            setPadding(
                0,
                dp(4),
                0,
                dp(4)
            )
        }
    }

    private fun isTablet(): Boolean {

        return context.resources.configuration
            .smallestScreenWidthDp >= 600
    }

    private fun useWidePanels(): Boolean {

        return isTablet() &&
                context.resources.configuration
                    .screenWidthDp >= 800
    }

    private fun createPanelRow(
        parent: LinearLayout
    ): LinearLayout {

        return LinearLayout(context).apply {

            orientation = LinearLayout.HORIZONTAL

            gravity = Gravity.TOP

            isBaselineAligned = false

            layoutParams =
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )

            parent.addView(this)
        }
    }

    private fun panel(
        parent: LinearLayout,
        title: String
    ): LinearLayout {

        return LinearLayout(context).apply {

            orientation = LinearLayout.VERTICAL

            val horizontalParent =
                parent.orientation == LinearLayout.HORIZONTAL

            layoutParams =
                if (horizontalParent) {

                    LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                    ).apply {

                        setMargins(
                            dp(6),
                            dp(14),
                            dp(6),
                            0
                        )
                    }

                } else {

                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {

                        topMargin = dp(14)
                    }
                }

            setBackgroundResource(
                if (isTablet()) {
                    R.drawable.bg_fantasy_panel_premium
                } else {
                    R.drawable.bg_fantasy_panel
                }
            )

            if (isTablet()) {

                setPadding(
                    dp(18),
                    dp(16),
                    dp(18),
                    dp(16)
                )

            } else {

                setPadding(
                    dp(16),
                    dp(14),
                    dp(16),
                    dp(14)
                )
            }

            if (title.isNotBlank()) {

                addView(
                    text(
                        title,
                        if (isTablet()) 22f else 20f,
                        R.color.primary_gold,
                        true
                    )
                )
            }

            parent.addView(this)
        }
    }

    private fun metricRow(
        parent: LinearLayout,
        firstLabel: String,
        firstValue: String,
        secondLabel: String,
        secondValue: String
    ) {

        val row = LinearLayout(context).apply {

            orientation = LinearLayout.HORIZONTAL

            layoutParams =
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
        }

        listOf(
            firstLabel to firstValue,
            secondLabel to secondValue
        ).forEach { (label, value) ->

            val column =
                LinearLayout(context).apply {

                    orientation = LinearLayout.VERTICAL

                    layoutParams =
                        LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1f
                        )

                    setPadding(
                        dp(4),
                        dp(8),
                        dp(4),
                        dp(8)
                    )
                }

            column.addView(
                text(
                    label,
                    12f,
                    R.color.text_secondary
                )
            )

            column.addView(
                text(
                    value,
                    25f,
                    R.color.primary_gold,
                    true
                )
            )

            row.addView(column)
        }

        parent.addView(row)
    }

    private fun addDivider(
        parent: LinearLayout
    ) {

        val divider = View(context).apply {

            layoutParams =
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(1)
                ).apply {

                    topMargin = dp(8)

                    bottomMargin = dp(8)
                }

            setBackgroundColor(
                color(R.color.border_gold)
            )
        }

        parent.addView(divider)
    }

    private fun renderDistribution(
        parent: LinearLayout,
        entries: List<ChartEntry>,
        useCategoryColors: Boolean
    ) {

        if (entries.isEmpty()) {

            parent.addView(
                text(
                    "No activity recorded.",
                    14f,
                    R.color.text_secondary
                )
            )

            return
        }

        val maximum =
            entries.maxOf {
                it.value
            }.coerceAtLeast(1)

        entries.forEach { entry ->

            val row = LinearLayout(context).apply {

                orientation = LinearLayout.HORIZONTAL

                gravity = Gravity.CENTER_VERTICAL
            }

            val name = text(entry.label).apply {

                layoutParams =
                    LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                    )
            }

            row.addView(name)

            row.addView(
                text(
                    entry.value.toString(),
                    14f,
                    R.color.primary_gold,
                    true
                )
            )

            parent.addView(row)

            val bar = ProgressBar(
                context,
                null,
                android.R.attr.progressBarStyleHorizontal
            ).apply {

                layoutParams =
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(9)
                    ).apply {

                        bottomMargin = dp(10)
                    }

                max = maximum

                progress = entry.value

                val barColor =
                    if (useCategoryColors) {

                        CategoryChartView.getCategoryColor(
                            entry.label
                        )

                    } else {

                        color(R.color.primary_gold)
                    }

                progressTintList =
                    ColorStateList.valueOf(barColor)

                progressBackgroundTintList =
                    ColorStateList.valueOf(
                        color(R.color.surface_light)
                    )
            }

            parent.addView(bar)
        }
    }

    fun renderOverview(
        container: LinearLayout,
        stats: ProductivityStatistics
    ) {

        container.removeAllViews()

        val widePanels = useWidePanels()

        // Summary statistics

        val summary =
            panel(
                container,
                "📜 Productivity Overview"
            )

        metricRow(
            summary,
            "Quests Completed",
            stats.completedQuests.toString(),
            "Active Days",
            stats.activeDays.toString()
        )

        metricRow(
            summary,
            "Quest XP Earned",
            stats.questXpEarned.toString(),
            "Quest Gold Earned",
            stats.questGoldEarned.toString()
        )

        metricRow(
            summary,
            "Quests Per Day",
            String.format(
                Locale.US,
                "%.1f",
                stats.averagePerDay
            ),
            "Roulette Completed",
            stats.rouletteCompletions.toString()
        )

        // Productivity trend

        val trend =
            panel(
                container,
                "📊 Productivity Trend"
            )

        val chart =
            ProductivityChartView(context)

        chart.layoutParams =
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(if (isTablet()) 260 else 200)
            )

        chart.setEntries(
            stats.dailyActivity
        )

        trend.addView(chart)

        trend.addView(
            text(
                "Quest completions by date or interval",
                12f,
                R.color.text_secondary
            )
        )

        // Category distribution

        // Category distribution

        val distributionParent =
            if (widePanels) {

                createPanelRow(container)

            } else {

                container
            }

        val categories =
            panel(
                distributionParent,
                "Activity Distribution"
            )

        val categoryChart =
            CategoryChartView(context)

        categoryChart.layoutParams =
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(210)
            )

        categoryChart.setEntries(
            stats.categoryDistribution
        )

        categories.addView(categoryChart)

        stats.categoryDistribution.forEach { entry ->

            val percent =
                if (stats.completedQuests == 0) {
                    0.0
                } else {
                    entry.value * 100.0 /
                            stats.completedQuests
                }

            val line = text(
                "● ${entry.label}: " +
                        "${entry.value} quests (" +
                        String.format(
                            Locale.US,
                            "%.1f",
                            percent
                        ) +
                        "%)",
                14f
            )

            line.setTextColor(
                CategoryChartView.getCategoryColor(
                    entry.label
                )
            )

            categories.addView(line)
        }

        // Difficulty distribution

        // Difficulty distribution

        val difficulties =
            panel(
                distributionParent,
                "Quest Difficulty"
            )

        renderDistribution(
            difficulties,
            stats.difficultyDistribution,
            false
        )

        // Attribute growth

        // Attribute growth

        val performanceParent =
            if (widePanels) {

                createPanelRow(container)

            } else {

                container
            }

        val attributes =
            panel(
                performanceParent,
                "Attribute Growth"
            )

        attributes.addView(
            text(
                "Permanent attribute points earned from quests",
                12f,
                R.color.text_secondary
            )
        )

        renderDistribution(
            attributes,
            stats.attributeGrowth,
            true
        )

        // Boss performance

        // Boss performance

        val combat =
            panel(
                performanceParent,
                "⚔️ Combat Performance"
            )

        metricRow(
            combat,
            "Completed Battles",
            stats.bossAttempts.toString(),
            "Victories",
            stats.bossVictories.toString()
        )

        metricRow(
            combat,
            "Defeats",
            stats.bossDefeats.toString(),
            "Win Rate",
            if (stats.bossAttempts == 0) {

                "—"

            } else {

                String.format(
                    Locale.US,
                    "%.1f%%",
                    stats.bossWinRate
                )
            }
        )

        metricRow(
            combat,
            "Boss XP Earned",
            stats.bossXpEarned.toString(),
            "Boss Gold Earned",
            stats.bossGoldEarned.toString()
        )

        // Personalized insights

        val insights =
            panel(
                container,
                "💡 Personal Insights"
            )

        stats.insights.forEachIndexed { index, insight ->

            if (index > 0) {

                addDivider(insights)
            }

            insights.addView(
                text(insight)
            )
        }
    }

    fun renderHistory(
        container: LinearLayout,
        stats: ProductivityStatistics,
        filter: Int,
        limit: Int = 50,
        onLoadMore: () -> Unit
    ) {

        container.removeAllViews()

        val history =
            stats.history.filter {

                when (filter) {

                    1 -> !it.isBossBattle

                    2 -> it.isBossBattle

                    else -> true
                }
            }

        val summary =
            panel(
                container,
                "Activity History"
            )

        summary.addView(
            text(
                "${history.size} recorded activities",
                14f,
                R.color.text_secondary
            )
        )

        if (history.isEmpty()) {

            summary.addView(
                text(
                    "No matching activity history."
                )
            )

            return
        }

        val formatter =
            DateTimeFormatter.ofPattern(
                "MMM d, yyyy · HH:mm",
                Locale.ENGLISH
            )

        val widePanels = useWidePanels()

        val visibleHistory = history.take(limit)

        var historyRow: LinearLayout? = null

        visibleHistory.forEachIndexed { index, activity ->

            if (widePanels && index % 2 == 0) {

                historyRow = createPanelRow(container)
            }

            val card =
                panel(
                    if (widePanels) {
                        checkNotNull(historyRow)
                    } else {
                        container
                    },
                    ""
                )

            card.addView(
                text(
                    if (activity.isBossBattle) {

                        "⚔️ ${activity.title}"

                    } else {

                        "📜 ${activity.title}"
                    },
                    17f,
                    R.color.primary_gold,
                    true
                )
            )

            card.addView(
                text(
                    activity.subtitle,
                    13f,
                    R.color.text_secondary
                )
            )

            val date =
                Instant.ofEpochMilli(
                    activity.timestamp
                ).atZone(
                    ZoneId.systemDefault()
                ).format(formatter)

            card.addView(
                text(
                    date,
                    12f,
                    R.color.text_secondary
                )
            )

            card.addView(
                text(
                    "+${activity.xpEarned} XP · " +
                            "+${activity.goldEarned} Gold",
                    14f,
                    R.color.xp_purple,
                    true
                )
            )
        }

        if (
            widePanels &&
            visibleHistory.size % 2 != 0
        ) {

            val spacer = View(context)

            spacer.layoutParams =
                LinearLayout.LayoutParams(
                    0,
                    1,
                    1f
                ).apply {

                    setMargins(
                        dp(6),
                        0,
                        dp(6),
                        0
                    )
                }

            historyRow?.addView(spacer)
        }

        if (history.size > limit) {

            val button =
                android.widget.Button(context).apply {

                    text = "Load More"

                    isAllCaps = false

                    if (isTablet()) {

                        layoutParams =
                            LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                dp(56)
                            ).apply {

                                topMargin = dp(16)

                                bottomMargin = dp(16)
                            }

                        backgroundTintList =
                            ColorStateList.valueOf(
                                color(R.color.surface_light)
                            )

                        setTextColor(
                            color(R.color.primary_gold)
                        )

                        textSize = 15f
                    }

                    setOnClickListener {

                        onLoadMore()
                    }
                }

            container.addView(button)
        }
    }
}