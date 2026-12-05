package com.example.lifequest

import android.app.DatePickerDialog
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lifequest.adapter.QuestAdapter
import com.example.lifequest.data.HeroManager
import com.example.lifequest.data.QuestManager
import com.example.lifequest.logic.AttributeCalculator
import com.example.lifequest.logic.RecurrenceCalculator
import com.example.lifequest.model.AdventureRegion
import com.example.lifequest.model.HeroClass
import com.example.lifequest.model.Quest
import com.example.lifequest.model.QuestCategory
import com.example.lifequest.model.QuestDifficulty
import com.example.lifequest.model.QuestType
import com.example.lifequest.model.RewardResult
import com.example.lifequest.view.CelebrationAnimations
import com.example.lifequest.view.CelebrationDialog
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class QuestsFragment : Fragment(R.layout.fragment_quests) {

    private var refreshJob: Job? = null

    private lateinit var questManager: QuestManager

    private lateinit var questAdapter: QuestAdapter

    private lateinit var statusFilter: Spinner

    private lateinit var typeFilter: Spinner

    private val dateFormatter =
        DateTimeFormatter.ofPattern(
            "MMM d, yyyy",
            Locale.ENGLISH
        )

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(view, savedInstanceState)

        questManager = QuestManager(requireContext())

        statusFilter =
            view.findViewById(R.id.spinnerStatusFilter)

        typeFilter =
            view.findViewById(R.id.spinnerTypeFilter)

        setupRecyclerView(view)

        setupFilters()

        view.findViewById<Button>(
            R.id.buttonCreateQuest
        ).setOnClickListener {

            showQuestDialog()
        }

        refreshQuests()

        viewLifecycleOwner.lifecycleScope.launch {

            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.RESUMED
            ) {

                var previousDate = LocalDate.now()

                refreshQuests()

                while (true) {

                    delay(1000L)

                    val currentDate = LocalDate.now()

                    if (currentDate != previousDate) {

                        previousDate = currentDate

                        refreshQuests()
                    }
                }
            }
        }
    }

    override fun onResume() {

        super.onResume()

        if (::questAdapter.isInitialized) {

            refreshQuests()
        }
    }

    private fun setupRecyclerView(view: View) {

        questAdapter = QuestAdapter(

            onCompleted = { quest, completed ->

                viewLifecycleOwner.lifecycleScope.launch {

                    val previousRegions =
                        if (completed) {

                            CelebrationDialog.getUnlockedRegionIds(
                                requireContext()
                            )

                        } else {

                            null
                        }

                    val rewardResult =
                        questManager.setQuestCompleted(
                            quest.id,
                            completed
                        )

                    val newRegions =
                        if (rewardResult != null) {

                            CelebrationDialog.getNewRegions(
                                requireContext(),
                                previousRegions
                            )

                        } else {

                            emptyList()
                        }

                    refreshQuests()

                    if (completed) {

                        if (rewardResult != null) {

                            showRewardDialog(
                                quest,
                                rewardResult,
                                newRegions
                            )

                        } else {

                            Toast.makeText(

                                requireContext(),

                                "Quest completed. No new rewards.",

                                Toast.LENGTH_SHORT

                            ).show()
                        }

                    } else {

                        Toast.makeText(

                            requireContext(),

                            "Quest marked as active",

                            Toast.LENGTH_SHORT

                        ).show()
                    }
                }
            },

            onEdit = { quest ->

                showQuestDialog(quest)
            },

            onDelete = { quest ->

                showDeleteDialog(quest)
            }
        )

        val recyclerView =
            view.findViewById<RecyclerView>(
                R.id.recyclerQuests
            )

        val isTablet =
            resources.configuration.smallestScreenWidthDp >= 600

        if (isTablet) {

            val gridLayoutManager =
                GridLayoutManager(
                    requireContext(),
                    1
                )

            recyclerView.layoutManager =
                gridLayoutManager

            recyclerView.addOnLayoutChangeListener {
                    _,
                    left,
                    _,
                    right,
                    _,
                    _,
                    _,
                    _,
                    _ ->

                val availableWidth =
                    right - left -
                            recyclerView.paddingLeft -
                            recyclerView.paddingRight

                if (availableWidth > 0) {

                    val density =
                        resources.displayMetrics.density

                    val minimumCardWidth =
                        (340 * density).toInt()

                    val columnCount =
                        (availableWidth / minimumCardWidth)
                            .coerceIn(1, 2)

                    if (
                        gridLayoutManager.spanCount !=
                        columnCount
                    ) {

                        gridLayoutManager.spanCount =
                            columnCount
                    }
                }
            }

        } else {

            recyclerView.layoutManager =
                LinearLayoutManager(requireContext())
        }

        recyclerView.adapter = questAdapter
    }

    private fun setupFilters() {

        setSpinnerItems(
            statusFilter,
            listOf(
                "All Statuses",
                "Active",
                "Completed"
            )
        )

        setSpinnerItems(
            typeFilter,
            listOf(
                "All Types",
                "Daily",
                "Weekly",
                "Main",
                "Side"
            )
        )

        val listener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    refreshQuests()
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                    // No action required.
                }
            }

        statusFilter.onItemSelectedListener = listener

        typeFilter.onItemSelectedListener = listener
    }

    private fun refreshQuests() {

        val root = view ?: return

        refreshJob?.cancel()

        refreshJob =
            viewLifecycleOwner.lifecycleScope.launch {

                val allQuests =
                    questManager.getAllQuests()

                renderQuests(root, allQuests)
            }
    }

    private fun renderQuests(
        root: View,
        allQuests: List<Quest>
    ) {

        val completedCount = allQuests.count {
            it.isCompleted
        }

        val totalCount = allQuests.size

        root.findViewById<TextView>(
            R.id.textQuestCount
        ).text = "$completedCount / $totalCount"

        root.findViewById<ProgressBar>(
            R.id.progressQuestBoard
        ).progress =
            if (totalCount > 0) {

                completedCount * 100 / totalCount

            } else {

                0
            }

        var filteredQuests = allQuests

        // Status filter

        filteredQuests =
            when (statusFilter.selectedItemPosition) {

                1 -> filteredQuests.filter {
                    !it.isCompleted
                }

                2 -> filteredQuests.filter {
                    it.isCompleted
                }

                else -> filteredQuests
            }

        // Quest type filter

        val selectedType =
            QuestType.values().getOrNull(
                typeFilter.selectedItemPosition - 1
            )

        if (selectedType != null) {

            filteredQuests = filteredQuests.filter {
                it.type == selectedType
            }
        }

        // Active quests first.
        // Then sort by deadline and creation time.

        filteredQuests = filteredQuests.sortedWith(

            compareBy<Quest> { it.isCompleted }

                .thenBy {
                    it.deadline ?: "9999-12-31"
                }

                .thenByDescending {
                    it.createdAt
                }
        )

        questAdapter.updateQuests(filteredQuests)

        val emptyLayout =
            root.findViewById<View>(
                R.id.layoutQuestBoardEmpty
            )

        val recyclerView =
            root.findViewById<RecyclerView>(
                R.id.recyclerQuests
            )

        emptyLayout.visibility =
            if (filteredQuests.isEmpty()) View.VISIBLE
            else View.GONE

        recyclerView.visibility =
            if (filteredQuests.isEmpty()) View.GONE
            else View.VISIBLE

        root.findViewById<TextView>(
            R.id.textQuestEmptyMessage
        ).text =
            if (allQuests.isEmpty()) {
                "No quests yet"
            } else {
                "No matching quests"
            }
    }

    private fun <T> setSpinnerItems(
        spinner: Spinner,
        items: List<T>
    ) {

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            items
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinner.adapter = adapter
    }

    private fun showQuestDialog(
        existingQuest: Quest? = null
    ) {

        val dialogView = layoutInflater.inflate(
            R.layout.dialog_quest,
            null
        )

        val editTitle =
            dialogView.findViewById<EditText>(
                R.id.editQuestTitle
            )

        val editDescription =
            dialogView.findViewById<EditText>(
                R.id.editQuestDescription
            )

        val categorySpinner =
            dialogView.findViewById<Spinner>(
                R.id.spinnerQuestCategory
            )

        val typeSpinner =
            dialogView.findViewById<Spinner>(
                R.id.spinnerQuestType
            )

        val difficultySpinner =
            dialogView.findViewById<Spinner>(
                R.id.spinnerQuestDifficulty
            )

        val selectDeadline =
            dialogView.findViewById<Button>(
                R.id.buttonSelectDeadline
            )

        val clearDeadline =
            dialogView.findViewById<Button>(
                R.id.buttonClearDeadline
            )

        val rewardPreview =
            dialogView.findViewById<TextView>(
                R.id.textRewardPreview
            )

        val categories =
            QuestCategory.values().toList()

        val types =
            QuestType.values().toList()

        val difficulties =
            QuestDifficulty.values().toList()

        setSpinnerItems(categorySpinner, categories)

        setSpinnerItems(typeSpinner, types)

        setSpinnerItems(difficultySpinner, difficulties)



        var selectedDeadline: String? =
            existingQuest?.deadline

        val recurrenceInfo =
            dialogView.findViewById<TextView>(
                R.id.textQuestRecurrenceInfo
            )

        val randomizableCheckBox =
            dialogView.findViewById<CheckBox>(
                R.id.checkQuestRandomizable
            )

        randomizableCheckBox.isChecked =
            existingQuest?.isRandomizable ?: false

        fun updateDeadlineButton() {

            val selectedType =
                typeSpinner.selectedItem as? QuestType
                    ?: QuestType.DAILY

            recurrenceInfo.text = when (selectedType) {

                QuestType.DAILY ->
                    "Repeats every day. Rewards reset at midnight."

                QuestType.WEEKLY ->
                    "Repeats every week. Resets on Monday."

                QuestType.MAIN ->
                    "One-time main objective."

                QuestType.SIDE ->
                    "One-time optional challenge."
            }

            if (existingQuest != null) {

                recurrenceInfo.append(
                    "\nQuest type cannot be changed after creation."
                )
            }

            if (
                RecurrenceCalculator.isRecurring(
                    selectedType
                )
            ) {

                selectDeadline.text =
                    if (selectedType == QuestType.DAILY) {

                        "Automatic: Every day"

                    } else {

                        "Automatic: Every Sunday"
                    }

                selectDeadline.isEnabled = false

                clearDeadline.visibility = View.GONE

            } else {

                selectDeadline.isEnabled = true

                selectDeadline.text =
                    selectedDeadline?.let {

                        LocalDate.parse(it)
                            .format(dateFormatter)

                    } ?: "Select Deadline"

                clearDeadline.visibility =
                    if (selectedDeadline == null)
                        View.GONE
                    else
                        View.VISIBLE
            }
        }

        typeSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    updateDeadlineButton()
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                    // No action required.
                }
            }

        var currentHeroClass: HeroClass? = null

        fun updateRewardPreview() {

            if (existingQuest?.rewardClaimed == true) {

                rewardPreview.text =
                    "Reward already claimed. " +
                            "Editing will not award additional rewards."

                return
            }

            val difficulty =
                difficultySpinner.selectedItem
                        as? QuestDifficulty
                    ?: QuestDifficulty.MEDIUM

            val category =
                categorySpinner.selectedItem
                        as? QuestCategory
                    ?: QuestCategory.KNOWLEDGE

            val heroClass = currentHeroClass

            val classBonus =
                if (heroClass != null) {

                    AttributeCalculator.getClassBonus(
                        heroClass,
                        category
                    )

                } else {

                    0
                }

            val attributePoints =
                difficulty.attributeReward + classBonus

            val bonusText =
                if (classBonus > 0) {

                    "\nIncludes +$classBonus class bonus"

                } else {

                    ""
                }

            rewardPreview.text =
                "+${difficulty.xpReward} XP  ·  " +
                        "+${difficulty.goldReward} Gold\n" +
                        "${category.symbol} " +
                        "+$attributePoints ${category.displayName}" +
                        bonusText
        }

        // Populate the form when editing.

        if (existingQuest != null) {

            editTitle.setText(existingQuest.title)

            editDescription.setText(
                existingQuest.description
            )

            categorySpinner.setSelection(
                categories.indexOf(existingQuest.category)
            )

            typeSpinner.setSelection(
                types.indexOf(existingQuest.type)
            )

            typeSpinner.isEnabled = false

            difficultySpinner.setSelection(
                difficulties.indexOf(existingQuest.difficulty)
            )

        } else {

            categorySpinner.setSelection(
                categories.indexOf(QuestCategory.KNOWLEDGE)
            )

            typeSpinner.setSelection(
                types.indexOf(QuestType.DAILY)
            )

            difficultySpinner.setSelection(
                difficulties.indexOf(QuestDifficulty.MEDIUM)
            )
        }

        difficultySpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    updateRewardPreview()
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                    // No action required.
                }
            }

        categorySpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(

                    parent: AdapterView<*>?,

                    view: View?,

                    position: Int,

                    id: Long

                ) {

                    updateRewardPreview()
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                    // No action required.
                }
            }

        selectDeadline.setOnClickListener {

            val initialDate =
                selectedDeadline?.let {
                    LocalDate.parse(it)
                } ?: LocalDate.now()

            val picker = DatePickerDialog(

                requireContext(),

                { _, year, month, day ->

                    selectedDeadline = LocalDate.of(
                        year,
                        month + 1,
                        day
                    ).toString()

                    updateDeadlineButton()
                },

                initialDate.year,

                initialDate.monthValue - 1,

                initialDate.dayOfMonth
            )

            picker.show()
        }

        clearDeadline.setOnClickListener {

            selectedDeadline = null

            updateDeadlineButton()
        }

        updateDeadlineButton()

        updateRewardPreview()

        viewLifecycleOwner.lifecycleScope.launch {

            currentHeroClass =
                HeroManager(requireContext())
                    .getHero()
                    ?.heroClass

            updateRewardPreview()
        }

        val dialog = AlertDialog.Builder(requireContext())

            .setTitle(
                if (existingQuest == null)
                    "Create New Quest"
                else
                    "Edit Quest"
            )

            .setView(dialogView)

            .setNegativeButton("Cancel", null)

            .setPositiveButton(
                if (existingQuest == null)
                    "Create Quest"
                else
                    "Save Changes",
                null
            )

            .create()

        dialog.setOnShowListener {

            dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener {

                val title =
                    editTitle.text.toString().trim()

                val description =
                    editDescription.text.toString().trim()

                if (title.isBlank()) {

                    editTitle.error =
                        "Please enter a quest name"

                    editTitle.requestFocus()

                    return@setOnClickListener
                }

                val category =
                    categorySpinner.selectedItem
                            as QuestCategory

                val type =
                    typeSpinner.selectedItem
                            as QuestType

                val difficulty =
                    difficultySpinner.selectedItem
                            as QuestDifficulty

                dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
                ).isEnabled = false

                viewLifecycleOwner.lifecycleScope.launch {

                    try {

                        if (existingQuest == null) {

                            val newQuest = Quest(

                                title = title,

                                description = description,

                                category = category,

                                type = type,

                                difficulty = difficulty,

                                deadline = selectedDeadline,

                                isRandomizable =
                                    randomizableCheckBox.isChecked
                            )

                            questManager.addQuest(newQuest)

                            statusFilter.setSelection(0)

                            typeFilter.setSelection(0)

                        } else {

                            val updatedQuest = existingQuest.copy(

                                title = title,

                                description = description,

                                category = category,

                                type = type,

                                difficulty = difficulty,

                                deadline = selectedDeadline,

                                isRandomizable =
                                    randomizableCheckBox.isChecked
                            )

                            questManager.updateQuest(updatedQuest)
                        }

                        refreshQuests()

                        dialog.dismiss()

                        Toast.makeText(

                            requireContext(),

                            if (existingQuest == null)
                                "Quest created!"
                            else
                                "Quest updated!",

                            Toast.LENGTH_SHORT

                        ).show()

                    } catch (e: kotlinx.coroutines.CancellationException) {

                        throw e

                    } catch (e: Exception) {

                        dialog.getButton(
                            AlertDialog.BUTTON_POSITIVE
                        ).isEnabled = true

                        Toast.makeText(

                            requireContext(),

                            "Unable to save quest",

                            Toast.LENGTH_SHORT

                        ).show()
                    }
                }
            }
        }

        dialog.show()
    }

    private fun showDeleteDialog(quest: Quest) {

        AlertDialog.Builder(requireContext())

            .setTitle("Delete Quest")

            .setMessage(
                "Are you sure you want to delete " +
                        "\"${quest.title}\"?"
            )

            .setNegativeButton("Cancel", null)

            .setPositiveButton("Delete") { _, _ ->

                viewLifecycleOwner.lifecycleScope.launch {

                    questManager.deleteQuest(quest.id)

                    refreshQuests()

                    Toast.makeText(

                        requireContext(),

                        "Quest deleted",

                        Toast.LENGTH_SHORT

                    ).show()
                }
            }

            .show()
    }
    private fun showRewardDialog(
        quest: Quest,
        reward: RewardResult,
        newRegions: List<AdventureRegion> = emptyList()
    ) {

        val dialogView = layoutInflater.inflate(

            R.layout.dialog_quest_reward,

            null
        )

        val dialog = AlertDialog.Builder(
            requireContext()
        )

            .setView(dialogView)

            .create()

        dialogView.findViewById<TextView>(
            R.id.textRewardSymbol
        ).text =
            if (reward.hasLeveledUp) "👑"
            else "🏆"

        dialogView.findViewById<TextView>(
            R.id.textRewardTitle
        ).text =
            if (reward.hasLeveledUp) {

                "LEVEL UP!"

            } else {

                "Quest Complete!"
            }

        dialogView.findViewById<TextView>(
            R.id.textRewardQuestName
        ).text = quest.title

        dialogView.findViewById<TextView>(
            R.id.textRewardXp
        ).text = "+${reward.xpEarned}"

        dialogView.findViewById<TextView>(
            R.id.textRewardGold
        ).text = "+${reward.goldEarned}"

        val attributeLayout =
            dialogView.findViewById<View>(
                R.id.layoutAttributeReward
            )

        val attributeText =
            dialogView.findViewById<TextView>(
                R.id.textRewardAttribute
            )

        val classBonusText =
            dialogView.findViewById<TextView>(
                R.id.textRewardClassBonus
            )

        val attributeCategory =
            reward.attributeCategory

        if (
            attributeCategory != null &&
            reward.attributeEarned > 0
        ) {

            attributeLayout.visibility = View.VISIBLE

            attributeText.text =
                "${attributeCategory.symbol} " +
                        "+${reward.attributeEarned} " +
                        attributeCategory.displayName

            if (reward.classBonus > 0) {

                classBonusText.visibility = View.VISIBLE

                classBonusText.text =
                    "Includes +${reward.classBonus} class bonus"

            } else {

                classBonusText.visibility = View.GONE
            }

        } else {

            attributeLayout.visibility = View.GONE
        }

        val levelUpLayout =
            dialogView.findViewById<View>(
                R.id.layoutLevelUp
            )

        levelUpLayout.visibility =
            if (reward.hasLeveledUp) View.VISIBLE
            else View.GONE

        dialogView.findViewById<TextView>(
            R.id.textRewardLevelChange
        ).text =
            "Level ${reward.previousLevel} → " +
                    "Level ${reward.newLevel}"

        dialogView.findViewById<TextView>(
            R.id.textRewardCurrentLevel
        ).text = "Level ${reward.newLevel}"

        dialogView.findViewById<TextView>(
            R.id.textRewardCurrentXp
        ).text =
            "${reward.currentXp} / " +
                    "${reward.requiredXp} XP"

        val progressBar =
            dialogView.findViewById<ProgressBar>(
                R.id.progressRewardXp
            )

        progressBar.max = reward.requiredXp

        progressBar.progress = 0

        dialogView.findViewById<Button>(
            R.id.buttonContinueReward
        ).setOnClickListener {

            dialog.dismiss()
        }

        dialog.show()

        dialog.window?.setBackgroundDrawableResource(
            android.R.color.transparent
        )

        CelebrationAnimations.reveal(
            dialogView
        )

        CelebrationAnimations.celebrateSymbol(
            dialogView.findViewById<TextView>(
                R.id.textRewardSymbol
            )
        )

        val xpAnimator =
            CelebrationAnimations.countReward(
                dialogView.findViewById<TextView>(
                    R.id.textRewardXp
                ),
                reward.xpEarned
            )

        val goldAnimator =
            CelebrationAnimations.countReward(
                dialogView.findViewById<TextView>(
                    R.id.textRewardGold
                ),
                reward.goldEarned
            )

        if (reward.hasLeveledUp) {

            CelebrationAnimations.reveal(
                levelUpLayout,
                250L
            )
        }

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.N
        ) {

            progressBar.setProgress(
                reward.currentXp,
                true
            )

        } else {

            progressBar.progress =
                reward.currentXp
        }

        dialog.setOnDismissListener {

            xpAnimator.cancel()

            goldAnimator.cancel()

            dialogView.animate().cancel()

            levelUpLayout.animate().cancel()

            dialogView.findViewById<TextView>(
                R.id.textRewardSymbol
            ).animate().cancel()

            val currentContext = context

            val currentLifecycle =
                viewLifecycleOwnerLiveData.value?.lifecycle

            if (
                currentContext != null &&
                currentLifecycle?.currentState
                    ?.isAtLeast(Lifecycle.State.RESUMED) == true
            ) {

                CelebrationDialog.show(
                    currentContext,
                    reward.newlyUnlockedAchievements,
                    newRegions
                )
            }
        }
    }
}