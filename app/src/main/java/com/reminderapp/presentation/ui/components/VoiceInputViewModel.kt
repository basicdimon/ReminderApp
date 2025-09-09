package com.reminderapp.presentation.ui.components

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reminderapp.voice.VoicePermissionHelper
import com.reminderapp.voice.VoicePermissionStatus
import com.reminderapp.voice.VoiceRecognitionManager
import com.reminderapp.voice.VoiceRecognitionState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VoiceInputViewModel @Inject constructor(
    private val voiceRecognitionManager: VoiceRecognitionManager,
    private val voicePermissionHelper: VoicePermissionHelper
) : ViewModel() {
    
    val recognitionState: StateFlow<VoiceRecognitionState> = voiceRecognitionManager.recognitionState
    val recognizedText: StateFlow<String> = voiceRecognitionManager.recognizedText
    val error: StateFlow<String?> = voiceRecognitionManager.error
    
    private val _hasPermission = MutableStateFlow(false)
    val hasPermission: StateFlow<Boolean> = _hasPermission.asStateFlow()
    
    private val _language = MutableStateFlow("ru-RU")
    val language: StateFlow<String> = _language.asStateFlow()
    
    init {
        checkPermissions()
    }
    
    private fun checkPermissions() {
        _hasPermission.value = voicePermissionHelper.hasRecordAudioPermission()
    }
    
    fun onPermissionResult(isGranted: Boolean) {
        _hasPermission.value = isGranted
        if (isGranted && voiceRecognitionManager.isRecognitionAvailable()) {
            startListening()
        }
    }
    
    fun startListening() {
        viewModelScope.launch {
            if (_hasPermission.value && voiceRecognitionManager.isRecognitionAvailable()) {
                voiceRecognitionManager.startListening(_language.value)
            }
        }
    }
    
    fun stopListening() {
        viewModelScope.launch {
            voiceRecognitionManager.stopListening()
        }
    }
    
    fun cancelListening() {
        viewModelScope.launch {
            voiceRecognitionManager.cancelListening()
        }
    }
    
    fun clearRecognizedText() {
        voiceRecognitionManager.clearRecognizedText()
    }
    
    fun clearError() {
        voiceRecognitionManager.clearError()
    }
    
    fun setLanguage(language: String) {
        _language.value = language
    }
    
    fun openAppSettings() {
        voicePermissionHelper.openAppSettings()
    }
    
    override fun onCleared() {
        super.onCleared()
        voiceRecognitionManager.destroy()
    }
}