package com.reminderapp.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.reminderapp.MainActivity
import com.reminderapp.R
import com.reminderapp.domain.model.Reminder
import com.reminderapp.domain.model.Priority
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderNotificationManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val CHANNEL_ID_REMINDERS = "reminders_channel"
        const val CHANNEL_ID_URGENT = "urgent_reminders_channel"
        const val NOTIFICATION_ID_BASE = 1000
        
        const val ACTION_COMPLETE = "com.reminderapp.ACTION_COMPLETE"
        const val ACTION_SNOOZE = "com.reminderapp.ACTION_SNOOZE"
        const val ACTION_DISMISS = "com.reminderapp.ACTION_DISMISS"
        
        const val EXTRA_REMINDER_ID = "reminder_id"
    }
    
    private val notificationManager = NotificationManagerCompat.from(context)
    
    init {
        createNotificationChannels()
    }
    
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Канал для обычных напоминаний
            val remindersChannel = NotificationChannel(
                CHANNEL_ID_REMINDERS,
                context.getString(R.string.notification_channel_reminders),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_reminders_description)
                enableVibration(true)
                setShowBadge(true)
            }
            
            // Канал для срочных напоминаний
            val urgentChannel = NotificationChannel(
                CHANNEL_ID_URGENT,
                context.getString(R.string.notification_channel_urgent),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_urgent_description)
                enableVibration(true)
                enableLights(true)
                setShowBadge(true)
            }
            
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(remindersChannel)
            manager.createNotificationChannel(urgentChannel)
        }
    }
    
    fun showReminderNotification(reminder: Reminder) {
        val channelId = if (reminder.priority.name == "HIGH") {
            CHANNEL_ID_URGENT
        } else {
            CHANNEL_ID_REMINDERS
        }
        
        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val mainPendingIntent = PendingIntent.getActivity(
            context,
            reminder.id.hashCode(),
            mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Действие "Завершить"
        val completeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_COMPLETE
            putExtra(EXTRA_REMINDER_ID, reminder.id)
        }
        val completePendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id.hashCode() + 1,
            completeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Действие "Отложить"
        val snoozeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(EXTRA_REMINDER_ID, reminder.id)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id.hashCode() + 2,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Действие "Отклонить"
        val dismissIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_DISMISS
            putExtra(EXTRA_REMINDER_ID, reminder.id)
        }
        val dismissPendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id.hashCode() + 3,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(reminder.title)
            .setContentText(reminder.description)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(reminder.description)
            )
            .setPriority(
                when (reminder.priority) {
                    Priority.HIGH, Priority.CRITICAL -> NotificationCompat.PRIORITY_HIGH
                    Priority.MEDIUM -> NotificationCompat.PRIORITY_DEFAULT
                    Priority.LOW -> NotificationCompat.PRIORITY_LOW
                }
            )
            .setContentIntent(mainPendingIntent)
            .setAutoCancel(true)
            .addAction(
                R.drawable.ic_check,
                context.getString(R.string.complete),
                completePendingIntent
            )
            .addAction(
                R.drawable.ic_snooze,
                context.getString(R.string.snooze),
                snoozePendingIntent
            )
            .addAction(
                R.drawable.ic_close,
                context.getString(R.string.dismiss),
                dismissPendingIntent
            )
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .build()
        
        try {
            notificationManager.notify(
                NOTIFICATION_ID_BASE + reminder.id.hashCode(),
                notification
            )
        } catch (e: SecurityException) {
            // Обработка случая, когда разрешения на уведомления отозваны
        }
    }
    
    fun cancelNotification(reminderId: String) {
        notificationManager.cancel(NOTIFICATION_ID_BASE + reminderId.hashCode())
    }
    
    fun cancelAllNotifications() {
        notificationManager.cancelAll()
    }
    
    fun areNotificationsEnabled(): Boolean {
        return notificationManager.areNotificationsEnabled()
    }
}