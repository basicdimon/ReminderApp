package com.reminderapp.domain.usecase

import com.reminderapp.domain.model.Reminder
import com.reminderapp.domain.repository.ReminderRepository
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

class UpdateReminderUseCase @Inject constructor(
    private val reminderRepository: ReminderRepository
) {
    
    suspend operator fun invoke(reminder: Reminder): Result<Unit> {
        return try {
            // Проверяем, что напоминание существует
            val existingReminder = reminderRepository.getReminderById(reminder.id)
                ?: throw IllegalArgumentException("Напоминание с ID ${reminder.id} не найдено")
            
            // Валидация данных
            validateReminder(reminder)
            
            // Обновление напоминания с новой меткой времени
            val currentTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            val reminderToUpdate = reminder.copy(
                createdAt = existingReminder.createdAt, // Сохраняем оригинальное время создания
                updatedAt = currentTime
            )
            
            reminderRepository.updateReminder(reminderToUpdate)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun validateReminder(reminder: Reminder) {
        require(reminder.id > 0) {
            "ID напоминания должен быть больше 0"
        }
        
        require(reminder.title.isNotBlank()) {
            "Название напоминания не может быть пустым"
        }
        
        require(reminder.title.length <= 200) {
            "Название напоминания не может превышать 200 символов"
        }
        
        reminder.description?.let { description ->
            require(description.length <= 1000) {
                "Описание напоминания не может превышать 1000 символов"
            }
        }
        
        // Для завершенных напоминаний не проверяем время
        if (!reminder.isCompleted) {
            require(reminder.dateTime > Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())) {
                "Дата и время напоминания должны быть в будущем"
            }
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
        if (reminder.locationLatitude != null && reminder.locationLongitude != null) {
            require(reminder.locationLatitude!! in -90.0..90.0) {
                "Широта должна быть в диапазоне от -90 до 90"
            }
            require(reminder.locationLongitude!! in -180.0..180.0) {
                "Долгота должна быть в диапазоне от -180 до 180"
            }
            reminder.locationRadius?.let { radius ->
                require(radius > 0.0) {
                    "Радиус геозоны должен быть больше 0"
                }
            }
        }
    }
}