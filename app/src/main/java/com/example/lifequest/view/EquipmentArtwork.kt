package com.example.lifequest.view

import android.content.Context
import android.graphics.drawable.LayerDrawable
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.lifequest.R
import com.example.lifequest.model.Equipment
import com.example.lifequest.model.EquipmentRarity

object EquipmentArtwork {

    fun getRarityColor(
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

    fun getRarityBackground(
        rarity: EquipmentRarity
    ): Int {

        return when (rarity) {

            EquipmentRarity.COMMON ->
                R.drawable.bg_rarity_common

            EquipmentRarity.UNCOMMON ->
                R.drawable.bg_rarity_uncommon

            EquipmentRarity.RARE ->
                R.drawable.bg_rarity_rare

            EquipmentRarity.EPIC ->
                R.drawable.bg_rarity_epic

            EquipmentRarity.LEGENDARY ->
                R.drawable.bg_rarity_legendary
        }
    }

    fun getPortrait(
        context: Context,
        equipmentId: String
    ): Int {

        return context.resources.getIdentifier(
            "equipment_$equipmentId",
            "drawable",
            context.packageName
        )
    }

    fun bindArtwork(
        symbolView: TextView,
        equipment: Equipment
    ) {

        val context = symbolView.context

        val imageResource = getPortrait(
            context,
            equipment.id
        )

        val frameResource = getRarityBackground(
            equipment.rarity
        )

        val frame = ContextCompat.getDrawable(
            context,
            frameResource
        )

        val artwork = if (imageResource != 0) {

            ContextCompat.getDrawable(
                context,
                imageResource
            )

        } else {

            null
        }

        symbolView.contentDescription =
            equipment.name

        symbolView.gravity =
            android.view.Gravity.CENTER

        val density =
            context.resources.displayMetrics.density

        val minimumSize =
            (56 * density).toInt()

        symbolView.minimumWidth = minimumSize
        symbolView.minimumHeight = minimumSize

        if (frame != null && artwork != null) {

            val layers = LayerDrawable(
                arrayOf(frame, artwork)
            )

            val inset = (4 * density).toInt()

            layers.setLayerInset(
                1,
                inset,
                inset,
                inset,
                inset
            )

            symbolView.background = layers

            symbolView.text = ""

        } else {

            symbolView.setBackgroundResource(
                frameResource
            )

            symbolView.text = equipment.symbol
        }
    }

    fun bindRarity(
        rarityView: TextView,
        equipment: Equipment
    ) {

        rarityView.text =
            "${equipment.rarity.displayName} · " +
                    equipment.type.displayName

        rarityView.setTextColor(
            ContextCompat.getColor(
                rarityView.context,
                getRarityColor(equipment.rarity)
            )
        )
    }
}