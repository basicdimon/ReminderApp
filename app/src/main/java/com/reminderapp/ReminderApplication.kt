package com.reminderapp

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class ReminderApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(NotificationManager::class.java)

            // Обычные напоминания
            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDERS,
                getString(R.string.notification_channel_reminders),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Обычные напоминания"
                enableVibration(true)
                enableLights(true)
            }

            // Критичные напоминания
            val criticalChannel = NotificationChannel(
                CHANNEL_CRITICAL,
                getString(R.string.notification_channel_critical),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Критичные напоминания"
                enableVibration(true)
                enableLights(true)
                setBypassDnd(true)
            }

            notificationManager.createNotificationChannel(reminderChannel)
            notificationManager.createNotificationChannel(criticalChannel)
        }
    }

    companion object {
        const val CHANNEL_REMINDERS = "reminders_channel"
        const val CHANNEL_CRITICAL = "critical_channel"
    }
}