package com.example.lifequest

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.lifequest.data.EquipmentManager
import com.example.lifequest.data.HeroManager
import com.example.lifequest.logic.AttributeProfile
import com.example.lifequest.logic.EquipmentCalculator
import com.example.lifequest.model.Equipment
import com.example.lifequest.model.EquipmentType
import com.example.lifequest.model.Hero
import com.example.lifequest.model.QuestCategory
import com.example.lifequest.view.CharacterArtwork
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class CharacterFragment :
    Fragment(R.layout.fragment_character) {

    private var refreshJob: Job? = null

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(view, savedInstanceState)

        view.findViewById<Button>(
            R.id.buttonOpenShop
        ).setOnClickListener {

            val intent = Intent(
                requireContext(),
                ShopActivity::class.java
            )

            startActivity(intent)
        }

        view.findViewById<Button>(
            R.id.buttonOpenInventory
        ).setOnClickListener {

            val intent = Intent(
                requireContext(),
                InventoryActivity::class.java
            )

            startActivity(intent)
        }
    }

    override fun onResume() {

        super.onResume()

        val currentView = view ?: return

        refreshJob?.cancel()

        refreshJob =
            viewLifecycleOwner.lifecycleScope.launch {

                displayHero(currentView)
            }
    }

    private suspend fun displayHero(view: View) {

        val heroManager =
            HeroManager(requireContext())

        val hero =
            heroManager.getHero() ?: return

        view.findViewById<TextView>(
            R.id.textHeroSymbol
        ).text = hero.heroClass.symbol

        view?.findViewById<ImageView>(
            R.id.imageCharacterPortrait
        )?.setImageResource(
            CharacterArtwork.getPortrait(
                hero.heroClass
            )
        )

        view.findViewById<TextView>(
            R.id.textHeroName
        ).text = hero.name

        view.findViewById<TextView>(
            R.id.textHeroClass
        ).text = hero.heroClass.displayName

        view.findViewById<TextView>(
            R.id.textHeroLevel
        ).text = "Level ${hero.level}"

        view.findViewById<TextView>(
            R.id.textHeroXp
        ).text =
            "${hero.xp} / ${hero.requiredXp} XP"

        view.findViewById<TextView>(
            R.id.textHeroGold
        ).text = "🪙 ${hero.gold} Gold"

        val progressBar =
            view.findViewById<ProgressBar>(
                R.id.progressHeroXp
            )

        progressBar.max = hero.requiredXp

        progressBar.progress = hero.xp

        val equipmentManager =
            EquipmentManager(requireContext())

        val ownedCount =
            equipmentManager.getOwnedIds().size

        val equippedItems =
            equipmentManager.getEquippedEquipment()

        view.findViewById<TextView>(
            R.id.textCharacterOwnedEquipment
        ).text = "Equipment owned: $ownedCount"

        view.findViewById<TextView>(
            R.id.textCharacterEquippedCount
        ).text = "Equipped: ${equippedItems.size} / 4"

        displayAttributes(
            view,
            hero,
            equippedItems
        )
    }

    private fun displayAttributes(

        view: View,

        hero: Hero,

        equippedItems: Map<EquipmentType, Equipment>

    ) {

        val attributes =
            AttributeProfile.getAttributes(hero)

        val specialization =
            AttributeProfile.getSpecializationTitle(hero)

        val effective =
            EquipmentCalculator.calculate(
                hero,
                equippedItems
            )

        view.findViewById<TextView>(
            R.id.textHeroSpecialization
        ).text =
            "Specialization: $specialization"

        view.findViewById<TextView>(
            R.id.textHeroSpecialty
        ).text =
            "★ Class specialty: " +
                    hero.heroClass.specialty.displayName

        view.findViewById<TextView>(
            R.id.textTotalAttributePoints
        ).text =
            "Total Base Points: ${effective.totalBase}\n" +
                    "Equipment Bonus: +${effective.totalBonus}\n" +
                    "Effective Power: ${effective.totalEffective}"

        val container =
            view.findViewById<LinearLayout>(
                R.id.layoutHeroAttributes
            )

        container.removeAllViews()

        val highestAttribute =
            QuestCategory.values().maxOf {

                effective.getEffective(it)
            }

        val progressMaximum =
            when {

                highestAttribute < 20 -> 20

                highestAttribute < 40 -> 40

                highestAttribute < 70 -> 70

                highestAttribute < 100 -> 100

                else ->
                    (highestAttribute / 50 + 1) * 50
            }

        attributes.forEach { (category, points) ->

            val itemView = layoutInflater.inflate(
                R.layout.item_attribute,
                container,
                false
            )

            val name =
                itemView.findViewById<TextView>(
                    R.id.textAttributeName
                )

            val value =
                itemView.findViewById<TextView>(
                    R.id.textAttributeValue
                )

            val mastery =
                itemView.findViewById<TextView>(
                    R.id.textAttributeMastery
                )

            val progress =
                itemView.findViewById<ProgressBar>(
                    R.id.progressAttribute
                )

            val specialtyMarker =
                if (
                    category == hero.heroClass.specialty
                ) " ★"
                else ""

            name.text =
                "${category.symbol} " +
                        category.displayName +
                        specialtyMarker

            val bonus =
                effective.getBonus(category)

            val effectivePoints =
                effective.getEffective(category)

            value.text =
                if (bonus > 0) {

                    "$points + $bonus = $effectivePoints"

                } else {

                    points.toString()
                }

            mastery.text =
                AttributeProfile.getMasteryRank(points)

            val color = ContextCompat.getColor(
                requireContext(),
                getAttributeColor(category)
            )

            value.setTextColor(color)

            progress.max = progressMaximum

            progress.progress = effectivePoints

            progress.progressTintList =
                ColorStateList.valueOf(color)

            container.addView(itemView)
        }
    }

    private fun getAttributeColor(

        category: QuestCategory

    ): Int {

        return when (category) {

            QuestCategory.STRENGTH ->
                R.color.attribute_strength

            QuestCategory.KNOWLEDGE ->
                R.color.attribute_knowledge

            QuestCategory.DISCIPLINE ->
                R.color.attribute_discipline

            QuestCategory.ENDURANCE ->
                R.color.attribute_endurance

            QuestCategory.VITALITY ->
                R.color.attribute_vitality

            QuestCategory.CREATIVITY ->
                R.color.attribute_creativity
        }
    }
}