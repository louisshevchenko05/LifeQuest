package com.example.lifequest.model

data class BossRewardResult(

    val victory: Boolean,

    val firstVictory: Boolean,

    val xpEarned: Int,

    val goldEarned: Int,

    val rewardResult: RewardResult? = null
)