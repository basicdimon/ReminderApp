package com.reminderapp.voice

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VoicePermissionHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    fun hasRecordAudioPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    fun getPermissionStatus(): VoicePermissionStatus {
        return if (hasRecordAudioPermission()) {
            VoicePermissionStatus.GRANTED
        } else {
            VoicePermissionStatus.DENIED
        }
    }
    
    fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }
    
    companion object {
        const val RECORD_AUDIO_PERMISSION = Manifest.permission.RECORD_AUDIO
        const val PERMISSION_REQUEST_CODE = 1001
    }
}

enum class VoicePermissionStatus {
    GRANTED,
    DENIED
}