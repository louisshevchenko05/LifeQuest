package com.example.lifequest.notification

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    private const val WORK_NAME =
        "lifequest_reminder_worker"

    fun schedule(context: Context) {

        val request =
            PeriodicWorkRequestBuilder<ReminderWorker>(
                15,
                TimeUnit.MINUTES
            ).build()

        WorkManager.getInstance(context)

            .enqueueUniquePeriodicWork(

                WORK_NAME,

                ExistingPeriodicWorkPolicy.KEEP,

                request
            )
    }

    fun cancel(context: Context) {

        WorkManager.getInstance(context)
            .cancelUniqueWork(WORK_NAME)
    }

    fun applySettings(context: Context) {

        val settings =
            ReminderPreferences(context)
                .getSettings()

        if (
            settings.enabled &&
            NotificationHelper.hasPermission(context)
        ) {

            schedule(context)

        } else {

            cancel(context)
        }
    }
}