package com.reminderapp.notification

import android.content.Context
import com.reminderapp.domain.model.Reminder
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context,
    private val notificationManager: ReminderNotificationManager
) {
    
    fun showReminderNotification(reminder: Reminder) {
        notificationManager.showReminderNotification(reminder)
    }
    
    fun cancelNotification(reminderId: Long) {
        notificationManager.cancelNotification(reminderId.toString())
    }
    
    fun cancelAllNotifications() {
        notificationManager.cancelAllNotifications()
    }
}