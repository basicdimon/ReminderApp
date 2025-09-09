package com.reminderapp.domain.usecase

import com.reminderapp.domain.model.Priority
import com.reminderapp.domain.model.Reminder
import com.reminderapp.domain.repository.ReminderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

class GetRemindersUseCase @Inject constructor(
    private val reminderRepository: ReminderRepository
) {
    
    fun getAllActiveReminders(): Flow<List<Reminder>> {
        return reminderRepository.getAllActiveReminders()
    }
    
    fun getActiveIncompleteReminders(): Flow<List<Reminder>> {
        return reminderRepository.getActiveIncompleteReminders()
    }
    
    fun getCompletedReminders(): Flow<List<Reminder>> {
        return reminderRepository.getCompletedReminders()
    }
    
    suspend fun getReminderById(id: Long): Result<Reminder?> {
        return try {
            require(id > 0) {
                "ID напоминания должен быть больше 0"
            }
            
            val reminder = reminderRepository.getReminderById(id)
            Result.success(reminder)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun getRemindersByDate(date: String): Flow<List<Reminder>> {
        return reminderRepository.getRemindersByDate(date)
    }
    
    fun getRemindersBetweenDates(
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): Flow<List<Reminder>> {
        require(startDate <= endDate) {
            "Начальная дата должна быть раньше или равна конечной дате"
        }
        
        return reminderRepository.getRemindersBetweenDates(startDate, endDate)
    }
    
    fun getTodayReminders(): Flow<List<Reminder>> {
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val startOfDay = LocalDateTime(today.date, kotlinx.datetime.LocalTime(0, 0))
        val endOfDay = LocalDateTime(today.date, kotlinx.datetime.LocalTime(23, 59, 59))
        
        return getRemindersBetweenDates(startOfDay, endOfDay)
    }
    
    fun getUpcomingReminders(days: Int = 7): Flow<List<Reminder>> {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val endDate = now.date.plus(kotlinx.datetime.DatePeriod(days = days))
        val endDateTime = LocalDateTime(endDate, kotlinx.datetime.LocalTime(23, 59, 59))
        
        return getRemindersBetweenDates(now, endDateTime)
    }
    
    suspend fun getOverdueReminders(): Result<List<Reminder>> {
        return try {
            val currentTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            val overdueReminders = reminderRepository.getOverdueReminders(currentTime)
            Result.success(overdueReminders)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getUpcomingRemindersInTimeRange(
        startTime: LocalDateTime,
        endTime: LocalDateTime
    ): Result<List<Reminder>> {
        return try {
            require(startTime <= endTime) {
                "Начальное время должно быть раньше или равно конечному времени"
            }
            
            val upcomingReminders = reminderRepository.getUpcomingReminders(startTime, endTime)
            Result.success(upcomingReminders)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun searchReminders(query: String): Flow<List<Reminder>> {
        require(query.isNotBlank()) {
            "Поисковый запрос не может быть пустым"
        }
        
        return reminderRepository.searchReminders(query.trim())
    }
    
    fun getRemindersByPriority(priority: Priority): Flow<List<Reminder>> {
        return reminderRepository.getRemindersByPriority(priority)
    }
    
    fun getRemindersByTag(tag: String): Flow<List<Reminder>> {
        require(tag.isNotBlank()) {
            "Тег не может быть пустым"
        }
        
        return reminderRepository.getRemindersByTag(tag.trim())
    }
    
    suspend fun getAllTags(): Result<List<String>> {
        return try {
            val tags = reminderRepository.getAllTags()
            Result.success(tags)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun getActiveReminderCount(): Flow<Int> {
        return reminderRepository.getActiveReminderCount()
    }
    
    suspend fun getOverdueReminderCount(): Result<Int> {
        return try {
            val currentTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            val count = reminderRepository.getOverdueReminderCount(currentTime)
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}