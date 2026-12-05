package com.example.lifequest

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.lifequest.data.DataMigrationManager
import com.example.lifequest.data.HeroManager
import com.example.lifequest.notification.NotificationHelper
import com.example.lifequest.notification.ReminderScheduler
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        NotificationHelper.createChannels(this)
        setContentView(R.layout.activity_main)

        lifecycleScope.launch {

            try {

                DataMigrationManager(
                    this@MainActivity
                ).migrateIfNeeded()

                val heroManager =
                    HeroManager(this@MainActivity)

                if (!heroManager.hasHero()) {

                    val intent = Intent(

                        this@MainActivity,

                        CharacterCreationActivity::class.java
                    )

                    startActivity(intent)

                    finish()

                    return@launch
                }

                initializeMainScreen(savedInstanceState)

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                android.util.Log.e(
                    "LifeQuestDatabase",
                    "Database initialization failed",
                    e
                )

                Toast.makeText(

                    this@MainActivity,

                    "Unable to initialize LifeQuest database.",

                    Toast.LENGTH_LONG

                ).show()

                finish()
            }
        }
    }

    private fun initializeMainScreen(
        savedInstanceState: Bundle?
    ) {

        enableEdgeToEdge()


        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(

                systemBars.left,

                systemBars.top,

                systemBars.right,

                systemBars.bottom
            )

            WindowInsetsCompat.CONSUMED
        }

        bottomNavigation =
            findViewById(R.id.bottom_navigation)

        val restoredTab =
            when (
                supportFragmentManager.findFragmentById(
                    R.id.fragment_container
                )
            ) {

                is QuestsFragment -> R.id.nav_quests

                is CharacterFragment -> R.id.nav_character

                is AdventureFragment -> R.id.nav_adventure

                is StatsFragment -> R.id.nav_stats

                else -> R.id.nav_home
            }

        bottomNavigation.selectedItemId = restoredTab

        bottomNavigation.setOnItemSelectedListener { item ->

            val fragment = when (item.itemId) {

                R.id.nav_home -> HomeFragment()

                R.id.nav_quests -> QuestsFragment()

                R.id.nav_character -> CharacterFragment()

                R.id.nav_adventure -> AdventureFragment()

                R.id.nav_stats -> StatsFragment()

                else -> return@setOnItemSelectedListener false
            }

            loadFragment(fragment)

            true
        }

        bottomNavigation.setOnItemReselectedListener {
            // Keep current screen.
        }

        if (
            supportFragmentManager.findFragmentById(
                R.id.fragment_container
            ) == null
        ) {

            loadFragment(HomeFragment())
        }

        onBackPressedDispatcher.addCallback(

            this,

            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {

                    if (
                        bottomNavigation.selectedItemId !=
                        R.id.nav_home
                    ) {

                        bottomNavigation.selectedItemId =
                            R.id.nav_home

                    } else {

                        isEnabled = false

                        onBackPressedDispatcher.onBackPressed()

                        isEnabled = true
                    }
                }
            }
        )
    }

    fun navigateToTab(tabId: Int) {

        bottomNavigation.selectedItemId = tabId
    }

    private fun loadFragment(fragment: Fragment) {

        supportFragmentManager.beginTransaction()

            .replace(R.id.fragment_container, fragment)

            .commit()
    }

    override fun onResume() {

        super.onResume()

        ReminderScheduler.applySettings(this)
    }
}