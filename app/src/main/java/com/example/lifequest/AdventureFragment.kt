package com.example.lifequest

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.lifequest.data.AdventureManager
import com.example.lifequest.data.BossCatalog
import com.example.lifequest.data.BossManager
import com.example.lifequest.data.EquipmentManager
import com.example.lifequest.data.HeroManager
import com.example.lifequest.data.RegionCatalog
import com.example.lifequest.logic.CombatCalculator
import com.example.lifequest.logic.EquipmentCalculator
import com.example.lifequest.logic.RegionCalculator
import com.example.lifequest.model.AdventureProgress
import com.example.lifequest.model.AdventureRegion
import com.example.lifequest.view.AdventureMapView
import com.example.lifequest.view.BossArtwork
import com.example.lifequest.view.RegionArtwork
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class AdventureFragment :
    Fragment(R.layout.fragment_adventure) {

    private lateinit var adventureManager:
            AdventureManager

    private lateinit var bossManager:
            BossManager

    private lateinit var mapView:
            AdventureMapView

    private lateinit var regionSpinner:
            Spinner

    private var progress:
            AdventureProgress? = null

    private var selectedRegion:
            AdventureRegion? = null

    private var refreshJob: Job? = null

    private var travelInProgress = false

    private var attemptCounts:
            Map<String, Int> = emptyMap()

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(
            view,
            savedInstanceState
        )

        adventureManager =
            AdventureManager(requireContext())

        bossManager =
            BossManager(requireContext())

        mapView =
            view.findViewById(
                R.id.adventureMapView
            )

        regionSpinner =
            view.findViewById(
                R.id.spinnerAdventureRegion
            )

        setupRegionSelector()

        mapView.onRegionSelected = { region ->

            if (!travelInProgress) {

                selectRegion(region)
            }
        }

        view.findViewById<Button>(
            R.id.buttonTravelRegion
        ).setOnClickListener {

            travelToSelectedRegion()
        }
    }

    override fun onResume() {

        super.onResume()

        refreshAdventure()
    }

    private fun setupRegionSelector() {

        val names =
            RegionCatalog.regions.map {

                "${it.symbol} ${it.name}"
            }

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            names
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        regionSpinner.adapter = adapter

        regionSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    if (progress == null ||
                        travelInProgress
                    ) return

                    val region =
                        RegionCatalog.regions[position]

                    if (
                        selectedRegion?.id != region.id
                    ) {

                        selectRegion(region)
                    }
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                    // No action required.
                }
            }
    }

    private fun refreshAdventure() {

        if (travelInProgress) return

        refreshJob?.cancel()

        refreshJob =
            viewLifecycleOwner.lifecycleScope.launch {

                try {

                    loadAdventure()

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    android.util.Log.e(
                        "LifeQuestAdventure",
                        "Unable to load adventure",
                        e
                    )

                    showMessage(
                        "Unable to load adventure."
                    )
                }
            }
    }

    private suspend fun loadAdventure() {

        val currentView = view ?: return

        val newProgress =
            adventureManager.getProgress()
                ?: return

        val hero =
            HeroManager(requireContext())
                .getHero() ?: return

        val equipped =
            EquipmentManager(requireContext())
                .getEquippedEquipment()

        val effective =
            EquipmentCalculator.calculate(
                hero,
                equipped
            )

        val combat =
            CombatCalculator.calculate(effective)

        val counts =
            mutableMapOf<String, Int>()

        BossCatalog.bosses.forEach { boss ->

            counts[boss.id] =
                bossManager.getAttemptCount(boss.id)
        }

        attemptCounts = counts

        progress = newProgress

        val defeatedCount =
            BossCatalog.bosses.count {
                it.id in newProgress.defeatedBossIds
            }

        currentView.findViewById<TextView>(
            R.id.textAdventureHeroLevel
        ).text =
            "${hero.heroClass.symbol} " +
                    "${hero.name} · Level ${hero.level}"

        currentView.findViewById<TextView>(
            R.id.textAdventureCurrentRegion
        ).text =
            "📍 Current Location: " +
                    newProgress.currentRegion.name

        currentView.findViewById<TextView>(
            R.id.textAdventureUnlockedRegions
        ).text =
            "Regions Unlocked: " +
                    "${newProgress.unlockedRegionIds.size} / " +
                    RegionCatalog.regions.size

        currentView.findViewById<TextView>(
            R.id.textAdventureBossProgress
        ).text =
            "Bosses Defeated: " +
                    "$defeatedCount / ${BossCatalog.bosses.size}"

        currentView.findViewById<ProgressBar>(
            R.id.progressAdventureBosses
        ).apply {

            max = BossCatalog.bosses.size

            this.progress = defeatedCount
        }

        currentView.findViewById<TextView>(
            R.id.textAdventureCombatStats
        ).text =
            "Health: ${combat.maxHp}\n" +
                    "Attack: ${combat.attack} · " +
                    "Defense: ${combat.defense}\n" +
                    "Skill Power: ${combat.skillPower}\n" +
                    "Critical Chance: ${combat.criticalChance}%"

        mapView.setProgress(newProgress)

        selectRegion(
            selectedRegion
                ?: newProgress.currentRegion
        )
    }

    private fun selectRegion(
        region: AdventureRegion
    ) {

        selectedRegion = region

        mapView.selectRegion(region.id)

        val index =
            RegionCatalog.regions.indexOfFirst {

                it.id == region.id
            }

        if (
            index >= 0 &&
            regionSpinner.selectedItemPosition != index
        ) {

            regionSpinner.setSelection(index)
        }

        renderSelectedRegion()
    }

    private fun renderSelectedRegion() {

        val currentView = view ?: return

        val region =
            selectedRegion ?: return

        val state =
            progress ?: return

        val unlocked =
            state.isUnlocked(region)

        val conquered =
            state.isConquered(region)

        val current =
            state.isCurrent(region)

        val regionSymbol =
            currentView.findViewById<TextView>(
                R.id.textRegionSymbol
            )

        val regionImage =
            currentView.findViewById<ImageView>(
                R.id.imageRegionArtwork
            )

        RegionArtwork.bindRegion(
            regionImage,
            regionSymbol,
            region
        )

        currentView.findViewById<TextView>(
            R.id.textRegionName
        ).text = region.name

        currentView.findViewById<TextView>(
            R.id.textRegionDescription
        ).text = region.description

        val status =
            currentView.findViewById<TextView>(
                R.id.textRegionStatus
            )

        status.text = when {

            !unlocked ->
                "🔒 Region Locked"

            conquered && current ->
                "✓ Conquered · Current Location"

            conquered ->
                "✓ Region Conquered"

            current ->
                "📍 Current Location"

            else ->
                "★ Region Unlocked"
        }

        status.setTextColor(
            ContextCompat.getColor(
                requireContext(),
                when {
                    !unlocked ->
                        R.color.text_secondary

                    conquered ->
                        R.color.success_green

                    else ->
                        R.color.primary_gold
                }
            )
        )

        val requirements =
            RegionCalculator.getMissingRequirements(
                region,
                state.heroLevel,
                state.defeatedBossIds
            )

        currentView.findViewById<TextView>(
            R.id.textRegionRequirements
        ).text =
            if (unlocked) {

                "✓ All region requirements met"

            } else {

                "Unlock Requirements:\n" +
                        requirements.joinToString("\n") {
                            "• $it"
                        }
            }

        val travelButton =
            currentView.findViewById<Button>(
                R.id.buttonTravelRegion
            )

        travelButton.text = when {

            !unlocked -> "Region Locked"

            current -> "Current Location"

            else -> "Travel to Region"
        }

        travelButton.isEnabled =
            unlocked &&
                    !current &&
                    !travelInProgress

        travelButton.setTextColor(
            ContextCompat.getColor(
                requireContext(),
                if (travelButton.isEnabled)
                    R.color.background_dark
                else
                    R.color.text_secondary
            )
        )

        regionSpinner.isEnabled =
            !travelInProgress
        renderRegionBoss()
    }

    private fun renderRegionBoss() {

        val currentView = view ?: return

        val region = selectedRegion ?: return

        val state = progress ?: return

        val boss =
            BossCatalog.getById(region.bossId)
                ?: return

        val container =
            currentView.findViewById<LinearLayout>(
                R.id.layoutRegionBoss
            )

        container.removeAllViews()

        val row = layoutInflater.inflate(
            R.layout.item_boss,
            container,
            false
        )

        val unlocked =
            state.isUnlocked(region)

        val current =
            state.isCurrent(region)

        val defeated =
            state.isConquered(region)

        val levelMet =
            state.heroLevel >= boss.requiredLevel

        val canChallenge =
            unlocked &&
                    current &&
                    levelMet &&
                    !travelInProgress

        BossArtwork.bindArtwork(
            row.findViewById<TextView>(
                R.id.textBossSymbol
            ),
            boss
        )

        row.findViewById<TextView>(
            R.id.textBossName
        ).text = boss.name

        row.findViewById<TextView>(
            R.id.textBossRegion
        ).text =
            "${region.name} · Lv. ${boss.requiredLevel}"

        row.findViewById<TextView>(
            R.id.textBossDescription
        ).text = boss.description

        row.findViewById<TextView>(
            R.id.textBossStats
        ).text =
            "HP: ${boss.maxHp} · " +
                    "ATK: ${boss.attack} · " +
                    "DEF: ${boss.defense}\n" +
                    "Completed Attempts: " +
                    (attemptCounts[boss.id] ?: 0)

        val status =
            row.findViewById<TextView>(
                R.id.textBossStatus
            )

        status.text = when {

            defeated -> "✓ Defeated"

            !unlocked -> "Region locked"

            !levelMet ->
                "Requires Level ${boss.requiredLevel}"

            !current -> "Travel here first"

            else -> "Available"
        }

        status.setTextColor(
            ContextCompat.getColor(
                requireContext(),
                if (defeated)
                    R.color.success_green
                else
                    R.color.text_secondary
            )
        )

        row.findViewById<TextView>(
            R.id.textBossRewards
        ).text =
            if (defeated) {

                "First victory rewards claimed"

            } else {

                "First Victory: " +
                        "+${boss.xpReward} XP · " +
                        "+${boss.goldReward} Gold"
            }

        val button =
            row.findViewById<Button>(
                R.id.buttonChallengeBoss
            )

        button.text = when {

            !unlocked -> "Region Locked"

            !levelMet -> "Level Locked"

            !current -> "Travel Here First"

            defeated -> "Challenge Again"

            else -> "⚔️ Challenge Guardian"
        }

        button.isEnabled = canChallenge

        button.backgroundTintList =
            ColorStateList.valueOf(
                ContextCompat.getColor(
                    requireContext(),
                    if (canChallenge)
                        R.color.primary_gold
                    else
                        R.color.surface_light
                )
            )

        button.setTextColor(
            ContextCompat.getColor(
                requireContext(),
                if (canChallenge)
                    R.color.background_dark
                else
                    R.color.text_secondary
            )
        )

        button.setOnClickListener {

            if (canChallenge) {

                val intent = Intent(
                    requireContext(),
                    BossBattleActivity::class.java
                )

                intent.putExtra(
                    "boss_id",
                    boss.id
                )

                startActivity(intent)
            }
        }

        container.addView(row)
    }

    private fun travelToSelectedRegion() {

        if (travelInProgress) return

        val region =
            selectedRegion ?: return

        refreshJob?.cancel()

        travelInProgress = true

        renderSelectedRegion()

        viewLifecycleOwner.lifecycleScope.launch {

            try {

                val success =
                    adventureManager.travelTo(
                        region.id
                    )

                loadAdventure()

                if (success) {

                    showMessage(
                        "Arrived at ${region.name}!"
                    )

                } else {

                    showMessage(
                        "This region is locked."
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                android.util.Log.e(
                    "LifeQuestAdventure",
                    "Travel failed",
                    e
                )

                showMessage(
                    "Unable to complete travel."
                )

            } finally {

                travelInProgress = false

                if (view != null) {

                    renderSelectedRegion()
                }
            }
        }
    }

    private fun showMessage(message: String) {

        Toast.makeText(
            requireContext(),
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onDestroyView() {

        refreshJob?.cancel()

        mapView.onRegionSelected = null

        progress = null

        super.onDestroyView()
    }
}