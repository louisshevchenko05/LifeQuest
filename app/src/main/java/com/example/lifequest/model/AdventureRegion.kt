package com.example.lifequest.model

data class AdventureRegion(
    val id: String,
    val name: String,
    val description: String,
    val symbol: String,
    val requiredLevel: Int,
    val bossId: String,
    val mapX: Float,
    val mapY: Float
)