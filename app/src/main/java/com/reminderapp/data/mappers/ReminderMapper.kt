package com.reminderapp.data.mappers

import com.reminderapp.data.database.entities.ReminderEntity
import com.reminderapp.data.database.entities.Priority as EntityPriority
import com.reminderapp.data.database.entities.RepeatType as EntityRepeatType
import com.reminderapp.data.database.entities.LocationTriggerType as EntityLocationTriggerType
import com.reminderapp.domain.model.Reminder
import com.reminderapp.domain.model.Priority
import com.reminderapp.domain.model.RepeatType
import com.reminderapp.domain.model.LocationTriggerType

fun ReminderEntity.toDomain(): Reminder {
    return Reminder(
        id = id,
        title = title,
        note = note,
        dateTime = dateTime,
        isCompleted = isCompleted,
        isActive = isActive,
        repeatType = repeatType.toDomain(),
        repeatInterval = repeatInterval,
        repeatDaysOfWeek = repeatDaysOfWeek,
        repeatEndDate = repeatEndDate,
        customRRule = customRRule,
        priority = priority.toDomain(),
        tags = tags,
        reminderMinutesBefore = reminderMinutesBefore,
        soundUri = soundUri,
        vibrationPattern = vibrationPattern,
        isSilent = isSilent,
        snoozeCount = snoozeCount,
        maxSnoozeCount = maxSnoozeCount,
        snoozeIntervalMinutes = snoozeIntervalMinutes,
        lastSnoozeTime = lastSnoozeTime,
        createdAt = createdAt,
        updatedAt = updatedAt,
        completedAt = completedAt,
        locationLatitude = locationLatitude,
        locationLongitude = locationLongitude,
        locationRadius = locationRadius,
        locationTriggerType = locationTriggerType?.toDomain()
    )
}

fun Reminder.toEntity(): ReminderEntity {
    return ReminderEntity(
        id = id,
        title = title,
        note = note,
        dateTime = dateTime,
        isCompleted = isCompleted,
        isActive = isActive,
        repeatType = repeatType.toEntity(),
        repeatInterval = repeatInterval,
        repeatDaysOfWeek = repeatDaysOfWeek,
        repeatEndDate = repeatEndDate,
        customRRule = customRRule,
        priority = priority.toEntity(),
        tags = tags,
        reminderMinutesBefore = reminderMinutesBefore,
        soundUri = soundUri,
        vibrationPattern = vibrationPattern,
        isSilent = isSilent,
        snoozeCount = snoozeCount,
        maxSnoozeCount = maxSnoozeCount,
        snoozeIntervalMinutes = snoozeIntervalMinutes,
        lastSnoozeTime = lastSnoozeTime,
        createdAt = createdAt,
        updatedAt = updatedAt,
        completedAt = completedAt,
        locationLatitude = locationLatitude,
        locationLongitude = locationLongitude,
        locationRadius = locationRadius,
        locationTriggerType = locationTriggerType?.toEntity()
    )
}

fun List<ReminderEntity>.toDomain(): List<Reminder> {
    return map { it.toDomain() }
}

fun List<Reminder>.toEntity(): List<ReminderEntity> {
    return map { it.toEntity() }
}

// Priority mappers
fun EntityPriority.toDomain(): Priority {
    return when (this) {
        EntityPriority.LOW -> Priority.LOW
        EntityPriority.MEDIUM -> Priority.MEDIUM
        EntityPriority.HIGH -> Priority.HIGH
        EntityPriority.CRITICAL -> Priority.CRITICAL
    }
}

fun Priority.toEntity(): EntityPriority {
    return when (this) {
        Priority.LOW -> EntityPriority.LOW
        Priority.MEDIUM -> EntityPriority.MEDIUM
        Priority.HIGH -> EntityPriority.HIGH
        Priority.CRITICAL -> EntityPriority.CRITICAL
    }
}

// RepeatType mappers
fun EntityRepeatType.toDomain(): RepeatType {
    return when (this) {
        EntityRepeatType.NONE -> RepeatType.NONE
        EntityRepeatType.DAILY -> RepeatType.DAILY
        EntityRepeatType.WEEKLY -> RepeatType.WEEKLY
        EntityRepeatType.MONTHLY -> RepeatType.MONTHLY
        EntityRepeatType.YEARLY -> RepeatType.YEARLY
        EntityRepeatType.WEEKDAYS -> RepeatType.WEEKDAYS
        EntityRepeatType.CUSTOM -> RepeatType.CUSTOM
    }
}

fun RepeatType.toEntity(): EntityRepeatType {
    return when (this) {
        RepeatType.NONE -> EntityRepeatType.NONE
        RepeatType.DAILY -> EntityRepeatType.DAILY
        RepeatType.WEEKLY -> EntityRepeatType.WEEKLY
        RepeatType.MONTHLY -> EntityRepeatType.MONTHLY
        RepeatType.YEARLY -> EntityRepeatType.YEARLY
        RepeatType.WEEKDAYS -> EntityRepeatType.WEEKDAYS
        RepeatType.CUSTOM -> EntityRepeatType.CUSTOM
    }
}

// LocationTriggerType mappers
fun EntityLocationTriggerType.toDomain(): LocationTriggerType {
    return when (this) {
        EntityLocationTriggerType.ENTER -> LocationTriggerType.ENTER
        EntityLocationTriggerType.EXIT -> LocationTriggerType.EXIT
        EntityLocationTriggerType.BOTH -> LocationTriggerType.BOTH
    }
}

fun LocationTriggerType.toEntity(): EntityLocationTriggerType {
    return when (this) {
        LocationTriggerType.ENTER -> EntityLocationTriggerType.ENTER
        LocationTriggerType.EXIT -> EntityLocationTriggerType.EXIT
        LocationTriggerType.BOTH -> EntityLocationTriggerType.BOTH
    }
}