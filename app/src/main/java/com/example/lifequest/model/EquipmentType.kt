package com.example.lifequest.model

enum class EquipmentType(
    val displayName: String,
    val symbol: String
) {

    WEAPON("Weapon", "⚔️"),

    ARMOR("Armor", "🛡️"),

    ACCESSORY("Accessory", "💍"),

    COMPANION("Companion", "🐉");

    override fun toString(): String {
        return displayName
    }
}