package com.reminderapp.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.reminderapp.data.database.converters.DateTimeConverters
import com.reminderapp.data.database.converters.ListConverters
import kotlinx.datetime.LocalDateTime

@Entity(tableName = "reminders")
@TypeConverters(DateTimeConverters::class, ListConverters::class)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val title: String,
    val note: String = "",
    val dateTime: LocalDateTime,
    val isCompleted: Boolean = false,
    val isActive: Boolean = true,
    
    // Повторы
    val repeatType: RepeatType = RepeatType.NONE,
    val repeatInterval: Int = 1,
    val repeatDaysOfWeek: List<Int> = emptyList(), // 1-7 (понедельник-воскресенье)
    val repeatEndDate: LocalDateTime? = null,
    val customRRule: String? = null,
    
    // Приоритет и организация
    val priority: Priority = Priority.MEDIUM,
    val tags: List<String> = emptyList(),
    
    // Уведомления
    val reminderMinutesBefore: Int = 0,
    val soundUri: String? = null,
    val vibrationPattern: String? = null,
    val isSilent: Boolean = false,
    
    // Snooze
    val snoozeCount: Int = 0,
    val maxSnoozeCount: Int = 3,
    val snoozeIntervalMinutes: Int = 10,
    val lastSnoozeTime: LocalDateTime? = null,
    
    // Метаданные
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val completedAt: LocalDateTime? = null,
    
    // Геолокация (опционально)
    val locationLatitude: Double? = null,
    val locationLongitude: Double? = null,
    val locationRadius: Int? = null,
    val locationTriggerType: LocationTriggerType? = null
)

enum class RepeatType {
    NONE,
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY,
    WEEKDAYS, // Понедельник-пятница
    CUSTOM // Использует customRRule
}

enum class Priority {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}

enum class LocationTriggerType {
    ENTER,
    EXIT,
    BOTH
}