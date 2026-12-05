package com.example.lifequest

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.lifequest.data.AchievementManager
import com.example.lifequest.data.EquipmentManager
import com.example.lifequest.data.HeroManager
import com.example.lifequest.logic.EquipmentCalculator
import com.example.lifequest.model.EquipResult
import com.example.lifequest.model.Equipment
import com.example.lifequest.model.EquipmentRarity
import com.example.lifequest.model.EquipmentType
import com.example.lifequest.model.Hero
import com.example.lifequest.model.QuestCategory
import com.example.lifequest.view.EquipmentArtwork
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class InventoryActivity : AppCompatActivity() {

    private lateinit var equipmentManager:
            EquipmentManager

    private lateinit var heroManager:
            HeroManager

    private lateinit var filterSpinner:
            Spinner

    private var currentHero: Hero? = null

    private var ownedEquipment:
            List<Equipment> = emptyList()

    private var equippedItems:
            Map<EquipmentType, Equipment> = emptyMap()

    private var refreshJob: Job? = null

    private var operationInProgress = false

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_inventory)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.inventory_root)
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

        equipmentManager = EquipmentManager(this)

        heroManager = HeroManager(this)

        filterSpinner =
            findViewById(R.id.spinnerInventoryFilter)

        val ownedContainer =
            findViewById<LinearLayout>(
                R.id.layoutOwnedEquipment
            )

        if (
            resources.configuration.smallestScreenWidthDp >= 600
        ) {

            ownedContainer.addOnLayoutChangeListener {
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
                    getInventoryColumnCount(newWidth) !=
                    getInventoryColumnCount(oldWidth)
                ) {

                    ownedContainer.post {

                        if (!isFinishing && !isDestroyed) {

                            renderOwnedEquipment()
                        }
                    }
                }
            }
        }

        setupFilters()

        setupButtons()
    }

    override fun onResume() {

        super.onResume()

        refreshInventory()
    }

    private fun setupButtons() {

        findViewById<Button>(
            R.id.buttonInventoryBack
        ).setOnClickListener {

            finish()
        }

        findViewById<Button>(
            R.id.buttonInventoryShop
        ).setOnClickListener {

            if (!operationInProgress) {

                startActivity(
                    Intent(this, ShopActivity::class.java)
                )
            }
        }

        findViewById<Button>(
            R.id.buttonUnequipAll
        ).setOnClickListener {

            showUnequipAllDialog()
        }
    }

    private fun setupFilters() {

        val filters = listOf(
            "All Owned Equipment",
            "Weapons",
            "Armor",
            "Accessories",
            "Companions",
            "Currently Equipped",
            "Not Equipped"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            filters
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        filterSpinner.adapter = adapter

        filterSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    renderOwnedEquipment()
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                    // No action required.
                }
            }
    }

    private fun refreshInventory() {

        refreshJob?.cancel()

        refreshJob = lifecycleScope.launch {

            try {

                loadInventoryData()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                android.util.Log.e(
                    "LifeQuestInventory",
                    "Unable to load inventory",
                    e
                )

                showMessage("Unable to load inventory.")
            }
        }
    }

    private suspend fun loadInventoryData() {

        currentHero = heroManager.getHero()

        ownedEquipment =
            equipmentManager.getOwnedEquipment()

        equippedItems =
            equipmentManager.getEquippedEquipment()

        renderInventory()
    }

    private fun renderInventory() {

        val hero = currentHero ?: return

        findViewById<TextView>(
            R.id.textInventoryHeroSymbol
        ).text = hero.heroClass.symbol

        findViewById<TextView>(
            R.id.textInventoryHeroName
        ).text = hero.name

        findViewById<TextView>(
            R.id.textInventorySummary
        ).text =
            "${hero.heroClass.displayName} · " +
                    "Level ${hero.level}\n" +
                    "Owned: ${ownedEquipment.size} · " +
                    "Equipped: ${equippedItems.size}/4"

        renderEquipmentSlots()

        renderEffectiveAttributes()

        renderOwnedEquipment()

        findViewById<Button>(
            R.id.buttonUnequipAll
        ).isEnabled =
            equippedItems.isNotEmpty() &&
                    !operationInProgress

        findViewById<Button>(
            R.id.buttonInventoryShop
        ).isEnabled = !operationInProgress
    }

    private fun renderEquipmentSlots() {

        val container =
            findViewById<LinearLayout>(
                R.id.layoutEquipmentSlots
            )

        container.removeAllViews()

        EquipmentType.values().forEach { type ->

            val equipment = equippedItems[type]

            val row = layoutInflater.inflate(
                R.layout.item_equipment_slot,
                container,
                false
            )

            val slotSymbol =
                row.findViewById<TextView>(
                    R.id.textSlotSymbol
                )

            if (equipment != null) {

                EquipmentArtwork.bindArtwork(
                    slotSymbol,
                    equipment
                )

            } else {

                slotSymbol.text = type.symbol
            }

            row.findViewById<TextView>(
                R.id.textSlotType
            ).text = type.displayName

            row.findViewById<TextView>(
                R.id.textSlotName
            ).text =
                equipment?.name ?: "Empty slot"

            val bonusText =
                row.findViewById<TextView>(
                    R.id.textSlotBonus
                )

            bonusText.text =
                equipment?.bonusDescription ?: ""

            bonusText.visibility =
                if (equipment != null)
                    View.VISIBLE
                else
                    View.GONE

            val removeButton =
                row.findViewById<Button>(
                    R.id.buttonUnequipSlot
                )

            removeButton.visibility =
                if (equipment != null)
                    View.VISIBLE
                else
                    View.GONE

            removeButton.isEnabled =
                !operationInProgress

            removeButton.setOnClickListener {

                unequipItem(type)
            }

            container.addView(row)
        }
    }

    private fun renderEffectiveAttributes() {

        val hero = currentHero ?: return

        val effective = EquipmentCalculator.calculate(
            hero,
            equippedItems
        )

        val attributeText =
            QuestCategory.values().joinToString("\n") {

                    category ->

                val base = effective.getBase(category)

                val bonus = effective.getBonus(category)

                val total =
                    effective.getEffective(category)

                "${category.symbol} " +
                        "${category.displayName}: " +
                        "$base + $bonus = $total"
            }

        findViewById<TextView>(
            R.id.textInventoryAttributes
        ).text = attributeText

        findViewById<TextView>(
            R.id.textInventoryPower
        ).text =
            "Total Power: ${effective.totalEffective}\n" +
                    "Base: ${effective.totalBase} · " +
                    "Bonus: +${effective.totalBonus}"
    }

    private fun getInventoryColumnCount(
        availableWidth: Int
    ): Int {

        val isTablet =
            resources.configuration.smallestScreenWidthDp >= 600

        if (!isTablet) return 1

        val minimumCardWidth =
            (240 * resources.displayMetrics.density)
                .toInt()
                .coerceAtLeast(1)

        return (availableWidth / minimumCardWidth)
            .coerceIn(1, 2)
    }

    private fun renderOwnedEquipment() {

        val hero = currentHero ?: return

        val container =
            findViewById<LinearLayout>(
                R.id.layoutOwnedEquipment
            )

        container.removeAllViews()

        val equippedIds =
            equippedItems.values.map {
                it.id
            }.toSet()

        val filtered = when (
            filterSpinner.selectedItemPosition
        ) {

            1 -> ownedEquipment.filter {
                it.type == EquipmentType.WEAPON
            }

            2 -> ownedEquipment.filter {
                it.type == EquipmentType.ARMOR
            }

            3 -> ownedEquipment.filter {
                it.type == EquipmentType.ACCESSORY
            }

            4 -> ownedEquipment.filter {
                it.type == EquipmentType.COMPANION
            }

            5 -> ownedEquipment.filter {
                it.id in equippedIds
            }

            6 -> ownedEquipment.filter {
                it.id !in equippedIds
            }

            else -> ownedEquipment
        }

        val sorted = filtered.sortedWith(
            compareByDescending<Equipment> {
                it.id in equippedIds
            }.thenBy {
                it.type.ordinal
            }.thenBy {
                it.requiredLevel
            }
        )

        val emptyText =
            findViewById<TextView>(
                R.id.textInventoryEmpty
            )

        emptyText.visibility =
            if (sorted.isEmpty())
                View.VISIBLE
            else
                View.GONE

        emptyText.text =
            if (ownedEquipment.isEmpty()) {
                "Your inventory is empty.\n" +
                        "Visit the Equipment Shop!"
            } else {
                "No matching equipment."
            }

        val columnCount =
            getInventoryColumnCount(container.width)

        val cardSpacing =
            (6 * resources.displayMetrics.density)
                .toInt()

        var currentRow: LinearLayout? = null

        sorted.forEachIndexed { index, equipment ->

            if (
                columnCount > 1 &&
                index % columnCount == 0
            ) {

                currentRow = LinearLayout(this).apply {

                    orientation = LinearLayout.HORIZONTAL

                    gravity = android.view.Gravity.TOP

                    isBaselineAligned = false

                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                }

                container.addView(currentRow)
            }

            val row = layoutInflater.inflate(
                R.layout.item_inventory_equipment,
                container,
                false
            )

            val itemSymbol =
                row.findViewById<TextView>(
                    R.id.textInventoryItemSymbol
                )

            EquipmentArtwork.bindArtwork(
                itemSymbol,
                equipment
            )

            row.findViewById<TextView>(
                R.id.textInventoryItemName
            ).text = equipment.name

            val rarityText =
                row.findViewById<TextView>(
                    R.id.textInventoryItemRarity
                )

            EquipmentArtwork.bindRarity(
                rarityText,
                equipment
            )

            row.findViewById<TextView>(
                R.id.textInventoryItemBonus
            ).text = equipment.bonusDescription

            val isEquipped =
                equipment.id in equippedIds

            val levelLocked =
                hero.level < equipment.requiredLevel

            val currentItem =
                equippedItems[equipment.type]

            row.findViewById<TextView>(
                R.id.textInventoryItemComparison
            ).text = when {

                isEquipped ->
                    "Currently equipped"

                levelLocked ->
                    "Requires Level ${equipment.requiredLevel}"

                else ->
                    getComparisonText(equipment)
            }

            val button =
                row.findViewById<Button>(
                    R.id.buttonEquipItem
                )

            button.text = when {

                isEquipped -> "Unequip"

                levelLocked -> "Level Locked"

                currentItem != null ->
                    "Replace Equipment"

                else -> "Equip"
            }

            button.isEnabled =
                !operationInProgress &&
                        (isEquipped || !levelLocked)

            button.backgroundTintList =
                ColorStateList.valueOf(
                    ContextCompat.getColor(
                        this,
                        if (isEquipped || levelLocked)
                            R.color.surface_light
                        else
                            R.color.primary_gold
                    )
                )

            button.setTextColor(
                ContextCompat.getColor(
                    this,
                    if (isEquipped || levelLocked)
                        R.color.primary_gold
                    else
                        R.color.background_dark
                )
            )

            button.setOnClickListener {

                if (isEquipped) {

                    unequipItem(equipment.type)

                } else {

                    showEquipDialog(equipment)
                }
            }

            if (columnCount == 1) {

                container.addView(row)

            } else {

                val parentRow = checkNotNull(currentRow)

                val cardParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {

                    setMargins(
                        cardSpacing,
                        0,
                        cardSpacing,
                        cardSpacing * 2
                    )
                }

                parentRow.addView(row, cardParams)

                // Keep the final card at the same width
                // when there is an odd number of items.

                if (
                    index == sorted.lastIndex &&
                    (index + 1) % columnCount != 0
                ) {

                    val spacerParams = LinearLayout.LayoutParams(
                        0,
                        1,
                        1f
                    ).apply {

                        setMargins(
                            cardSpacing,
                            0,
                            cardSpacing,
                            0
                        )
                    }

                    parentRow.addView(
                        View(this),
                        spacerParams
                    )
                }
            }
        }
    }

    private fun getComparisonText(
        equipment: Equipment
    ): String {

        val current =
            equippedItems[equipment.type]

        if (current == null) {

            return "Empty slot\n" +
                    equipment.bonusDescription
        }

        val changes =
            mutableMapOf<QuestCategory, Int>()

        changes[current.bonusCategory] =
            -current.bonusPoints

        changes[equipment.bonusCategory] =
            (changes[equipment.bonusCategory] ?: 0) +
                    equipment.bonusPoints

        val changeText = changes.entries
            .filter { it.value != 0 }
            .joinToString("\n") { entry ->

                val sign =
                    if (entry.value > 0) "+" else ""

                "$sign${entry.value} " +
                        entry.key.displayName
            }

        return "Replacing ${current.name}:\n" +
                changeText.ifBlank {
                    "No attribute changes"
                }
    }

    private fun showEquipDialog(
        equipment: Equipment
    ) {

        if (operationInProgress) return

        val message =
            "${equipment.description}\n\n" +
                    getComparisonText(equipment) +
                    "\n\nEquipping does not cost gold."

        AlertDialog.Builder(this)

            .setTitle(
                "${equipment.symbol} ${equipment.name}"
            )

            .setMessage(message)

            .setNegativeButton("Cancel", null)

            .setPositiveButton("Equip") { _, _ ->

                performEquipmentOperation {

                    when (
                        equipmentManager.equipEquipment(
                            equipment.id
                        )
                    ) {

                        EquipResult.SUCCESS ->
                            "${equipment.name} equipped!"

                        EquipResult.ALREADY_EQUIPPED ->
                            "Already equipped."

                        EquipResult.NOT_OWNED ->
                            "You do not own this item."

                        EquipResult.LEVEL_TOO_LOW ->
                            "Your character level is too low."

                        EquipResult.ITEM_NOT_FOUND ->
                            "Equipment not found."

                        EquipResult.HERO_NOT_FOUND ->
                            "Character not found."
                    }
                }
            }

            .show()
    }

    private fun unequipItem(type: EquipmentType) {

        if (operationInProgress) return

        performEquipmentOperation {

            equipmentManager.unequipEquipment(type)

            "${type.displayName} unequipped."
        }
    }

    private fun showUnequipAllDialog() {

        if (operationInProgress ||
            equippedItems.isEmpty()
        ) return

        AlertDialog.Builder(this)

            .setTitle("Unequip All")

            .setMessage(
                "Remove all currently equipped items? " +
                        "Your items will remain in your inventory."
            )

            .setNegativeButton("Cancel", null)

            .setPositiveButton("Unequip All") { _, _ ->

                performEquipmentOperation {

                    equipmentManager.unequipAll()

                    "All equipment removed."
                }
            }

            .show()
    }

    private fun performEquipmentOperation(
        operation: suspend () -> String
    ) {

        if (operationInProgress) return

        refreshJob?.cancel()

        operationInProgress = true

        renderInventory()

        lifecycleScope.launch {

            try {

                val message = operation()

                AchievementManager(
                    this@InventoryActivity
                ).refreshAchievements()

                loadInventoryData()

                showMessage(message)

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                android.util.Log.e(
                    "LifeQuestInventory",
                    "Equipment operation failed",
                    e
                )

                showMessage(
                    "Unable to finish operation. " +
                            "Please check your equipment."
                )

                refreshInventory()

            } finally {

                operationInProgress = false

                renderInventory()
            }
        }
    }

    private fun getRarityColor(
        rarity: EquipmentRarity
    ): Int {

        return when (rarity) {

            EquipmentRarity.COMMON ->
                R.color.rarity_common

            EquipmentRarity.UNCOMMON ->
                R.color.rarity_uncommon

            EquipmentRarity.RARE ->
                R.color.rarity_rare

            EquipmentRarity.EPIC ->
                R.color.rarity_epic

            EquipmentRarity.LEGENDARY ->
                R.color.rarity_legendary
        }
    }

    private fun showMessage(message: String) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}