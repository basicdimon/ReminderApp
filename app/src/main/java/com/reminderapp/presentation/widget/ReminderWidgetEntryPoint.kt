package com.reminderapp.presentation.widget

import com.reminderapp.domain.repository.ReminderRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface ReminderWidgetEntryPoint {
    fun reminderRepository(): ReminderRepository
}