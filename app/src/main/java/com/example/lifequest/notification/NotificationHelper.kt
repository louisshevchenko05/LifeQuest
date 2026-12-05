package com.example.lifequest.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.lifequest.MainActivity
import com.example.lifequest.QuestRouletteActivity
import com.example.lifequest.R

object NotificationHelper {

    const val QUEST_CHANNEL = "quest_reminders"

    const val STREAK_CHANNEL = "streak_reminders"

    const val ROULETTE_CHANNEL = "roulette_reminders"

    fun createChannels(context: Context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val manager =
                context.getSystemService(
                    NotificationManager::class.java
                )

            val channels = listOf(

                NotificationChannel(
                    QUEST_CHANNEL,
                    "Quest Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {

                    description =
                        "Daily quests and upcoming deadlines"
                },

                NotificationChannel(
                    STREAK_CHANNEL,
                    "Productivity Streaks",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {

                    description =
                        "Reminders to maintain your streak"
                },

                NotificationChannel(
                    ROULETTE_CHANNEL,
                    "Quest Roulette",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {

                    description =
                        "Suggestions for your next adventure"
                }
            )

            manager.createNotificationChannels(
                channels
            )
        }
    }

    fun hasPermission(context: Context): Boolean {

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            return false
        }

        return NotificationManagerCompat
            .from(context)
            .areNotificationsEnabled()
    }

    @SuppressLint("MissingPermission")
    fun showNotification(
        context: Context,
        notificationId: Int,
        channelId: String,
        title: String,
        message: String,
        openRoulette: Boolean = false
    ): Boolean {

        if (!hasPermission(context)) {
            return false
        }

        createChannels(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val manager =
                context.getSystemService(
                    NotificationManager::class.java
                )

            val channel =
                manager.getNotificationChannel(channelId)

            if (
                channel?.importance ==
                NotificationManager.IMPORTANCE_NONE
            ) {

                return false
            }
        }

        val intent = if (openRoulette) {

            Intent(
                context,
                QuestRouletteActivity::class.java
            ).apply {

                putExtra("auto_roll", true)
            }

        } else {

            Intent(
                context,
                MainActivity::class.java
            )
        }

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP

        val pendingIntent =
            PendingIntent.getActivity(

                context,

                notificationId,

                intent,

                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        val notification =
            NotificationCompat.Builder(
                context,
                channelId
            )

                .setSmallIcon(
                    R.drawable.ic_notification_quest
                )

                .setContentTitle(title)

                .setContentText(message)

                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText(message)
                )

                .setPriority(
                    NotificationCompat.PRIORITY_DEFAULT
                )

                .setContentIntent(pendingIntent)

                .setAutoCancel(true)

                .build()

        return try {

            NotificationManagerCompat
                .from(context)
                .notify(
                    notificationId,
                    notification
                )

            true

        } catch (e: SecurityException) {

            false
        }
    }
}