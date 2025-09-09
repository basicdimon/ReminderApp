package com.reminderapp.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VoiceRecognitionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private var speechRecognizer: SpeechRecognizer? = null
    private var isListening = false
    
    private val _recognitionState = MutableStateFlow<VoiceRecognitionState>(VoiceRecognitionState.Idle)
    val recognitionState: StateFlow<VoiceRecognitionState> = _recognitionState.asStateFlow()
    
    private val _recognizedText = MutableStateFlow("")
    val recognizedText: StateFlow<String> = _recognizedText.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    fun isRecognitionAvailable(): Boolean {
        return SpeechRecognizer.isRecognitionAvailable(context)
    }
    
    fun startListening(language: String = "ru-RU") {
        if (isListening) return
        
        try {
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
            
            speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _recognitionState.value = VoiceRecognitionState.Listening
                    _error.value = null
                }
                
                override fun onBeginningOfSpeech() {
                    _recognitionState.value = VoiceRecognitionState.Speaking
                }
                
                override fun onRmsChanged(rmsdB: Float) {
                    // Можно использовать для визуализации уровня звука
                }
                
                override fun onBufferReceived(buffer: ByteArray?) {
                    // Не используется
                }
                
                override fun onEndOfSpeech() {
                    _recognitionState.value = VoiceRecognitionState.Processing
                }
                
                override fun onError(error: Int) {
                    isListening = false
                    _recognitionState.value = VoiceRecognitionState.Error
                    _error.value = getErrorMessage(error)
                }
                
                override fun onResults(results: Bundle?) {
                    isListening = false
                    _recognitionState.value = VoiceRecognitionState.Success
                    
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    if (!matches.isNullOrEmpty()) {
                        _recognizedText.value = matches[0]
                    }
                }
                
                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    if (!matches.isNullOrEmpty()) {
                        _recognizedText.value = matches[0]
                    }
                }
                
                override fun onEvent(eventType: Int, params: Bundle?) {
                    // Не используется
                }
            })
            
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language)
                putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2000)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 2000)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 1500)
            }
            
            isListening = true
            _recognitionState.value = VoiceRecognitionState.Initializing
            speechRecognizer?.startListening(intent)
            
        } catch (e: Exception) {
            _recognitionState.value = VoiceRecognitionState.Error
            _error.value = e.message ?: "Unknown error occurred"
        }
    }
    
    fun stopListening() {
        if (isListening) {
            isListening = false
            speechRecognizer?.stopListening()
            _recognitionState.value = VoiceRecognitionState.Idle
        }
    }
    
    fun cancelListening() {
        if (isListening) {
            isListening = false
            speechRecognizer?.cancel()
            _recognitionState.value = VoiceRecognitionState.Idle
        }
    }
    
    fun destroy() {
        speechRecognizer?.destroy()
        speechRecognizer = null
        isListening = false
        _recognitionState.value = VoiceRecognitionState.Idle
    }
    
    fun clearRecognizedText() {
        _recognizedText.value = ""
    }
    
    fun clearError() {
        _error.value = null
    }
    
    private fun getErrorMessage(error: Int): String {
        return when (error) {
            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
            SpeechRecognizer.ERROR_CLIENT -> "Client side error"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
            SpeechRecognizer.ERROR_NETWORK -> "Network error"
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
            SpeechRecognizer.ERROR_NO_MATCH -> "No speech input"
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "RecognitionService busy"
            SpeechRecognizer.ERROR_SERVER -> "Server error"
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech input"
            else -> "Unknown error"
        }
    }
}

sealed class VoiceRecognitionState {
    object Idle : VoiceRecognitionState()
    object Initializing : VoiceRecognitionState()
    object Listening : VoiceRecognitionState()
    object Speaking : VoiceRecognitionState()
    object Processing : VoiceRecognitionState()
    object Success : VoiceRecognitionState()
    object Error : VoiceRecognitionState()
}