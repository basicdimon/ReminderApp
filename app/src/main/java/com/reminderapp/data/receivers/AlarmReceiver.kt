package com.reminderapp.data.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Data
import com.reminderapp.scheduler.ReminderWorker
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AlarmReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra("reminder_id", -1L)
        val reminderTitle = intent.getStringExtra("reminder_title") ?: ""
        val reminderDescription = intent.getStringExtra("reminder_description") ?: ""
        val reminderPriority = intent.getStringExtra("reminder_priority") ?: "MEDIUM"
        
        if (reminderId != -1L) {
            // Запускаем Worker для обработки напоминания
            val workRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInputData(
                    Data.Builder()
                        .putLong("reminder_id", reminderId)
                        .putString("reminder_title", reminderTitle)
                        .putString("reminder_description", reminderDescription)
                        .putString("reminder_priority", reminderPriority)
                        .build()
                )
                .build()
            
            WorkManager.getInstance(context)
                .enqueue(workRequest)
        }
    }
}