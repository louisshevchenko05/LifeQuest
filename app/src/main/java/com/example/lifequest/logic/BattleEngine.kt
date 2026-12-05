package com.example.lifequest.logic

import com.example.lifequest.model.BattleAction
import com.example.lifequest.model.BattleState
import com.example.lifequest.model.BattleStatus
import com.example.lifequest.model.Boss
import com.example.lifequest.model.CombatStats
import kotlin.random.Random

object BattleEngine {

    fun startBattle(
        boss: Boss,
        stats: CombatStats
    ): BattleState {

        return BattleState(
            boss = boss,
            stats = stats,
            logs = listOf(
                "${boss.name} challenges you!"
            )
        )
    }

    fun performAction(
        state: BattleState,
        action: BattleAction
    ): BattleState {

        if (state.status != BattleStatus.ONGOING) {
            return state
        }

        if (action == BattleAction.SKILL &&
            state.energy < 30
        ) {
            return state
        }

        if (action == BattleAction.RECOVER &&
            state.energy < 25
        ) {
            return state
        }

        var heroHp = state.heroHp

        var bossHp = state.bossHp

        var energy = state.energy

        var defending = false

        val logs = mutableListOf<String>()

        logs.add("Turn ${state.turn}")

        when (action) {

            BattleAction.ATTACK -> {

                var damage =
                    (state.stats.attack -
                            state.boss.defense)
                        .coerceAtLeast(1)

                val critical =
                    Random.nextInt(100) <
                            state.stats.criticalChance

                if (critical) {

                    damage = damage * 3 / 2

                    logs.add("Critical hit!")
                }

                bossHp -= damage

                energy += 10

                logs.add(
                    "You dealt $damage damage."
                )
            }

            BattleAction.SKILL -> {

                val damage =
                    (state.stats.skillPower -
                            state.boss.defense / 2)
                        .coerceAtLeast(1)

                bossHp -= damage

                energy -= 30

                logs.add(
                    "${state.stats.skillName} " +
                            "dealt $damage damage!"
                )
            }

            BattleAction.DEFEND -> {

                defending = true

                energy += 20

                logs.add(
                    "You prepare to defend."
                )
            }

            BattleAction.RECOVER -> {

                val previousHp = heroHp

                heroHp =
                    (heroHp + state.stats.recovery)
                        .coerceAtMost(
                            state.stats.maxHp
                        )

                energy -= 25

                logs.add(
                    "Recovered " +
                            "${heroHp - previousHp} HP."
                )
            }
        }

        energy = energy.coerceIn(0, 100)

        bossHp = bossHp.coerceAtLeast(0)

        if (bossHp == 0) {

            logs.add(
                "${state.boss.name} defeated!"
            )

            return state.copy(
                heroHp = heroHp,
                bossHp = 0,
                energy = energy,
                status = BattleStatus.VICTORY,
                logs = state.logs + logs
            )
        }

        var incomingDamage =
            (
                    state.boss.attack +
                            Random.nextInt(-3, 4) -
                            state.stats.defense
                    ).coerceAtLeast(1)

        if (defending) {

            incomingDamage =
                (incomingDamage / 4)
                    .coerceAtLeast(1)
        }

        heroHp =
            (heroHp - incomingDamage)
                .coerceAtLeast(0)

        logs.add(
            "${state.boss.name} dealt " +
                    "$incomingDamage damage."
        )

        val status =
            if (heroHp == 0) {

                logs.add("You were defeated.")

                BattleStatus.DEFEAT

            } else {

                BattleStatus.ONGOING
            }

        return state.copy(
            heroHp = heroHp,
            bossHp = bossHp,
            energy = energy,
            turn = if (
                status == BattleStatus.ONGOING
            ) {
                state.turn + 1
            } else {
                state.turn
            },
            status = status,
            logs = state.logs + logs
        )
    }
}