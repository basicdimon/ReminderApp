package com.reminderapp.domain.usecase

import com.reminderapp.domain.model.Reminder
import com.reminderapp.domain.repository.ReminderRepository
import javax.inject.Inject

class GetReminderByIdUseCase @Inject constructor(
    private val reminderRepository: ReminderRepository
) {
    
    suspend operator fun invoke(id: Long): Result<Reminder?> {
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
}