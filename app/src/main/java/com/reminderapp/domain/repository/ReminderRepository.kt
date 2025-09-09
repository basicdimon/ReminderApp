package com.reminderapp.domain.repository

import com.reminderapp.domain.model.Priority
import com.reminderapp.domain.model.Reminder
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime

interface ReminderRepository {
    
    // Основные операции CRUD
    suspend fun insertReminder(reminder: Reminder): Long
    suspend fun updateReminder(reminder: Reminder)
    suspend fun deleteReminder(reminderId: Long)
    suspend fun getReminderById(id: Long): Reminder?
    
    // Получение списков напоминаний
    fun getAllActiveReminders(): Flow<List<Reminder>>
    fun getActiveIncompleteReminders(): Flow<List<Reminder>>
    fun getCompletedReminders(): Flow<List<Reminder>>
    fun getRemindersByDate(date: String): Flow<List<Reminder>>
    fun getRemindersBetweenDates(startDate: LocalDateTime, endDate: LocalDateTime): Flow<List<Reminder>>
    
    // Поиск и фильтрация
    fun searchReminders(query: String): Flow<List<Reminder>>
    fun getRemindersByPriority(priority: Priority): Flow<List<Reminder>>
    fun getRemindersByTag(tag: String): Flow<List<Reminder>>
    
    // Специальные запросы
    suspend fun getOverdueReminders(currentTime: LocalDateTime): List<Reminder>
    suspend fun getUpcomingReminders(startTime: LocalDateTime, endTime: LocalDateTime): List<Reminder>
    suspend fun getAllTags(): List<String>
    
    // Операции с состоянием
    suspend fun completeReminder(reminderId: Long, completedAt: LocalDateTime)
    suspend fun snoozeReminder(reminderId: Long, snoozeTime: LocalDateTime, newDateTime: LocalDateTime)
    
    // Массовые операции
    suspend fun insertReminders(reminders: List<Reminder>): List<Long>
    suspend fun deleteReminders(reminderIds: List<Long>)
    suspend fun deleteAllReminders()
    
    // Статистика
    fun getActiveReminderCount(): Flow<Int>
    suspend fun getOverdueReminderCount(currentTime: LocalDateTime): Int
    
    // Экспорт/импорт
    suspend fun exportReminders(): List<Reminder>
    suspend fun importReminders(reminders: List<Reminder>)
}