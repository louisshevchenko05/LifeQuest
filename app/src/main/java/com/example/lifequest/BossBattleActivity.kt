package com.example.lifequest

import android.graphics.drawable.LayerDrawable
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import com.example.lifequest.data.AchievementManager
import com.example.lifequest.data.BossManager
import com.example.lifequest.data.HeroManager
import com.example.lifequest.logic.BattleEngine
import com.example.lifequest.model.Achievement
import com.example.lifequest.model.AdventureRegion
import com.example.lifequest.model.BattleAction
import com.example.lifequest.model.BattleState
import com.example.lifequest.model.BattleStatus
import com.example.lifequest.model.BossRewardResult
import com.example.lifequest.view.BattleAnimations
import com.example.lifequest.view.BossArtwork
import com.example.lifequest.view.CelebrationDialog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

class BossBattleActivity : AppCompatActivity() {

    private lateinit var bossManager: BossManager

    private var bossId = ""

    private var battleId = ""

    private var battleState: BattleState? = null

    private var busy = false

    private var resultSaved = false

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_boss_battle)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.battle_root)
        ) { view, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            WindowInsetsCompat.CONSUMED
        }

        bossManager = BossManager(this)

        bossId =
            intent.getStringExtra("boss_id") ?: ""

        if (bossId.isBlank()) {
            finish()
            return
        }

        setupButtons()

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {
                    requestExit()
                }
            }
        )

        startBattle()
    }

    private fun setupButtons() {

        findViewById<Button>(
            R.id.buttonBattleBack
        ).setOnClickListener {
            requestExit()
        }

        findViewById<Button>(
            R.id.buttonBattleAttack
        ).setOnClickListener {
            performAction(BattleAction.ATTACK)
        }

        findViewById<Button>(
            R.id.buttonBattleSkill
        ).setOnClickListener {
            performAction(BattleAction.SKILL)
        }

        findViewById<Button>(
            R.id.buttonBattleDefend
        ).setOnClickListener {
            performAction(BattleAction.DEFEND)
        }

        findViewById<Button>(
            R.id.buttonBattleRecover
        ).setOnClickListener {
            performAction(BattleAction.RECOVER)
        }

        findViewById<Button>(
            R.id.buttonBattleRestart
        ).setOnClickListener {
            if (resultSaved) {
                startBattle()
            }
        }

        findViewById<Button>(
            R.id.buttonBattleRetrySave
        ).setOnClickListener {
            saveBattleResult()
        }
    }

    private fun startBattle() {

        if (busy) return

        busy = true

        resultSaved = false

        battleState = null

        val animatedViews = listOf(
            R.id.textBattleBossDamage,
            R.id.textBattleHeroDamage,
            R.id.textBattleBossSymbol,
            R.id.textBattleHeroPortrait
        )

        animatedViews.forEach { viewId ->

            findViewById<View>(viewId).apply {

                animate().cancel()

                alpha = 1f

                translationX = 0f
                translationY = 0f

                scaleX = 1f
                scaleY = 1f
            }
        }

        findViewById<View>(
            R.id.textBattleBossDamage
        ).visibility = View.GONE

        findViewById<View>(
            R.id.textBattleHeroDamage
        ).visibility = View.GONE

        battleId = UUID.randomUUID().toString()

        findViewById<View>(
            R.id.textBattleResult
        ).visibility = View.GONE

        findViewById<View>(
            R.id.buttonBattleRestart
        ).visibility = View.GONE

        findViewById<View>(
            R.id.buttonBattleRetrySave
        ).visibility = View.GONE

        updateButtons()

        lifecycleScope.launch {

            try {

                val state =
                    bossManager.createBattle(bossId)

                if (state == null) {

                    showMessage(
                        "This boss is unavailable."
                    )

                    finish()

                    return@launch
                }

                val hero =
                    HeroManager(
                        this@BossBattleActivity
                    ).getHero()

                findViewById<TextView>(
                    R.id.textBattleHero
                ).text = hero?.let {

                    "${it.heroClass.symbol} " +
                            "${it.name} · Lv. ${it.level}"

                } ?: "Your Adventurer"

                val heroPortrait =
                    findViewById<TextView>(
                        R.id.textBattleHeroPortrait
                    )

                heroPortrait.setBackgroundResource(
                    R.drawable.bg_hero_portrait
                )

                heroPortrait.text =
                    hero?.heroClass?.symbol ?: "⚔️"

                if (hero != null) {

                    val portraitName =
                        "portrait_" +
                                hero.heroClass.name.lowercase(
                                    Locale.ROOT
                                )

                    val portraitId =
                        resources.getIdentifier(
                            portraitName,
                            "drawable",
                            packageName
                        )

                    if (portraitId != 0) {

                        val frame = ContextCompat.getDrawable(
                            this@BossBattleActivity,
                            R.drawable.bg_hero_portrait
                        )

                        val artwork = ContextCompat.getDrawable(
                            this@BossBattleActivity,
                            portraitId
                        )

                        if (frame != null && artwork != null) {

                            val layers = LayerDrawable(
                                arrayOf(frame, artwork)
                            )

                            val inset =
                                (3 * resources.displayMetrics.density)
                                    .toInt()

                            layers.setLayerInset(
                                1,
                                inset,
                                inset,
                                inset,
                                inset
                            )

                            heroPortrait.background = layers
                            heroPortrait.text = ""
                        }
                    }
                }

                battleState = state

                renderBattle()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                android.util.Log.e(
                    "LifeQuestBattle",
                    "Unable to start battle",
                    e
                )

                showMessage(
                    "Unable to start battle."
                )

                finish()

            } finally {

                busy = false

                updateButtons()
            }
        }
    }

    private fun performAction(
        action: BattleAction
    ) {

        if (busy) return

        val previousState =
            battleState ?: return

        if (
            previousState.status !=
            BattleStatus.ONGOING
        ) return

        val newState =
            BattleEngine.performAction(
                previousState,
                action
            )

        if (newState === previousState) return

        battleState = newState

        renderBattle()

        playCombatAnimation(
            previousState,
            newState,
            action
        )

        if (
            newState.status !=
            BattleStatus.ONGOING
        ) {

            saveBattleResult()
        }
    }

    private fun playCombatAnimation(
        previousState: BattleState,
        newState: BattleState,
        action: BattleAction
    ) {

        val bossPortrait =
            findViewById<TextView>(
                R.id.textBattleBossSymbol
            )

        val heroPortrait =
            findViewById<TextView>(
                R.id.textBattleHeroPortrait
            )

        val bossDamageText =
            findViewById<TextView>(
                R.id.textBattleBossDamage
            )

        val heroDamageText =
            findViewById<TextView>(
                R.id.textBattleHeroDamage
            )

        val newLogs =
            newState.logs.drop(
                previousState.logs.size
            )

        val bossDamage =
            (previousState.bossHp -
                    newState.bossHp)
                .coerceAtLeast(0)

        val critical =
            newLogs.any {
                it == "Critical hit!"
            }

        val incomingDamageRegex =
            Regex("""dealt (\d+) damage\.""")

        val recoveryRegex =
            Regex("""Recovered (\d+) HP\.""")

        val incomingDamage =
            newLogs.lastOrNull {

                it.startsWith(
                    "${newState.boss.name} dealt "
                )

            }?.let {

                incomingDamageRegex.find(it)
                    ?.groupValues
                    ?.getOrNull(1)
                    ?.toIntOrNull()

            } ?: 0

        val recoveredHp =
            newLogs.firstNotNullOfOrNull {

                recoveryRegex.find(it)
                    ?.groupValues
                    ?.getOrNull(1)
                    ?.toIntOrNull()

            } ?: 0

        when (action) {

            BattleAction.ATTACK -> {

                BattleAnimations.pulse(
                    heroPortrait,
                    1.08f
                )
            }

            BattleAction.SKILL -> {

                BattleAnimations.pulse(
                    heroPortrait,
                    1.18f
                )
            }

            BattleAction.DEFEND -> {

                BattleAnimations.pulse(
                    heroPortrait,
                    1.05f
                )
            }

            BattleAction.RECOVER -> {

                BattleAnimations.pulse(
                    heroPortrait,
                    1.10f
                )
            }
        }

        if (bossDamage > 0) {

            BattleAnimations.attack(
                bossPortrait
            )

            BattleAnimations.showDamage(
                bossDamageText,
                bossDamage,
                critical
            )
        }

        if (incomingDamage > 0) {

            BattleAnimations.attack(
                heroPortrait
            )
        }

        when {

            recoveredHp > 0 &&
                    incomingDamage > 0 -> {

                BattleAnimations.showFloatingText(
                    heroDamageText,
                    "+$recoveredHp HP\n" +
                            "-$incomingDamage HP",
                    android.graphics.Color.parseColor(
                        "#F1D99D"
                    )
                )
            }

            recoveredHp > 0 -> {

                BattleAnimations.showHealing(
                    heroDamageText,
                    recoveredHp
                )
            }

            incomingDamage > 0 -> {

                BattleAnimations.showDamage(
                    heroDamageText,
                    incomingDamage
                )
            }

            action == BattleAction.DEFEND -> {

                BattleAnimations.showFloatingText(
                    heroDamageText,
                    "DEFEND",
                    android.graphics.Color.parseColor(
                        "#6495C9"
                    )
                )
            }
        }
    }

    private fun updateProgressSmoothly(
        progressBar: ProgressBar,
        value: Int
    ) {

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.N
        ) {

            progressBar.setProgress(
                value,
                true
            )

        } else {

            progressBar.progress = value
        }
    }

    private fun renderBattle() {

        val state = battleState ?: return

        findViewById<TextView>(
            R.id.textBattleTurn
        ).text = "Turn ${state.turn}"

        BossArtwork.bindArtwork(
            findViewById<TextView>(
                R.id.textBattleBossSymbol
            ),
            state.boss
        )

        findViewById<TextView>(
            R.id.textBattleBossName
        ).text = state.boss.name

        findViewById<TextView>(
            R.id.textBattleBossRegion
        ).text = state.boss.region

        findViewById<TextView>(
            R.id.textBattleBossHp
        ).text =
            "${state.bossHp} / ${state.boss.maxHp} HP"

        findViewById<ProgressBar>(
            R.id.progressBattleBossHp
        ).apply {

            max = state.boss.maxHp

            updateProgressSmoothly(
                this,
                state.bossHp
            )
        }

        findViewById<TextView>(
            R.id.textBattleHeroHp
        ).text =
            "Health: ${state.heroHp} / " +
                    state.stats.maxHp

        findViewById<ProgressBar>(
            R.id.progressBattleHeroHp
        ).apply {

            max = state.stats.maxHp

            updateProgressSmoothly(
                this,
                state.heroHp
            )
        }

        findViewById<TextView>(
            R.id.textBattleEnergy
        ).text =
            "Skill Energy: ${state.energy} / 100"

        updateProgressSmoothly(
            findViewById<ProgressBar>(
                R.id.progressBattleEnergy
            ),
            state.energy
        )

        findViewById<TextView>(
            R.id.textBattleCombatStats
        ).text =
            "Attack: ${state.stats.attack} · " +
                    "Defense: ${state.stats.defense}\n" +
                    "Skill Power: ${state.stats.skillPower} · " +
                    "Critical: ${state.stats.criticalChance}%"

        findViewById<Button>(
            R.id.buttonBattleSkill
        ).text =
            "${state.stats.skillName}\n30 Energy"

        findViewById<Button>(
            R.id.buttonBattleRecover
        ).text = "✨ Recover\n25 Energy"

        findViewById<TextView>(
            R.id.textBattleLog
        ).text =
            state.logs.takeLast(8)
                .joinToString("\n")

        updateButtons()
    }

    private fun updateButtons() {

        val state = battleState

        val ongoing =
            !busy &&
                    state?.status ==
                    BattleStatus.ONGOING

        findViewById<Button>(
            R.id.buttonBattleAttack
        ).isEnabled = ongoing

        findViewById<Button>(
            R.id.buttonBattleDefend
        ).isEnabled = ongoing

        findViewById<Button>(
            R.id.buttonBattleSkill
        ).isEnabled =
            ongoing && (state?.energy ?: 0) >= 30

        findViewById<Button>(
            R.id.buttonBattleRecover
        ).isEnabled =
            ongoing && (state?.energy ?: 0) >= 25
    }

    private fun saveBattleResult() {

        if (busy || resultSaved) return

        val state = battleState ?: return

        if (
            state.status == BattleStatus.ONGOING
        ) return

        busy = true

        updateButtons()

        findViewById<View>(
            R.id.buttonBattleRetrySave
        ).visibility = View.GONE

        lifecycleScope.launch {

            try {

                val previousRegions =
                    CelebrationDialog.getUnlockedRegionIds(
                        this@BossBattleActivity
                    )

                val result =
                    bossManager.finishBattle(
                        battleId,
                        state
                    )

                resultSaved = true

                var newAchievements =
                    emptyList<Achievement>()

                try {

                    newAchievements =
                        AchievementManager(
                            this@BossBattleActivity
                        ).refreshAchievements(
                            newlyUnlockedOnly = true
                        ).map { progress ->
                            progress.achievement
                        }

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    android.util.Log.e(
                        "LifeQuestAchievements",
                        "Achievement refresh failed",
                        e
                    )
                }

                val newRegions =
                    CelebrationDialog.getNewRegions(
                        this@BossBattleActivity,
                        previousRegions
                    )

                displayResult(
                    result,
                    newAchievements,
                    newRegions
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                android.util.Log.e(
                    "LifeQuestBattle",
                    "Unable to save battle",
                    e
                )

                findViewById<View>(
                    R.id.buttonBattleRetrySave
                ).visibility = View.VISIBLE

                showMessage(
                    "Unable to save result. Please retry."
                )

            } finally {

                busy = false

                updateButtons()
            }
        }
    }

    private fun displayResult(
        result: BossRewardResult,
        newAchievements: List<Achievement> = emptyList(),
        newRegions: List<AdventureRegion> = emptyList()
    ) {

        val resultText =
            findViewById<TextView>(
                R.id.textBattleResult
            )

        val message = when {

            !result.victory -> {

                "Defeated\n\n" +
                        "Complete quests and upgrade " +
                        "your equipment before trying again."
            }

            result.firstVictory -> {

                var text =
                    "🏆 First Victory!\n\n" +
                            "+${result.xpEarned} XP\n" +
                            "+${result.goldEarned} Gold"

                val reward = result.rewardResult

                if (reward?.hasLeveledUp == true) {

                    text +=
                        "\n\nLEVEL UP!\n" +
                                "Level ${reward.previousLevel} " +
                                "→ ${reward.newLevel}"
                }

                text
            }

            else -> {

                "🏆 Victory!\n\n" +
                        "Boss defeated again.\n" +
                        "First victory rewards already claimed."
            }
        }

        resultText.text = message

        resultText.setTextColor(
            ContextCompat.getColor(
                this,
                if (result.victory)
                    R.color.primary_gold
                else
                    R.color.health_red
            )
        )

        resultText.visibility = View.VISIBLE

        resultText.animate().cancel()

        resultText.alpha = 0f

        resultText.scaleX = 0.85f
        resultText.scaleY = 0.85f

        resultText.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(400)
            .start()

        findViewById<View>(
            R.id.buttonBattleRestart
        ).visibility = View.VISIBLE

        val resultDialog =
            AlertDialog.Builder(this)

                .setTitle(
                    if (result.victory)
                        "Battle Won!"
                    else
                        "Battle Lost"
                )

                .setMessage(message)

                .setPositiveButton("Continue", null)

                .create()

        resultDialog.setOnDismissListener {

            if (
                !isFinishing &&
                !isDestroyed &&
                lifecycle.currentState.isAtLeast(
                    Lifecycle.State.RESUMED
                )
            ) {

                CelebrationDialog.show(
                    this,
                    newAchievements,
                    newRegions
                )
            }
        }

        resultDialog.show()
    }

    private fun requestExit() {
        if (busy) {

            showMessage("Saving or loading battle...")

            return
        }

        val state = battleState

        if (state == null || resultSaved) {

            finish()

            return
        }

        val message =
            if (state.status == BattleStatus.ONGOING) {

                "Leave this battle? " +
                        "Current battle progress will be lost."

            } else {

                "The battle result is not confirmed saved. " +
                        "You can retry saving it before leaving."
            }

        AlertDialog.Builder(this)

            .setTitle("Leave Battle?")

            .setMessage(message)

            .setNegativeButton("Stay", null)

            .setPositiveButton("Leave") { _, _ ->

                finish()
            }

            .show()
    }

    private fun showMessage(message: String) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}