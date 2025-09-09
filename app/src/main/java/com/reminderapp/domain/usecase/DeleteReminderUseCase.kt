package com.reminderapp.domain.usecase

import com.reminderapp.domain.repository.ReminderRepository
import javax.inject.Inject

class DeleteReminderUseCase @Inject constructor(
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
            
            // Мягкое удаление напоминания
            reminderRepository.deleteReminder(reminderId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deleteMultiple(reminderIds: List<Long>): Result<Unit> {
        return try {
            require(reminderIds.isNotEmpty()) {
                "Список ID напоминаний не может быть пустым"
            }
            
            require(reminderIds.all { it > 0 }) {
                "Все ID напоминаний должны быть больше 0"
            }
            
            // Проверяем, что все напоминания существуют
            for (id in reminderIds) {
                val existingReminder = reminderRepository.getReminderById(id)
                    ?: throw IllegalArgumentException("Напоминание с ID $id не найдено")
            }
            
            // Массовое удаление напоминаний
            reminderRepository.deleteReminders(reminderIds)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deleteAll(): Result<Unit> {
        return try {
            reminderRepository.deleteAllReminders()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}