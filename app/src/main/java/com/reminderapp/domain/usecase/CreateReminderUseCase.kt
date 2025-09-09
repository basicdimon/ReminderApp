package com.reminderapp.domain.usecase

import com.reminderapp.domain.model.Reminder
import com.reminderapp.domain.repository.ReminderRepository
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

class CreateReminderUseCase @Inject constructor(
    private val reminderRepository: ReminderRepository
) {
    
    suspend operator fun invoke(reminder: Reminder): Result<Long> {
        return try {
            // Валидация данных
            validateReminder(reminder)
            
            // Создание напоминания с текущими метками времени
            val currentTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            val reminderToCreate = reminder.copy(
                id = 0L, // Новое напоминание
                createdAt = currentTime,
                updatedAt = currentTime,
                isCompleted = false,
                isDeleted = false
            )
            
            val reminderId = reminderRepository.insertReminder(reminderToCreate)
            Result.success(reminderId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun validateReminder(reminder: Reminder) {
        require(reminder.title.isNotBlank()) {
            "Название напоминания не может быть пустым"
        }
        
        require(reminder.title.length <= 200) {
            "Название напоминания не может превышать 200 символов"
        }
        
        require(reminder.description.length <= 1000) {
            "Описание напоминания не может превышать 1000 символов"
        }
        
        require(reminder.dateTime > Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())) {
            "Дата и время напоминания должны быть в будущем"
        }
        
        // Валидация тегов
        reminder.tags.forEach { tag ->
            require(tag.isNotBlank()) {
                "Тег не может быть пустым"
            }
            require(tag.length <= 50) {
                "Тег не может превышать 50 символов"
            }
        }
        
        // Валидация геолокации
        reminder.locationLatitude?.let { latitude ->
            require(latitude in -90.0..90.0) {
                "Широта должна быть в диапазоне от -90 до 90"
            }
        }
        reminder.locationLongitude?.let { longitude ->
            require(longitude in -180.0..180.0) {
                "Долгота должна быть в диапазоне от -180 до 180"
            }
            require(reminder.locationRadius != null && reminder.locationRadius!! > 0) {
                "Радиус геозоны должен быть больше 0"
            }
        }
    }
}