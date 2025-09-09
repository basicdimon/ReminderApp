package com.reminderapp.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.RawValue
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class Reminder(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val note: String = "",
    val dateTime: @RawValue LocalDateTime,
    val isCompleted: Boolean = false,
    val isActive: Boolean = true,
    val isDeleted: Boolean = false,
    
    // Повторы
    val repeatType: RepeatType = RepeatType.NONE,
    val repeatInterval: Int = 1,
    val repeatDaysOfWeek: @RawValue List<Int> = emptyList(),
    val repeatEndDate: @RawValue LocalDateTime? = null,
    val customRRule: String? = null,
    
    // Приоритет и организация
    val priority: Priority = Priority.MEDIUM,
    val tags: @RawValue List<String> = emptyList(),
    
    // Уведомления
    val reminderMinutesBefore: Int = 0,
    val soundUri: String? = null,
    val vibrationPattern: String? = null,
    val isSilent: Boolean = false,
    
    // Snooze
    val snoozeCount: Int = 0,
    val maxSnoozeCount: Int = 3,
    val snoozeIntervalMinutes: Int = 10,
    val lastSnoozeTime: @RawValue LocalDateTime? = null,
    
    // Метаданные
    val createdAt: @RawValue LocalDateTime,
    val updatedAt: @RawValue LocalDateTime,
    val completedAt: @RawValue LocalDateTime? = null,
    
    // Геолокация (опционально)
    val locationLatitude: Double? = null,
    val locationLongitude: Double? = null,
    val locationRadius: Int? = null,
    val locationTriggerType: LocationTriggerType? = null
) : Parcelable

@Parcelize
@Serializable
enum class RepeatType : Parcelable {
    NONE,
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY,
    WEEKDAYS,
    CUSTOM
}

@Parcelize
@Serializable
enum class Priority : Parcelable {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}

@Parcelize
@Serializable
enum class LocationTriggerType : Parcelable {
    ENTER,
    EXIT,
    BOTH
}

// Расширения для удобства
val Reminder.isOverdue: Boolean
    get() = !isCompleted && dateTime < kotlinx.datetime.Clock.System.now().toLocalDateTime(kotlinx.datetime.TimeZone.currentSystemDefault())

val Reminder.isToday: Boolean
    get() {
        val now = kotlinx.datetime.Clock.System.now().toLocalDateTime(kotlinx.datetime.TimeZone.currentSystemDefault())
        return dateTime.date == now.date
    }

val Reminder.isUpcoming: Boolean
    get() = !isCompleted && dateTime > kotlinx.datetime.Clock.System.now().toLocalDateTime(kotlinx.datetime.TimeZone.currentSystemDefault())

val Priority.colorResId: Int
    get() = when (this) {
        Priority.LOW -> android.R.color.holo_green_light
        Priority.MEDIUM -> android.R.color.holo_orange_light
        Priority.HIGH -> android.R.color.holo_red_light
        Priority.CRITICAL -> android.R.color.holo_purple
    }