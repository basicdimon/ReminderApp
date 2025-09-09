package com.reminderapp.scheduler

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.reminderapp.domain.repository.ReminderRepository
import com.reminderapp.domain.model.RepeatType
import com.reminderapp.notification.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import kotlinx.datetime.*
import kotlinx.datetime.DatePeriod

@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val reminderRepository: ReminderRepository,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(context, workerParams) {
    
    override suspend fun doWork(): Result {
        return try {
            val reminderId = inputData.getLong("reminder_id", -1L)
            
            if (reminderId == -1L) {
                return Result.failure()
            }
            
            val reminder = reminderRepository.getReminderById(reminderId)
            
            if (reminder == null || reminder.isCompleted || reminder.isDeleted) {
                return Result.success()
            }
            
            // Проверяем, что время напоминания наступило
            val currentTime = Clock.System.now()
            val reminderTime = reminder.dateTime.toInstant(TimeZone.currentSystemDefault())
            
            if (currentTime >= reminderTime) {
                // Показываем уведомление
                notificationHelper.showReminderNotification(reminder)
                
                // Если это не повторяющееся напоминание, помечаем как выполненное
                if (reminder.repeatType == RepeatType.NONE) {
                    reminderRepository.updateReminder(
                        reminder.copy(isCompleted = true)
                    )
                } else {
                    // Для повторяющихся напоминаний планируем следующее
                    scheduleNextOccurrence(reminder)
                }
                
                Result.success()
            } else {
                // Время еще не наступило
                Result.retry()
            }
        } catch (e: Exception) {
            Result.failure()
        }
    }
    
    private suspend fun scheduleNextOccurrence(reminder: com.reminderapp.domain.model.Reminder) {
        val nextDateTime = calculateNextDateTime(reminder.dateTime, reminder.repeatType)
        
        if (nextDateTime != null) {
            val updatedReminder = reminder.copy(dateTime = nextDateTime)
            reminderRepository.updateReminder(updatedReminder)
            // Планирование следующего напоминания происходит автоматически в updateReminder
        }
    }
    
    private fun calculateNextDateTime(currentDateTime: LocalDateTime, repeatType: RepeatType): LocalDateTime? {
        return when (repeatType) {
            RepeatType.DAILY -> currentDateTime.date.plus(DatePeriod(days = 1)).atTime(currentDateTime.time)
            RepeatType.WEEKLY -> currentDateTime.date.plus(DatePeriod(days = 7)).atTime(currentDateTime.time)
            RepeatType.MONTHLY -> currentDateTime.date.plus(DatePeriod(months = 1)).atTime(currentDateTime.time)
            RepeatType.YEARLY -> currentDateTime.date.plus(DatePeriod(years = 1)).atTime(currentDateTime.time)
            RepeatType.WEEKDAYS -> {
                // Найти следующий рабочий день
                var nextDate = currentDateTime.date.plus(DatePeriod(days = 1))
                while (nextDate.dayOfWeek.value > 5) { // Суббота = 6, Воскресенье = 7
                    nextDate = nextDate.plus(DatePeriod(days = 1))
                }
                nextDate.atTime(currentDateTime.time)
            }
            RepeatType.CUSTOM -> null // Требует отдельной обработки
            RepeatType.NONE -> null
        }
    }
}