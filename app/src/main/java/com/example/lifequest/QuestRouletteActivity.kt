package com.example.lifequest

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.lifequest.data.HeroManager
import com.example.lifequest.data.RouletteManager
import com.example.lifequest.logic.AttributeCalculator
import com.example.lifequest.model.QuestCategory
import com.example.lifequest.model.QuestDifficulty
import com.example.lifequest.model.RouletteResult
import com.example.lifequest.model.RouletteSuggestion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class QuestRouletteActivity : AppCompatActivity() {

    private lateinit var rouletteManager: RouletteManager

    private lateinit var categorySpinner: Spinner

    private lateinit var difficultySpinner: Spinner

    private lateinit var starterCheckBox: CheckBox

    private lateinit var rollButton: Button

    private lateinit var acceptButton: Button

    private var currentSuggestion:
            RouletteSuggestion? = null

    private var operationInProgress = false

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(
            R.layout.activity_quest_roulette
        )

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.roulette_root)
        ) { view, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            WindowInsetsCompat.CONSUMED
        }

        rouletteManager = RouletteManager(this)

        categorySpinner =
            findViewById(R.id.spinnerRouletteCategory)

        difficultySpinner =
            findViewById(R.id.spinnerRouletteDifficulty)

        starterCheckBox =
            findViewById(R.id.checkRouletteStarters)

        rollButton =
            findViewById(R.id.buttonRollQuest)

        acceptButton =
            findViewById(R.id.buttonAcceptRoulette)

        setupFilters()

        setupButtons()

        clearSuggestion()

        if (savedInstanceState == null &&
            intent.getBooleanExtra("auto_roll", false)
        ) {

            rollQuest()
        }
    }

    private fun setupFilters() {

        val categories =
            listOf("Any Category") +
                    QuestCategory.values().map {
                        it.displayName
                    }

        val difficulties =
            listOf("Any Difficulty") +
                    QuestDifficulty.values().map {
                        it.displayName
                    }

        val categoryAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )

        categoryAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        categorySpinner.adapter = categoryAdapter

        val difficultyAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            difficulties
        )

        difficultyAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        difficultySpinner.adapter = difficultyAdapter

        val listener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    if (!operationInProgress) {
                        clearSuggestion()
                    }
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                    // No action required.
                }
            }

        categorySpinner.onItemSelectedListener =
            listener

        difficultySpinner.onItemSelectedListener =
            listener

        starterCheckBox.setOnCheckedChangeListener {
                _, _ ->

            if (!operationInProgress) {
                clearSuggestion()
            }
        }
    }

    private fun setupButtons() {

        findViewById<Button>(
            R.id.buttonRouletteBack
        ).setOnClickListener {

            finish()
        }

        rollButton.setOnClickListener {

            rollQuest()
        }

        acceptButton.setOnClickListener {

            confirmChallenge()
        }
    }

    private fun clearSuggestion() {

        currentSuggestion = null

        findViewById<View>(
            R.id.layoutRouletteResult
        ).visibility = View.GONE

        rollButton.text = "🎲 Surprise Me"

        acceptButton.isEnabled = false

        showStatus(
            "Choose your preferences and roll a challenge."
        )
    }

    private fun showStatus(message: String) {

        findViewById<TextView>(
            R.id.textRouletteStatus
        ).text = message
    }

    private fun setBusy(busy: Boolean) {

        operationInProgress = busy

        rollButton.isEnabled = !busy

        categorySpinner.isEnabled = !busy

        difficultySpinner.isEnabled = !busy

        starterCheckBox.isEnabled = !busy

        acceptButton.isEnabled =
            !busy && currentSuggestion != null
    }

    private fun rollQuest() {

        if (operationInProgress) return

        val selectedCategory =
            QuestCategory.values().getOrNull(
                categorySpinner.selectedItemPosition - 1
            )

        val selectedDifficulty =
            QuestDifficulty.values().getOrNull(
                difficultySpinner.selectedItemPosition - 1
            )

        val includeStarters =
            starterCheckBox.isChecked

        val previousSuggestion =
            currentSuggestion

        setBusy(true)

        showStatus("Searching for your next challenge...")

        lifecycleScope.launch {

            try {

                val suggestions =
                    rouletteManager.getSuggestions(

                        category = selectedCategory,

                        difficulty = selectedDifficulty,

                        includeStarters = includeStarters
                    )

                if (suggestions.isEmpty()) {

                    clearSuggestion()

                    showStatus(
                        "No eligible challenges found.\n" +
                                "Try different filters, enable " +
                                "starter challenges, or complete " +
                                "quests marked for Roulette."
                    )

                    return@launch
                }

                // Avoid showing the same result twice
                // when alternatives are available.

                val alternatives =
                    suggestions.filter {

                        it.activityKey !=
                                previousSuggestion?.activityKey
                    }

                val pool =
                    alternatives.ifEmpty {
                        suggestions
                    }

                val personal =
                    pool.filter {
                        !it.isStarter
                    }

                // Prefer personal activities.

                val suggestion =
                    personal.ifEmpty { pool }.random()

                currentSuggestion = suggestion

                displaySuggestion(suggestion)

                showStatus(
                    "${suggestions.size} eligible challenges"
                )

                animateDice()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                android.util.Log.e(
                    "LifeQuestRoulette",
                    "Unable to generate challenge",
                    e
                )

                clearSuggestion()

                showStatus(
                    "Unable to generate a challenge."
                )

            } finally {

                setBusy(false)
            }
        }
    }

    private suspend fun displaySuggestion(
        suggestion: RouletteSuggestion
    ) {

        findViewById<TextView>(
            R.id.textRouletteSymbol
        ).text = suggestion.category.symbol

        findViewById<TextView>(
            R.id.textRouletteTitle
        ).text = suggestion.title

        findViewById<TextView>(
            R.id.textRouletteDescription
        ).text = suggestion.description

        findViewById<TextView>(
            R.id.textRouletteDetails
        ).text =
            "${suggestion.category.displayName} · " +
                    suggestion.difficulty.displayName

        findViewById<TextView>(
            R.id.textRouletteSource
        ).text =

            if (suggestion.isStarter) {

                "Starter challenge"

            } else {

                "Inspired by your previous quests"
            }

        findViewById<TextView>(
            R.id.textRouletteRewards
        ).text =
            "+${suggestion.xpReward} XP  ·  " +
                    "+${suggestion.goldReward} Gold"

        val hero =
            HeroManager(this).getHero()

        val classBonus =
            hero?.let {

                AttributeCalculator.getClassBonus(
                    it.heroClass,
                    suggestion.category
                )

            } ?: 0

        val attributePoints =
            suggestion.difficulty.attributeReward +
                    classBonus

        val bonusText =
            if (classBonus > 0) {
                "\nIncludes +$classBonus class bonus"
            } else {
                ""
            }

        findViewById<TextView>(
            R.id.textRouletteAttribute
        ).text =
            "+$attributePoints " +
                    suggestion.category.displayName +
                    bonusText

        findViewById<View>(
            R.id.layoutRouletteResult
        ).visibility = View.VISIBLE

        rollButton.text = "🎲 Roll Again"
    }

    private fun animateDice() {

        val dice =
            findViewById<TextView>(
                R.id.textRouletteDice
            )

        dice.animate().cancel()

        dice.rotation = 0f

        dice.animate()

            .rotation(360f)

            .setDuration(450L)

            .withEndAction {

                dice.rotation = 0f
            }

            .start()
    }

    private fun confirmChallenge() {

        if (operationInProgress) return

        val suggestion =
            currentSuggestion ?: return

        AlertDialog.Builder(this)

            .setTitle("Accept Challenge?")

            .setMessage(
                "${suggestion.title}\n\n" +
                        "This activity will be added as a " +
                        "Side quest due today.\n\n" +
                        "Complete it to earn your rewards."
            )

            .setNegativeButton("Cancel", null)

            .setPositiveButton("Accept") { _, _ ->

                acceptChallenge(suggestion)
            }

            .show()
    }

    private fun acceptChallenge(
        suggestion: RouletteSuggestion
    ) {

        if (operationInProgress) return

        setBusy(true)

        lifecycleScope.launch {

            try {

                val result =
                    rouletteManager.acceptSuggestion(
                        suggestion
                    )

                when (result) {

                    RouletteResult.SUCCESS -> {

                        clearSuggestion()

                        showStatus(
                            "✓ Challenge accepted! " +
                                    "Find it on your Quest Board."
                        )

                        AlertDialog.Builder(
                            this@QuestRouletteActivity
                        )

                            .setTitle(
                                "🎉 Challenge Accepted!"
                            )

                            .setMessage(
                                "${suggestion.title}\n\n" +
                                        "Your new quest is ready."
                            )

                            .setNegativeButton(
                                "Roll Another",
                                null
                            )

                            .setPositiveButton(
                                "Return to Home"
                            ) { _, _ ->

                                finish()
                            }

                            .show()
                    }

                    RouletteResult.ALREADY_ACCEPTED_TODAY -> {

                        clearSuggestion()

                        showStatus(
                            "You already accepted this " +
                                    "activity today."
                        )
                    }

                    RouletteResult.ALREADY_ACTIVE -> {

                        clearSuggestion()

                        showStatus(
                            "This activity is already " +
                                    "on your Quest Board."
                        )
                    }

                    RouletteResult.NO_LONGER_ELIGIBLE -> {

                        clearSuggestion()

                        showStatus(
                            "This suggestion is no longer " +
                                    "available. Please roll again."
                        )
                    }

                    RouletteResult.HERO_NOT_FOUND -> {

                        showStatus(
                            "Character not found."
                        )
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                android.util.Log.e(
                    "LifeQuestRoulette",
                    "Challenge acceptance failed",
                    e
                )

                Toast.makeText(

                    this@QuestRouletteActivity,

                    "Check your Quest Board and try again.",

                    Toast.LENGTH_SHORT

                ).show()

            } finally {

                setBusy(false)
            }
        }
    }
}