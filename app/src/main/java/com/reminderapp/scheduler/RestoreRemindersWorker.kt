package com.reminderapp.scheduler

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.reminderapp.domain.repository.ReminderRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class RestoreRemindersWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val reminderRepository: ReminderRepository,
    private val reminderScheduler: ReminderScheduler
) : CoroutineWorker(context, workerParams) {
    
    override suspend fun doWork(): Result {
        return try {
            // Получаем все активные напоминания
            val activeReminders = reminderRepository.getAllActiveReminders().first()
                .filter { !it.isCompleted && !it.isDeleted }
            
            // Планируем все активные напоминания заново
            reminderScheduler.scheduleAllActiveReminders(activeReminders)
            
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}