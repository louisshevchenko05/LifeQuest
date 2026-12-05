package com.example.lifequest.data

import com.example.lifequest.model.Equipment
import com.example.lifequest.model.EquipmentRarity
import com.example.lifequest.model.EquipmentType
import com.example.lifequest.model.QuestCategory

object EquipmentCatalog {

    val items = listOf(

        // WEAPONS

        Equipment(
            "iron_sword",
            "Iron Sword",
            "A reliable sword for new adventurers.",
            "🗡️",
            EquipmentType.WEAPON,
            EquipmentRarity.COMMON,
            50, 1,
            QuestCategory.STRENGTH, 3
        ),

        Equipment(
            "apprentice_staff",
            "Apprentice Staff",
            "A staff used by aspiring scholars.",
            "🪄",
            EquipmentType.WEAPON,
            EquipmentRarity.UNCOMMON,
            80, 2,
            QuestCategory.KNOWLEDGE, 4
        ),

        Equipment(
            "rangers_bow",
            "Ranger's Bow",
            "A lightweight bow for skilled explorers.",
            "🏹",
            EquipmentType.WEAPON,
            EquipmentRarity.RARE,
            120, 3,
            QuestCategory.ENDURANCE, 5
        ),

        Equipment(
            "dragonblade",
            "Dragonblade",
            "A legendary blade forged in dragonfire.",
            "🔥",
            EquipmentType.WEAPON,
            EquipmentRarity.LEGENDARY,
            600, 12,
            QuestCategory.STRENGTH, 18
        ),

        // ARMOR

        Equipment(
            "leather_armor",
            "Leather Armor",
            "Simple protection for a new journey.",
            "🦺",
            EquipmentType.ARMOR,
            EquipmentRarity.COMMON,
            50, 1,
            QuestCategory.VITALITY, 3
        ),

        Equipment(
            "forest_cloak",
            "Forest Cloak",
            "A cloak designed for long journeys.",
            "🧥",
            EquipmentType.ARMOR,
            EquipmentRarity.UNCOMMON,
            100, 2,
            QuestCategory.ENDURANCE, 4
        ),

        Equipment(
            "guardian_shield",
            "Guardian Shield",
            "A sturdy shield carried by guardians.",
            "🛡️",
            EquipmentType.ARMOR,
            EquipmentRarity.RARE,
            150, 4,
            QuestCategory.VITALITY, 6
        ),

        Equipment(
            "celestial_armor",
            "Celestial Armor",
            "Enchanted armor blessed by the stars.",
            "🌟",
            EquipmentType.ARMOR,
            EquipmentRarity.EPIC,
            450, 10,
            QuestCategory.VITALITY, 14
        ),

        // ACCESSORIES

        Equipment(
            "copper_ring",
            "Copper Ring",
            "A humble ring symbolizing discipline.",
            "💍",
            EquipmentType.ACCESSORY,
            EquipmentRarity.COMMON,
            40, 1,
            QuestCategory.DISCIPLINE, 2
        ),

        Equipment(
            "artists_amulet",
            "Artist's Amulet",
            "An amulet that inspires imagination.",
            "📿",
            EquipmentType.ACCESSORY,
            EquipmentRarity.UNCOMMON,
            100, 3,
            QuestCategory.CREATIVITY, 5
        ),

        Equipment(
            "ancient_spellbook",
            "Ancient Spellbook",
            "Contains knowledge from forgotten ages.",
            "📕",
            EquipmentType.ACCESSORY,
            EquipmentRarity.EPIC,
            250, 5,
            QuestCategory.KNOWLEDGE, 10
        ),

        Equipment(
            "royal_crown",
            "Royal Crown",
            "A crown awarded to disciplined leaders.",
            "👑",
            EquipmentType.ACCESSORY,
            EquipmentRarity.LEGENDARY,
            500, 10,
            QuestCategory.DISCIPLINE, 15
        ),

        // COMPANIONS

        Equipment(
            "forest_fox",
            "Forest Fox",
            "A curious companion full of imagination.",
            "🦊",
            EquipmentType.COMPANION,
            EquipmentRarity.UNCOMMON,
            80, 2,
            QuestCategory.CREATIVITY, 4
        ),

        Equipment(
            "wise_owl",
            "Wise Owl",
            "A loyal companion that values knowledge.",
            "🦉",
            EquipmentType.COMPANION,
            EquipmentRarity.RARE,
            180, 4,
            QuestCategory.KNOWLEDGE, 7
        ),

        Equipment(
            "spirit_wolf",
            "Spirit Wolf",
            "A tireless companion of the wilderness.",
            "🐺",
            EquipmentType.COMPANION,
            EquipmentRarity.EPIC,
            350, 7,
            QuestCategory.ENDURANCE, 12
        ),

        Equipment(
            "dragon_companion",
            "Dragon Companion",
            "A magnificent companion of legends.",
            "🐉",
            EquipmentType.COMPANION,
            EquipmentRarity.LEGENDARY,
            750, 15,
            QuestCategory.CREATIVITY, 20
        )
    )

    fun getById(id: String): Equipment? {

        return items.find {
            it.id == id
        }
    }
}