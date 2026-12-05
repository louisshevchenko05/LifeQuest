package com.example.lifequest

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lifequest.adapter.EquipmentAdapter
import com.example.lifequest.data.EquipmentManager
import com.example.lifequest.data.HeroManager
import com.example.lifequest.model.Equipment
import com.example.lifequest.model.EquipmentType
import com.example.lifequest.model.Hero
import com.example.lifequest.model.PurchaseResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ShopActivity : AppCompatActivity() {

    private lateinit var equipmentManager:
            EquipmentManager

    private lateinit var heroManager:
            HeroManager

    private lateinit var equipmentAdapter:
            EquipmentAdapter

    private lateinit var filterSpinner:
            Spinner

    private var currentHero: Hero? = null

    private var ownedIds: Set<String> =
        emptySet()

    private var purchaseInProgress = false

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_shop)

        ViewCompat.setOnApplyWindowInsetsListener(

            findViewById(R.id.shop_root)

        ) { view, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            val padding =
                (16 * resources.displayMetrics.density)
                    .toInt()

            view.setPadding(

                bars.left + padding,

                bars.top + padding,

                bars.right + padding,

                bars.bottom + padding
            )

            WindowInsetsCompat.CONSUMED
        }

        equipmentManager = EquipmentManager(this)

        heroManager = HeroManager(this)

        filterSpinner =
            findViewById(R.id.spinnerEquipmentFilter)

        findViewById<Button>(
            R.id.buttonShopBack
        ).setOnClickListener {

            finish()
        }

        setupRecyclerView()

        setupFilters()

        refreshShop()
    }

    private fun setupRecyclerView() {

        equipmentAdapter = EquipmentAdapter(

            onBuy = { equipment ->

                if (!purchaseInProgress) {

                    showPurchaseDialog(equipment)
                }
            }
        )

        val recyclerView =
            findViewById<RecyclerView>(
                R.id.recyclerEquipment
            )

        val isTablet =
            resources.configuration.smallestScreenWidthDp >= 600

        if (isTablet) {

            val gridLayoutManager =
                GridLayoutManager(this, 1)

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
                        (220 * density).toInt()

                    val columnCount =
                        (availableWidth / minimumCardWidth)
                            .coerceIn(1, 4)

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

            val screenWidth =
                resources.configuration.screenWidthDp

            val columns = when {

                screenWidth >= 1000 -> 5

                screenWidth >= 840 -> 4

                screenWidth >= 600 -> 3

                screenWidth < 340 -> 1

                else -> 2
            }

            recyclerView.layoutManager =
                GridLayoutManager(this, columns)
        }

        recyclerView.adapter = equipmentAdapter
    }

    private fun setupFilters() {

        val filters = listOf(

            "All Equipment",

            "Weapons",

            "Armor",

            "Accessories",

            "Companions",

            "Owned Equipment",

            "Available to Buy"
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

                    renderShop()
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                    // No action required.
                }
            }
    }

    private fun refreshShop() {

        lifecycleScope.launch {

            try {

                loadShopData()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                android.util.Log.e(
                    "LifeQuestShop",
                    "Unable to load shop",
                    e
                )

                Toast.makeText(

                    this@ShopActivity,

                    "Unable to load shop",

                    Toast.LENGTH_SHORT

                ).show()
            }
        }
    }

    private suspend fun loadShopData() {

        currentHero = heroManager.getHero()

        ownedIds = equipmentManager.getOwnedIds()

        renderShop()
    }

    private fun renderShop() {

        val hero = currentHero ?: return

        val catalog =
            equipmentManager.getCatalog()

        findViewById<TextView>(
            R.id.textShopGold
        ).text = "🪙 ${hero.gold}"

        findViewById<TextView>(
            R.id.textShopLevel
        ).text = "Level ${hero.level}"

        findViewById<TextView>(
            R.id.textShopOwned
        ).text =
            "Equipment owned: " +
                    "${ownedIds.size} / ${catalog.size}"

        val filteredEquipment =

            when (filterSpinner.selectedItemPosition) {

                1 -> catalog.filter {

                    it.type == EquipmentType.WEAPON
                }

                2 -> catalog.filter {

                    it.type == EquipmentType.ARMOR
                }

                3 -> catalog.filter {

                    it.type == EquipmentType.ACCESSORY
                }

                4 -> catalog.filter {

                    it.type == EquipmentType.COMPANION
                }

                5 -> catalog.filter {

                    ownedIds.contains(it.id)
                }

                6 -> catalog.filter {

                    !ownedIds.contains(it.id) &&
                            hero.level >= it.requiredLevel &&
                            hero.gold >= it.price
                }

                else -> catalog
            }

        val sortedEquipment =
            filteredEquipment.sortedWith(

                compareBy<Equipment> {
                    it.requiredLevel
                }.thenBy {
                    it.price
                }
            )

        equipmentAdapter.updateEquipment(

            items = sortedEquipment,

            ownedIds = ownedIds,

            gold = hero.gold,

            level = hero.level
        )

        findViewById<TextView>(
            R.id.textShopItemCount
        ).text =
            "${sortedEquipment.size} items"

        findViewById<View>(
            R.id.textShopEmpty
        ).visibility =

            if (sortedEquipment.isEmpty())
                View.VISIBLE
            else
                View.GONE

        findViewById<View>(
            R.id.recyclerEquipment
        ).visibility =

            if (sortedEquipment.isEmpty())
                View.GONE
            else
                View.VISIBLE
    }

    private fun showPurchaseDialog(

        equipment: Equipment

    ) {

        val hero = currentHero ?: return

        if (purchaseInProgress) return

        val remainingGold =
            hero.gold - equipment.price

        val message = """
            ${equipment.description}

            Rarity: ${equipment.rarity.displayName}
            Type: ${equipment.type.displayName}

            Equipment bonus:
            ${equipment.bonusDescription}

            Price: ${equipment.price} Gold

            Current gold: ${hero.gold}
            Gold after purchase: $remainingGold
        """.trimIndent()

        AlertDialog.Builder(this)

            .setTitle(
                "${equipment.symbol} ${equipment.name}"
            )

            .setMessage(message)

            .setNegativeButton("Cancel", null)

            .setPositiveButton("Purchase") { _, _ ->

                purchaseItem(equipment)
            }

            .show()
    }

    private fun purchaseItem(

        equipment: Equipment

    ) {

        if (purchaseInProgress) return

        purchaseInProgress = true

        equipmentAdapter.setPurchaseInProgress(true)

        lifecycleScope.launch {

            try {

                val result =
                    equipmentManager.purchaseEquipment(
                        equipment.id
                    )

                loadShopData()

                when (result) {

                    PurchaseResult.SUCCESS -> {

                        showPurchaseSuccess(equipment)
                    }

                    PurchaseResult.INSUFFICIENT_GOLD -> {

                        showMessage(
                            "You don't have enough gold."
                        )
                    }

                    PurchaseResult.LEVEL_TOO_LOW -> {

                        showMessage(
                            "Your character level is too low."
                        )
                    }

                    PurchaseResult.ALREADY_OWNED -> {

                        showMessage(
                            "You already own this equipment."
                        )
                    }

                    PurchaseResult.ITEM_NOT_FOUND -> {

                        showMessage(
                            "Equipment not found."
                        )
                    }

                    PurchaseResult.HERO_NOT_FOUND -> {

                        showMessage(
                            "Character not found."
                        )
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                android.util.Log.e(

                    "LifeQuestShop",

                    "Purchase or refresh failed",

                    e
                )

                showMessage(
                    "Unable to finish purchase display. " +
                            "Check your balance and owned items."
                )

                refreshShop()

            } finally {

                purchaseInProgress = false

                equipmentAdapter
                    .setPurchaseInProgress(false)
            }
        }
    }

    private fun showPurchaseSuccess(

        equipment: Equipment

    ) {

        val message = """
            ${equipment.name} has been added to your collection.

            Gold spent: ${equipment.price}

            Potential equipment bonus:
            ${equipment.bonusDescription}

            Thank you for your purchase, adventurer!
        """.trimIndent()

        AlertDialog.Builder(this)

            .setTitle("🎉 Purchase Successful!")

            .setMessage(message)

            .setPositiveButton("Continue", null)

            .show()
    }

    private fun showMessage(message: String) {

        Toast.makeText(

            this,

            message,

            Toast.LENGTH_SHORT

        ).show()
    }
}