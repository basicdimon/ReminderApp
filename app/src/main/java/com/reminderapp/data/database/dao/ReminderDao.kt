package com.reminderapp.data.database.dao

import androidx.room.*
import com.reminderapp.data.database.entities.Priority
import com.reminderapp.data.database.entities.ReminderEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime

@Dao
interface ReminderDao {
    
    @Query("SELECT * FROM reminders WHERE isActive = 1 ORDER BY dateTime ASC")
    fun getAllActiveReminders(): Flow<List<ReminderEntity>>
    
    @Query("SELECT * FROM reminders WHERE isActive = 1 AND isCompleted = 0 ORDER BY dateTime ASC")
    fun getActiveIncompleteReminders(): Flow<List<ReminderEntity>>
    
    @Query("SELECT * FROM reminders WHERE isActive = 1 AND isCompleted = 1 ORDER BY completedAt DESC")
    fun getCompletedReminders(): Flow<List<ReminderEntity>>
    
    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getReminderById(id: Long): ReminderEntity?
    
    @Query("SELECT * FROM reminders WHERE id = :id")
    fun getReminderByIdFlow(id: Long): Flow<ReminderEntity?>
    
    @Query("""
        SELECT * FROM reminders 
        WHERE isActive = 1 AND isCompleted = 0 
        AND date(dateTime) = date(:date)
        ORDER BY dateTime ASC
    """)
    fun getRemindersByDate(date: String): Flow<List<ReminderEntity>>
    
    @Query("""
        SELECT * FROM reminders 
        WHERE isActive = 1 AND isCompleted = 0 
        AND dateTime BETWEEN :startDate AND :endDate
        ORDER BY dateTime ASC
    """)
    fun getRemindersBetweenDates(startDate: LocalDateTime, endDate: LocalDateTime): Flow<List<ReminderEntity>>
    
    @Query("""
        SELECT * FROM reminders 
        WHERE isActive = 1 
        AND (title LIKE '%' || :query || '%' OR note LIKE '%' || :query || '%')
        ORDER BY dateTime ASC
    """)
    fun searchReminders(query: String): Flow<List<ReminderEntity>>
    
    @Query("""
        SELECT * FROM reminders 
        WHERE isActive = 1 AND priority = :priority
        ORDER BY dateTime ASC
    """)
    fun getRemindersByPriority(priority: Priority): Flow<List<ReminderEntity>>
    
    @Query("""
        SELECT * FROM reminders 
        WHERE isActive = 1 
        AND EXISTS (
            SELECT 1 FROM json_each(tags) 
            WHERE json_each.value = :tag
        )
        ORDER BY dateTime ASC
    """)
    fun getRemindersByTag(tag: String): Flow<List<ReminderEntity>>
    
    @Query("""
        SELECT * FROM reminders 
        WHERE isActive = 1 AND isCompleted = 0 
        AND dateTime <= :currentTime
        ORDER BY dateTime ASC
    """)
    suspend fun getOverdueReminders(currentTime: LocalDateTime): List<ReminderEntity>
    
    @Query("""
        SELECT * FROM reminders 
        WHERE isActive = 1 AND isCompleted = 0 
        AND dateTime BETWEEN :startTime AND :endTime
        ORDER BY dateTime ASC
    """)
    suspend fun getUpcomingReminders(startTime: LocalDateTime, endTime: LocalDateTime): List<ReminderEntity>
    
    @Query("SELECT DISTINCT tags FROM reminders WHERE isActive = 1")
    suspend fun getAllTags(): List<String>
    
    @Insert
    suspend fun insertReminder(reminder: ReminderEntity): Long
    
    @Insert
    suspend fun insertReminders(reminders: List<ReminderEntity>): List<Long>
    
    @Update
    suspend fun updateReminder(reminder: ReminderEntity)
    
    @Update
    suspend fun updateReminders(reminders: List<ReminderEntity>)
    
    @Query("UPDATE reminders SET isCompleted = :isCompleted, completedAt = :completedAt WHERE id = :id")
    suspend fun updateReminderCompletion(id: Long, isCompleted: Boolean, completedAt: LocalDateTime?)
    
    @Query("UPDATE reminders SET snoozeCount = :snoozeCount, lastSnoozeTime = :snoozeTime, dateTime = :newDateTime WHERE id = :id")
    suspend fun snoozeReminder(id: Long, snoozeCount: Int, snoozeTime: LocalDateTime, newDateTime: LocalDateTime)
    
    @Query("UPDATE reminders SET isActive = 0 WHERE id = :id")
    suspend fun softDeleteReminder(id: Long)
    
    @Query("UPDATE reminders SET isActive = 0 WHERE id IN (:ids)")
    suspend fun softDeleteReminders(ids: List<Long>)
    
    @Delete
    suspend fun deleteReminder(reminder: ReminderEntity)
    
    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminderById(id: Long)
    
    @Query("DELETE FROM reminders WHERE isActive = 0")
    suspend fun deleteInactiveReminders()
    
    @Query("DELETE FROM reminders")
    suspend fun deleteAllReminders()
    
    @Query("SELECT COUNT(*) FROM reminders WHERE isActive = 1 AND isCompleted = 0")
    fun getActiveReminderCount(): Flow<Int>
    
    @Query("SELECT COUNT(*) FROM reminders WHERE isActive = 1 AND isCompleted = 0 AND dateTime <= :currentTime")
    suspend fun getOverdueReminderCount(currentTime: LocalDateTime): Int
}