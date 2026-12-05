package com.example.lifequest

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.lifequest.data.HeroManager
import com.example.lifequest.model.Hero
import com.example.lifequest.model.HeroClass
import kotlinx.coroutines.launch

class CharacterCreationActivity : AppCompatActivity() {

    private lateinit var heroManager: HeroManager

    private var selectedClass = HeroClass.WARRIOR

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_character_creation)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.creation_root)
        ) { view, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.ime()
            )

            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            WindowInsetsCompat.CONSUMED
        }

        heroManager = HeroManager(this)

        val editHeroName =
            findViewById<EditText>(R.id.editHeroName)

        val classRadioGroup =
            findViewById<RadioGroup>(R.id.classRadioGroup)

        val buttonCreateHero =
            findViewById<Button>(R.id.buttonCreateHero)

        classRadioGroup.setOnCheckedChangeListener { _, checkedId ->

            selectedClass = when (checkedId) {

                R.id.radioWarrior -> HeroClass.WARRIOR

                R.id.radioMage -> HeroClass.MAGE

                R.id.radioRanger -> HeroClass.RANGER

                R.id.radioHealer -> HeroClass.HEALER

                else -> HeroClass.WARRIOR
            }

            updateClassPreview()
        }

        updateClassPreview()

        buttonCreateHero.setOnClickListener {

            val name = editHeroName.text.toString().trim()

            if (name.isBlank()) {

                editHeroName.error =
                    "Please enter a character name"

                editHeroName.requestFocus()

                return@setOnClickListener
            }

            val hero = Hero(
                name = name,
                heroClass = selectedClass
            )

            buttonCreateHero.isEnabled = false

            lifecycleScope.launch {

                try {

                    heroManager.saveHero(hero)

                    val intent = Intent(

                        this@CharacterCreationActivity,

                        MainActivity::class.java
                    )

                    startActivity(intent)

                    finish()

                } catch (e: kotlinx.coroutines.CancellationException) {

                    throw e

                } catch (e: Exception) {

                    buttonCreateHero.isEnabled = true

                    android.widget.Toast.makeText(

                        this@CharacterCreationActivity,

                        "Unable to save character",

                        android.widget.Toast.LENGTH_SHORT

                    ).show()
                }
            }
        }
    }

    private fun updateClassPreview() {

        findViewById<TextView>(
            R.id.textClassSymbol
        ).text = selectedClass.symbol

        findViewById<TextView>(
            R.id.textClassName
        ).text = selectedClass.displayName

        findViewById<TextView>(
            R.id.textClassDescription
        ).text =
            "${selectedClass.description}\n\n" +
                    "Specialty: " +
                    selectedClass.specialty.displayName +
                    "\n+1 attribute point on matching quests."

        findViewById<TextView>(
            R.id.textClassAttributes
        ).text = """
            Strength: ${selectedClass.strength}
            Knowledge: ${selectedClass.knowledge}
            Discipline: ${selectedClass.discipline}
            Endurance: ${selectedClass.endurance}
            Vitality: ${selectedClass.vitality}
            Creativity: ${selectedClass.creativity}
        """.trimIndent()
    }
}