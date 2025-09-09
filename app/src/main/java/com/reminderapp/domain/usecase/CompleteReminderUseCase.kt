package com.reminderapp.domain.usecase

import com.reminderapp.domain.repository.ReminderRepository
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

class CompleteReminderUseCase @Inject constructor(
    private val reminderRepository: ReminderRepository
) {
    
    suspend operator fun invoke(reminderId: Long): Result<Unit> {
        return try {
            require(reminderId > 0) {
                "ID напоминания должен быть больше 0"
            }
            
            // Проверяем, что напоминание существует
            val existingReminder = reminderRepository.getReminderById(reminderId)
                ?: throw IllegalArgumentException("Напоминание с ID $reminderId не найдено")
            
            require(!existingReminder.isCompleted) {
                "Напоминание уже отмечено как выполненное"
            }
            
            val completedAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            reminderRepository.completeReminder(reminderId, completedAt)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}