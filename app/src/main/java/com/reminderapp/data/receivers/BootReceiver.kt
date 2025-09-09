package com.reminderapp.data.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.reminderapp.scheduler.RestoreRemindersWorker
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            intent.action == Intent.ACTION_PACKAGE_REPLACED) {
            
            // Запускаем Worker для восстановления всех активных напоминаний
            val workRequest = OneTimeWorkRequestBuilder<RestoreRemindersWorker>()
                .build()
            
            WorkManager.getInstance(context)
                .enqueue(workRequest)
        }
    }
}