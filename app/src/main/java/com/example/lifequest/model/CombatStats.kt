package com.example.lifequest.model

data class CombatStats(

    val maxHp: Int,

    val attack: Int,

    val defense: Int,

    val skillPower: Int,

    val recovery: Int,

    val criticalChance: Int,

    val skillName: String
)