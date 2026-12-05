package com.example.lifequest.model

data class BattleState(

    val boss: Boss,

    val stats: CombatStats,

    val heroHp: Int = stats.maxHp,

    val bossHp: Int = boss.maxHp,

    val energy: Int = 100,

    val turn: Int = 1,

    val status: BattleStatus =
        BattleStatus.ONGOING,

    val logs: List<String> = emptyList()
)