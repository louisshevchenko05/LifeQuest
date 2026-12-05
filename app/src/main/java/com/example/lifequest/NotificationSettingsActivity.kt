package com.example.lifequest

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.lifequest.model.ReminderSettings
import com.example.lifequest.notification.NotificationHelper
import com.example.lifequest.notification.ReminderPreferences
import com.example.lifequest.notification.ReminderScheduler
import java.util.Locale

class NotificationSettingsActivity :
    AppCompatActivity() {

    private lateinit var preferences:
            ReminderPreferences

    private lateinit var masterSwitch:
            SwitchCompat

    private lateinit var dailySwitch:
            SwitchCompat

    private lateinit var deadlineSwitch:
            SwitchCompat

    private lateinit var streakSwitch:
            SwitchCompat

    private lateinit var rouletteSwitch:
            SwitchCompat

    private lateinit var timeButton:
            Button

    private var selectedHour = 9

    private var selectedMinute = 0

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            updatePermissionStatus()

            if (granted) {

                ReminderScheduler.applySettings(this)

                showMessage(
                    "Notification permission granted."
                )

            } else {

                showMessage(
                    "Notifications are not permitted."
                )
            }
        }

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(
            R.layout.activity_notification_settings
        )

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.notification_root)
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

        preferences =
            ReminderPreferences(this)

        NotificationHelper.createChannels(this)

        masterSwitch =
            findViewById(
                R.id.switchNotificationsEnabled
            )

        dailySwitch =
            findViewById(
                R.id.switchDailyReminder
            )

        deadlineSwitch =
            findViewById(
                R.id.switchDeadlineReminder
            )

        streakSwitch =
            findViewById(
                R.id.switchStreakReminder
            )

        rouletteSwitch =
            findViewById(
                R.id.switchRouletteReminder
            )

        timeButton =
            findViewById(
                R.id.buttonDailyReminderTime
            )

        loadSettings()

        setupButtons()

        updatePermissionStatus()
    }

    override fun onResume() {

        super.onResume()

        updatePermissionStatus()

        ReminderScheduler.applySettings(this)
    }

    private fun loadSettings() {

        val settings =
            preferences.getSettings()

        masterSwitch.isChecked =
            settings.enabled

        dailySwitch.isChecked =
            settings.dailyEnabled

        deadlineSwitch.isChecked =
            settings.deadlineEnabled

        streakSwitch.isChecked =
            settings.streakEnabled

        rouletteSwitch.isChecked =
            settings.rouletteEnabled

        selectedHour =
            settings.dailyHour

        selectedMinute =
            settings.dailyMinute

        updateTimeButton()

        updateControls()
    }

    private fun setupButtons() {

        findViewById<Button>(
            R.id.buttonNotificationBack
        ).setOnClickListener {

            finish()
        }

        masterSwitch.setOnCheckedChangeListener {
                _, _ ->

            updateControls()
        }

        dailySwitch.setOnCheckedChangeListener {
                _, _ ->

            updateControls()
        }

        timeButton.setOnClickListener {

            showTimePicker()
        }

        findViewById<Button>(
            R.id.buttonNotificationPermission
        ).setOnClickListener {

            requestNotificationPermission()
        }

        findViewById<Button>(
            R.id.buttonSaveNotificationSettings
        ).setOnClickListener {

            saveSettings()
        }

        findViewById<Button>(
            R.id.buttonTestNotification
        ).setOnClickListener {

            sendTestNotification()
        }
    }

    private fun updateControls() {

        val enabled =
            masterSwitch.isChecked

        dailySwitch.isEnabled = enabled

        deadlineSwitch.isEnabled = enabled

        streakSwitch.isEnabled = enabled

        rouletteSwitch.isEnabled = enabled

        timeButton.isEnabled =
            enabled && dailySwitch.isChecked
    }

    private fun updateTimeButton() {

        val formattedTime =
            String.format(
                Locale.US,
                "%02d:%02d",
                selectedHour,
                selectedMinute
            )

        timeButton.text =
            "Reminder Time: $formattedTime"
    }

    private fun showTimePicker() {

        TimePickerDialog(
            this,

            { _, hour, minute ->

                selectedHour = hour

                selectedMinute = minute

                updateTimeButton()
            },

            selectedHour,

            selectedMinute,

            true

        ).show()
    }

    private fun updatePermissionStatus() {

        val granted =
            NotificationHelper.hasPermission(this)

        findViewById<TextView>(
            R.id.textNotificationPermission
        ).text =
            if (granted) {

                "✓ Android notification permission granted"

            } else {

                "Android notification permission required"
            }

        findViewById<View>(
            R.id.buttonNotificationPermission
        ).visibility =
            if (granted) {

                View.GONE

            } else {

                View.VISIBLE
            }
    }

    private fun requestNotificationPermission() {

        if (
            NotificationHelper.hasPermission(this)
        ) {

            updatePermissionStatus()

            return
        }

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU
        ) {

            val permissionPreferences =
                getSharedPreferences(
                    "lifequest_notification_permission",
                    MODE_PRIVATE
                )

            val requestedBefore =
                permissionPreferences.getBoolean(
                    "requested_before",
                    false
                )

            if (
                !requestedBefore ||
                shouldShowRequestPermissionRationale(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            ) {

                permissionPreferences.edit()

                    .putBoolean(
                        "requested_before",
                        true
                    )

                    .apply()

                permissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )

            } else {

                openSystemNotificationSettings()
            }

        } else {

            openSystemNotificationSettings()
        }
    }

    private fun openSystemNotificationSettings() {

        val intent =
            if (
                Build.VERSION.SDK_INT >=
                Build.VERSION_CODES.O
            ) {

                Intent(
                    Settings.ACTION_APP_NOTIFICATION_SETTINGS
                ).apply {

                    putExtra(
                        Settings.EXTRA_APP_PACKAGE,
                        packageName
                    )
                }

            } else {

                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                ).apply {

                    data = Uri.parse(
                        "package:$packageName"
                    )
                }
            }

        startActivity(intent)
    }

    private fun saveSettings() {

        val settings =
            ReminderSettings(

                enabled =
                    masterSwitch.isChecked,

                dailyEnabled =
                    dailySwitch.isChecked,

                deadlineEnabled =
                    deadlineSwitch.isChecked,

                streakEnabled =
                    streakSwitch.isChecked,

                rouletteEnabled =
                    rouletteSwitch.isChecked,

                dailyHour =
                    selectedHour,

                dailyMinute =
                    selectedMinute
            )

        preferences.saveSettings(settings)

        ReminderScheduler.applySettings(this)

        if (
            settings.enabled &&
            !NotificationHelper.hasPermission(this)
        ) {

            requestNotificationPermission()

        } else {

            showMessage(
                "Notification settings saved."
            )
        }
    }

    private fun sendTestNotification() {

        if (
            !NotificationHelper.hasPermission(this)
        ) {

            requestNotificationPermission()

            return
        }

        val sent =
            NotificationHelper.showNotification(

                context = this,

                notificationId = 999,

                channelId =
                    NotificationHelper.QUEST_CHANNEL,

                title = "LifeQuest Test Notification",

                message =
                    "Your adventure awaits! " +
                            "Notifications are working correctly."
            )

        showMessage(
            if (sent) {
                "Test notification sent."
            } else {
                "Check your notification channel settings."
            }
        )
    }

    private fun showMessage(message: String) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}