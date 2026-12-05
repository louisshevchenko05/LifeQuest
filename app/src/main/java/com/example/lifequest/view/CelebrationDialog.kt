package com.example.lifequest.view

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.example.lifequest.R
import com.example.lifequest.data.AdventureManager
import com.example.lifequest.data.RegionCatalog
import com.example.lifequest.model.Achievement
import com.example.lifequest.model.AdventureRegion
import kotlinx.coroutines.CancellationException

object CelebrationDialog {

    suspend fun getUnlockedRegionIds(
        context: Context
    ): Set<String>? {

        return try {

            AdventureManager(context)
                .getProgress()
                ?.unlockedRegionIds
                ?.toSet()

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            android.util.Log.e(
                "LifeQuestCelebration",
                "Unable to check regions",
                e
            )

            null
        }
    }

    suspend fun getNewRegions(
        context: Context,
        previousIds: Set<String>?
    ): List<AdventureRegion> {

        if (previousIds == null) {
            return emptyList()
        }

        val currentIds =
            getUnlockedRegionIds(context)
                ?: return emptyList()

        return RegionCatalog.regions.filter {

            it.id in currentIds &&
                    it.id !in previousIds
        }
    }

    fun show(
        context: Context,
        achievements: List<Achievement>,
        regions: List<AdventureRegion> = emptyList()
    ) {

        if (
            achievements.isEmpty() &&
            regions.isEmpty()
        ) return

        val density =
            context.resources.displayMetrics.density

        fun dp(value: Int): Int {
            return (value * density).toInt()
        }

        val scrollView = ScrollView(context)

        scrollView.setBackgroundResource(
            R.drawable.bg_fantasy_panel_premium
        )

        val container = LinearLayout(context).apply {

            orientation = LinearLayout.VERTICAL

            gravity = Gravity.CENTER_HORIZONTAL

            setPadding(
                dp(24),
                dp(24),
                dp(24),
                dp(24)
            )
        }

        scrollView.addView(container)

        fun addText(
            message: String,
            size: Float,
            color: String,
            bold: Boolean = false
        ): TextView {

            val textView = TextView(context).apply {

                text = message

                textSize = size

                gravity = Gravity.CENTER

                setTextColor(
                    Color.parseColor(color)
                )

                if (bold) {

                    setTypeface(
                        null,
                        Typeface.BOLD
                    )
                }

                setPadding(
                    0,
                    dp(5),
                    0,
                    dp(5)
                )
            }

            container.addView(
                textView,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            return textView
        }

        val symbol = addText(
            if (achievements.isNotEmpty())
                "🏆"
            else
                "🗺️",
            64f,
            "#D4AF63"
        )

        addText(
            when {

                achievements.isNotEmpty() &&
                        regions.isNotEmpty() ->
                    "New Milestones!"

                achievements.size == 1 ->
                    "Achievement Unlocked!"

                achievements.isNotEmpty() ->
                    "Achievements Unlocked!"

                else ->
                    "New Region Unlocked!"
            },
            24f,
            "#D4AF63",
            true
        )

        achievements.forEach { achievement ->

            addText(
                "${achievement.symbol} ${achievement.name}",
                20f,
                "#F1E8D2",
                true
            )

            addText(
                achievement.description,
                14f,
                "#A9B6A6"
            )
        }

        regions.forEach { region ->

            addText(
                "${region.symbol} ${region.name}",
                20f,
                "#85B77B",
                true
            )

            addText(
                "A new destination awaits!",
                14f,
                "#A9B6A6"
            )
        }

        val dialog = AlertDialog.Builder(context)

            .setView(scrollView)

            .setPositiveButton(
                "Continue Adventure",
                null
            )

            .create()

        dialog.show()

        CelebrationAnimations.reveal(
            container
        )

        CelebrationAnimations.celebrateSymbol(
            symbol
        )

        dialog.setOnDismissListener {

            container.animate().cancel()

            symbol.animate().cancel()
        }
    }
}