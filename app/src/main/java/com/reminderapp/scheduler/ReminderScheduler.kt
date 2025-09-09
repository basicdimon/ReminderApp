package com.reminderapp.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.*
import com.reminderapp.data.receivers.AlarmReceiver
import com.reminderapp.domain.model.Reminder
import com.reminderapp.domain.model.RepeatType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.datetime.*
import kotlinx.datetime.Clock
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val workManager = WorkManager.getInstance(context)
    
    fun scheduleReminder(reminder: Reminder) {
        when (reminder.repeatType) {
            RepeatType.NONE -> scheduleOneTimeReminder(reminder)
            else -> scheduleRepeatingReminder(reminder)
        }
    }
    
    fun cancelReminder(reminderId: Long) {
        // Отменяем AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        
        // Отменяем WorkManager
        workManager.cancelUniqueWork("reminder_$reminderId")
    }
    
    fun rescheduleReminder(reminder: Reminder) {
        cancelReminder(reminder.id)
        scheduleReminder(reminder)
    }
    
    private fun scheduleOneTimeReminder(reminder: Reminder) {
        val triggerTime = reminder.dateTime.toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds()
        val currentTime = Clock.System.now().toEpochMilliseconds()
        
        if (triggerTime <= currentTime) {
            // Если время уже прошло, не планируем
            return
        }
        
        // Используем AlarmManager для точного времени
        scheduleExactAlarm(reminder, triggerTime)
        
        // Дублируем через WorkManager как резервный механизм
        scheduleWorkManagerBackup(reminder, (triggerTime - currentTime))
    }
    
    private fun scheduleRepeatingReminder(reminder: Reminder) {
        // Для повторяющихся напоминаний используем WorkManager
        val repeatInterval = getRepeatInterval(reminder.repeatType)
        val initialDelay = calculateInitialDelay(reminder.dateTime)
        
        val workRequest = PeriodicWorkRequestBuilder<ReminderWorker>(repeatInterval, TimeUnit.MILLISECONDS)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .setInputData(
                Data.Builder()
                    .putLong("reminder_id", reminder.id)
                    .build()
            )
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                    .setRequiresBatteryNotLow(false)
                    .build()
            )
            .build()
        
        workManager.enqueueUniquePeriodicWork(
            "reminder_${reminder.id}",
            ExistingPeriodicWorkPolicy.REPLACE,
            workRequest
        )
        
        // Также планируем первое срабатывание через AlarmManager
        val firstTriggerTime = reminder.dateTime.toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds()
        if (firstTriggerTime > Clock.System.now().toEpochMilliseconds()) {
            scheduleExactAlarm(reminder, firstTriggerTime)
        }
    }
    
    private fun scheduleExactAlarm(reminder: Reminder, triggerTime: Long) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("reminder_id", reminder.id)
            putExtra("reminder_title", reminder.title)
            putExtra("reminder_description", reminder.description)
            putExtra("reminder_priority", reminder.priority.name)
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                } else {
                    // Fallback to inexact alarm
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            // Если нет разрешения на точные будильники, используем обычный
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        }
    }
    
    private fun scheduleWorkManagerBackup(reminder: Reminder, delayMillis: Long) {
        val workRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(
                Data.Builder()
                    .putLong("reminder_id", reminder.id)
                    .build()
            )
            .build()
        
        workManager.enqueueUniqueWork(
            "reminder_backup_${reminder.id}",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }
    
    private fun getRepeatInterval(repeatType: RepeatType): Long {
        return when (repeatType) {
            RepeatType.DAILY -> TimeUnit.DAYS.toMillis(1)
            RepeatType.WEEKLY -> TimeUnit.DAYS.toMillis(7)
            RepeatType.MONTHLY -> TimeUnit.DAYS.toMillis(30) // Приблизительно
            RepeatType.YEARLY -> TimeUnit.DAYS.toMillis(365) // Приблизительно
            RepeatType.WEEKDAYS -> TimeUnit.DAYS.toMillis(1) // Ежедневно в будни
            RepeatType.CUSTOM -> 0L // Для кастомных правил
            RepeatType.NONE -> 0L
        }
    }
    
    private fun calculateInitialDelay(dateTime: LocalDateTime): Long {
        val triggerTime = dateTime.toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds()
        val currentTime = Clock.System.now().toEpochMilliseconds()
        return maxOf(0L, (triggerTime - currentTime))
    }
    
    fun scheduleAllActiveReminders(reminders: List<Reminder>) {
        reminders.filter { !it.isCompleted && !it.isDeleted }
            .forEach { reminder ->
                scheduleReminder(reminder)
            }
    }
    
    fun cancelAllReminders() {
        workManager.cancelAllWork()
    }
}