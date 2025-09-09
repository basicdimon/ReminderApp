package com.reminderapp.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.reminderapp.domain.model.Reminder
import com.reminderapp.domain.usecase.CompleteReminderUseCase
import com.reminderapp.domain.usecase.DeleteReminderUseCase
import com.reminderapp.domain.usecase.GetReminderByIdUseCase
import com.reminderapp.domain.usecase.UpdateReminderUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimePeriod
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

@AndroidEntryPoint
class NotificationActionReceiver : BroadcastReceiver() {
    
    @Inject
    lateinit var getReminderByIdUseCase: GetReminderByIdUseCase
    
    @Inject
    lateinit var completeReminderUseCase: CompleteReminderUseCase
    
    @Inject
    lateinit var updateReminderUseCase: UpdateReminderUseCase
    
    @Inject
    lateinit var deleteReminderUseCase: DeleteReminderUseCase
    
    @Inject
    lateinit var notificationManager: ReminderNotificationManager
    
    private val coroutineScope = CoroutineScope(Dispatchers.IO)
    
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        
        val reminderId = intent.getStringExtra(ReminderNotificationManager.EXTRA_REMINDER_ID)
            ?: return
        
        when (intent.action) {
            ReminderNotificationManager.ACTION_COMPLETE -> {
                handleCompleteAction(reminderId)
            }
            ReminderNotificationManager.ACTION_SNOOZE -> {
                handleSnoozeAction(reminderId)
            }
            ReminderNotificationManager.ACTION_DISMISS -> {
                handleDismissAction(reminderId)
            }
        }
    }
    
    private fun handleCompleteAction(reminderId: String) {
        coroutineScope.launch {
            try {
                completeReminderUseCase(reminderId.toLong())
                notificationManager.cancelNotification(reminderId)
            } catch (e: Exception) {
                // Логирование ошибки
            }
        }
    }
    
    private fun handleSnoozeAction(reminderId: String) {
        coroutineScope.launch {
            try {
                getReminderByIdUseCase(reminderId.toLong())
                    .onSuccess { reminder ->
                        if (reminder != null) {
                            // Отложить на 10 минут
                            val currentInstant = Clock.System.now()
                            val snoozeInstant = currentInstant.plus(10, DateTimeUnit.MINUTE)
                            val snoozeTime = snoozeInstant.toLocalDateTime(TimeZone.currentSystemDefault())
                            
                            val updatedReminder = reminder.copy(
                                dateTime = snoozeTime,
                                snoozeCount = reminder.snoozeCount + 1,
                                lastSnoozeTime = snoozeTime,
                                updatedAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                            )
                            
                            updateReminderUseCase(updatedReminder)
                            notificationManager.cancelNotification(reminderId)
                        }
                    }
            } catch (e: Exception) {
                // Логирование ошибки
            }
        }
    }
    
    private fun handleDismissAction(reminderId: String) {
        coroutineScope.launch {
            try {
                notificationManager.cancelNotification(reminderId)
                // Можно добавить логику для отметки как "отклонено"
            } catch (e: Exception) {
                // Логирование ошибки
            }
        }
    }
}