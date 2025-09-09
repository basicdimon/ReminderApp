package com.reminderapp.di

import android.content.Context
import com.reminderapp.notification.NotificationHelper
import com.reminderapp.notification.NotificationPermissionHelper
import com.reminderapp.notification.ReminderNotificationManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NotificationModule {
    
    @Provides
    @Singleton
    fun provideReminderNotificationManager(
        @ApplicationContext context: Context
    ): ReminderNotificationManager {
        return ReminderNotificationManager(context)
    }
    
    @Provides
    @Singleton
    fun provideNotificationPermissionHelper(
        @ApplicationContext context: Context
    ): NotificationPermissionHelper {
        return NotificationPermissionHelper(context)
    }
    
    @Provides
    @Singleton
    fun provideNotificationHelper(
        @ApplicationContext context: Context,
        notificationManager: ReminderNotificationManager
    ): NotificationHelper {
        return NotificationHelper(context, notificationManager)
    }
}