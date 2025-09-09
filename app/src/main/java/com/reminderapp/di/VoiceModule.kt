package com.reminderapp.di

import android.content.Context
import com.reminderapp.voice.VoicePermissionHelper
import com.reminderapp.voice.VoiceRecognitionManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object VoiceModule {
    
    @Provides
    @Singleton
    fun provideVoiceRecognitionManager(
        @ApplicationContext context: Context
    ): VoiceRecognitionManager {
        return VoiceRecognitionManager(context)
    }
    
    @Provides
    @Singleton
    fun provideVoicePermissionHelper(
        @ApplicationContext context: Context
    ): VoicePermissionHelper {
        return VoicePermissionHelper(context)
    }
}