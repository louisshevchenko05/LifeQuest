package com.example.lifequest.model

data class Boss(
    val id: String,
    val name: String,
    val description: String,
    val symbol: String,
    val region: String,
    val requiredLevel: Int,
    val maxHp: Int,
    val attack: Int,
    val defense: Int,
    val xpReward: Int,
    val goldReward: Int
)