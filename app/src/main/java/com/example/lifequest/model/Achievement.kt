package com.example.lifequest.model

data class Achievement(
    val id: String,
    val name: String,
    val description: String,
    val symbol: String,
    val category: String,
    val target: Int
)