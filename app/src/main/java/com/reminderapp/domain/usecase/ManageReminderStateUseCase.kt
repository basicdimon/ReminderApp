package com.reminderapp.domain.usecase

import com.reminderapp.domain.repository.ReminderRepository
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

class ManageReminderStateUseCase @Inject constructor(
    private val reminderRepository: ReminderRepository
) {
    
    suspend fun completeReminder(reminderId: Long): Result<Unit> {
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
    
    suspend fun snoozeReminder(
        reminderId: Long,
        snoozeMinutes: Int = 10
    ): Result<Unit> {
        return try {
            require(reminderId > 0) {
                "ID напоминания должен быть больше 0"
            }
            
            require(snoozeMinutes > 0) {
                "Время отсрочки должно быть больше 0 минут"
            }
            
            // Проверяем, что напоминание существует
            val existingReminder = reminderRepository.getReminderById(reminderId)
                ?: throw IllegalArgumentException("Напоминание с ID $reminderId не найдено")
            
            require(!existingReminder.isCompleted) {
                "Нельзя отложить выполненное напоминание"
            }
            
            val currentTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            val newDateTime = currentTime.let {
                LocalDateTime(
                    it.date,
                    kotlinx.datetime.LocalTime(
                        it.hour,
                        it.minute + snoozeMinutes,
                        it.second
                    )
                )
            }
            
            reminderRepository.snoozeReminder(reminderId, currentTime, newDateTime)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun snoozeReminderUntil(
        reminderId: Long,
        newDateTime: LocalDateTime
    ): Result<Unit> {
        return try {
            require(reminderId > 0) {
                "ID напоминания должен быть больше 0"
            }
            
            val currentTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            require(newDateTime > currentTime) {
                "Новое время напоминания должно быть в будущем"
            }
            
            // Проверяем, что напоминание существует
            val existingReminder = reminderRepository.getReminderById(reminderId)
                ?: throw IllegalArgumentException("Напоминание с ID $reminderId не найдено")
            
            require(!existingReminder.isCompleted) {
                "Нельзя отложить выполненное напоминание"
            }
            
            reminderRepository.snoozeReminder(reminderId, currentTime, newDateTime)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun markReminderAsIncomplete(reminderId: Long): Result<Unit> {
        return try {
            require(reminderId > 0) {
                "ID напоминания должен быть больше 0"
            }
            
            // Проверяем, что напоминание существует
            val existingReminder = reminderRepository.getReminderById(reminderId)
                ?: throw IllegalArgumentException("Напоминание с ID $reminderId не найдено")
            
            require(existingReminder.isCompleted) {
                "Напоминание уже отмечено как невыполненное"
            }
            
            // Создаем обновленное напоминание
            val updatedReminder = existingReminder.copy(
                isCompleted = false,
                completedAt = null,
                updatedAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            )
            
            reminderRepository.updateReminder(updatedReminder)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun bulkCompleteReminders(reminderIds: List<Long>): Result<Unit> {
        return try {
            require(reminderIds.isNotEmpty()) {
                "Список ID напоминаний не может быть пустым"
            }
            
            require(reminderIds.all { it > 0 }) {
                "Все ID напоминаний должны быть больше 0"
            }
            
            val completedAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            
            // Проверяем и завершаем каждое напоминание
            for (reminderId in reminderIds) {
                val existingReminder = reminderRepository.getReminderById(reminderId)
                    ?: throw IllegalArgumentException("Напоминание с ID $reminderId не найдено")
                
                if (!existingReminder.isCompleted) {
                    reminderRepository.completeReminder(reminderId, completedAt)
                }
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}