package com.example.lifequest.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.lifequest.R
import com.example.lifequest.model.Equipment
import com.example.lifequest.view.EquipmentArtwork

class EquipmentAdapter(

    private val onBuy: (Equipment) -> Unit

) : RecyclerView.Adapter<
        EquipmentAdapter.EquipmentViewHolder>() {

    private var equipmentList: List<Equipment> =
        emptyList()

    private var ownedIds: Set<String> =
        emptySet()

    private var heroGold = 0

    private var heroLevel = 1

    private var purchaseInProgress = false

    class EquipmentViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val symbol: TextView =
            view.findViewById(R.id.textEquipmentSymbol)

        val rarity: TextView =
            view.findViewById(R.id.textEquipmentRarity)

        val name: TextView =
            view.findViewById(R.id.textEquipmentName)

        val type: TextView =
            view.findViewById(R.id.textEquipmentType)

        val bonus: TextView =
            view.findViewById(R.id.textEquipmentBonus)

        val level: TextView =
            view.findViewById(R.id.textEquipmentLevel)

        val buy: Button =
            view.findViewById(R.id.buttonBuyEquipment)
    }

    override fun onCreateViewHolder(

        parent: ViewGroup,

        viewType: Int

    ): EquipmentViewHolder {

        val view = LayoutInflater.from(parent.context)

            .inflate(
                R.layout.item_equipment,
                parent,
                false
            )

        return EquipmentViewHolder(view)
    }

    override fun getItemCount(): Int {

        return equipmentList.size
    }

    override fun onBindViewHolder(

        holder: EquipmentViewHolder,

        position: Int

    ) {

        val equipment = equipmentList[position]

        val context = holder.itemView.context

        EquipmentArtwork.bindArtwork(
            holder.symbol,
            equipment
        )

        holder.rarity.text =
            equipment.rarity.displayName

        holder.rarity.setTextColor(
            ContextCompat.getColor(
                context,
                EquipmentArtwork.getRarityColor(
                    equipment.rarity
                )
            )
        )

        holder.name.text = equipment.name

        holder.type.text =
            equipment.type.displayName

        holder.bonus.text =
            equipment.bonusDescription

        holder.level.text =
            "Required Lv. ${equipment.requiredLevel}"

        val isOwned =
            ownedIds.contains(equipment.id)

        val levelLocked =
            heroLevel < equipment.requiredLevel

        val insufficientGold =
            heroGold < equipment.price

        holder.buy.text = when {

            isOwned -> "✓ Owned"

            levelLocked -> "Level locked"

            insufficientGold ->
                "Need ${equipment.price} Gold"

            else -> "${equipment.price} Gold"
        }

        val canBuy =
            !isOwned &&
                    !levelLocked &&
                    !insufficientGold &&
                    !purchaseInProgress

        holder.buy.isEnabled = canBuy

        val backgroundColor =

            ContextCompat.getColor(

                context,

                if (canBuy)
                    R.color.primary_gold
                else
                    R.color.surface_light
            )

        holder.buy.backgroundTintList =
            ColorStateList.valueOf(backgroundColor)

        val textColor =

            ContextCompat.getColor(

                context,

                when {

                    isOwned ->
                        R.color.success_green

                    canBuy ->
                        R.color.background_dark

                    else ->
                        R.color.text_secondary
                }
            )

        holder.buy.setTextColor(textColor)

        holder.buy.setOnClickListener {

            if (!purchaseInProgress) {

                onBuy(equipment)
            }
        }
    }

    fun updateEquipment(

        items: List<Equipment>,

        ownedIds: Set<String>,

        gold: Int,

        level: Int

    ) {

        equipmentList = items.toList()

        this.ownedIds = ownedIds.toSet()

        heroGold = gold

        heroLevel = level

        notifyDataSetChanged()
    }

    fun setPurchaseInProgress(inProgress: Boolean) {

        purchaseInProgress = inProgress

        notifyDataSetChanged()
    }
}