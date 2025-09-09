package com.reminderapp.data.repository

import com.reminderapp.data.database.dao.ReminderDao
import com.reminderapp.data.mappers.toDomain
import com.reminderapp.data.mappers.toEntity
import com.reminderapp.domain.model.Priority
import com.reminderapp.domain.model.Reminder
import com.reminderapp.domain.repository.ReminderRepository
import com.reminderapp.scheduler.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderRepositoryImpl @Inject constructor(
    private val reminderDao: ReminderDao,
    private val reminderScheduler: ReminderScheduler
) : ReminderRepository {
    
    override suspend fun insertReminder(reminder: Reminder): Long {
        val currentTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val reminderToInsert = if (reminder.id == 0L) {
            reminder.copy(
                createdAt = currentTime,
                updatedAt = currentTime
            )
        } else {
            reminder.copy(updatedAt = currentTime)
        }
        val id = reminderDao.insertReminder(reminderToInsert.toEntity())
        
        // Планируем напоминание
        val insertedReminder = reminderToInsert.copy(id = id)
        if (!insertedReminder.isCompleted && !insertedReminder.isDeleted) {
            reminderScheduler.scheduleReminder(insertedReminder)
        }
        
        return id
    }
    
    override suspend fun updateReminder(reminder: Reminder) {
        val currentTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val updatedReminder = reminder.copy(updatedAt = currentTime)
        reminderDao.updateReminder(updatedReminder.toEntity())
        
        // Перепланируем напоминание
        reminderScheduler.rescheduleReminder(updatedReminder)
    }
    
    override suspend fun deleteReminder(reminderId: Long) {
        reminderDao.softDeleteReminder(reminderId)
        
        // Отменяем запланированное напоминание
        reminderScheduler.cancelReminder(reminderId)
    }
    
    override suspend fun getReminderById(id: Long): Reminder? {
        return reminderDao.getReminderById(id)?.toDomain()
    }
    
    override fun getAllActiveReminders(): Flow<List<Reminder>> {
        return reminderDao.getAllActiveReminders().map { it.toDomain() }
    }
    
    override fun getActiveIncompleteReminders(): Flow<List<Reminder>> {
        return reminderDao.getActiveIncompleteReminders().map { it.toDomain() }
    }
    
    override fun getCompletedReminders(): Flow<List<Reminder>> {
        return reminderDao.getCompletedReminders().map { it.toDomain() }
    }
    
    override fun getRemindersByDate(date: String): Flow<List<Reminder>> {
        return reminderDao.getRemindersByDate(date).map { it.toDomain() }
    }
    
    override fun getRemindersBetweenDates(
        startDate: LocalDateTime,
        endDate: LocalDateTime
    ): Flow<List<Reminder>> {
        return reminderDao.getRemindersBetweenDates(startDate, endDate).map { it.toDomain() }
    }
    
    override fun searchReminders(query: String): Flow<List<Reminder>> {
        return reminderDao.searchReminders(query).map { it.toDomain() }
    }
    
    override fun getRemindersByPriority(priority: Priority): Flow<List<Reminder>> {
        return reminderDao.getRemindersByPriority(priority.toEntity()).map { it.toDomain() }
    }
    
    override fun getRemindersByTag(tag: String): Flow<List<Reminder>> {
        return reminderDao.getRemindersByTag(tag).map { it.toDomain() }
    }
    
    override suspend fun getOverdueReminders(currentTime: LocalDateTime): List<Reminder> {
        return reminderDao.getOverdueReminders(currentTime).toDomain()
    }
    
    override suspend fun getUpcomingReminders(
        startTime: LocalDateTime,
        endTime: LocalDateTime
    ): List<Reminder> {
        return reminderDao.getUpcomingReminders(startTime, endTime).toDomain()
    }
    
    override suspend fun getAllTags(): List<String> {
        return reminderDao.getAllTags().flatMap { tagString ->
            // Парсим JSON строку тегов
            try {
                kotlinx.serialization.json.Json.decodeFromString<List<String>>(tagString)
            } catch (e: Exception) {
                emptyList()
            }
        }.distinct()
    }
    
    override suspend fun completeReminder(reminderId: Long, completedAt: LocalDateTime) {
        reminderDao.updateReminderCompletion(reminderId, true, completedAt)
        
        // Отменяем запланированное напоминание
        reminderScheduler.cancelReminder(reminderId)
    }
    
    override suspend fun snoozeReminder(
        reminderId: Long,
        snoozeTime: LocalDateTime,
        newDateTime: LocalDateTime
    ) {
        val reminder = reminderDao.getReminderById(reminderId)
        reminder?.let {
            val newSnoozeCount = it.snoozeCount + 1
            reminderDao.snoozeReminder(reminderId, newSnoozeCount, snoozeTime, newDateTime)
        }
    }
    
    override suspend fun insertReminders(reminders: List<Reminder>): List<Long> {
        val currentTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val remindersToInsert = reminders.map { reminder ->
            if (reminder.id == 0L) {
                reminder.copy(
                    createdAt = currentTime,
                    updatedAt = currentTime
                )
            } else {
                reminder.copy(updatedAt = currentTime)
            }
        }
        return reminderDao.insertReminders(remindersToInsert.toEntity())
    }
    
    override suspend fun deleteReminders(reminderIds: List<Long>) {
        reminderDao.softDeleteReminders(reminderIds)
        
        // Отменяем запланированные напоминания
        reminderIds.forEach { reminderId ->
            reminderScheduler.cancelReminder(reminderId)
        }
    }
    
    override suspend fun deleteAllReminders() {
        reminderDao.deleteAllReminders()
        
        // Отменяем все запланированные напоминания
        reminderScheduler.cancelAllReminders()
    }
    
    override fun getActiveReminderCount(): Flow<Int> {
        return reminderDao.getActiveReminderCount()
    }
    
    override suspend fun getOverdueReminderCount(currentTime: LocalDateTime): Int {
        return reminderDao.getOverdueReminderCount(currentTime)
    }
    
    override suspend fun exportReminders(): List<Reminder> {
        return reminderDao.getAllActiveReminders().map { it.toDomain() }.let { flow ->
            // Для экспорта нужно получить текущее значение
            var result: List<Reminder> = emptyList()
            flow.collect { result = it }
            result
        }
    }
    
    override suspend fun importReminders(reminders: List<Reminder>) {
        insertReminders(reminders)
    }
    
    private fun com.reminderapp.domain.model.Priority.toEntity(): com.reminderapp.data.database.entities.Priority {
        return when (this) {
            Priority.LOW -> com.reminderapp.data.database.entities.Priority.LOW
            Priority.MEDIUM -> com.reminderapp.data.database.entities.Priority.MEDIUM
            Priority.HIGH -> com.reminderapp.data.database.entities.Priority.HIGH
            Priority.CRITICAL -> com.reminderapp.data.database.entities.Priority.CRITICAL
        }
    }
}