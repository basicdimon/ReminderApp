package com.reminderapp.presentation.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.reminderapp.R
import com.reminderapp.voice.VoicePermissionHelper
import com.reminderapp.voice.VoiceRecognitionState

@Composable
fun VoiceInputButton(
    onTextRecognized: (String) -> Unit,
    modifier: Modifier = Modifier,
    voiceInputViewModel: VoiceInputViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val recognitionState by voiceInputViewModel.recognitionState.collectAsState()
    val recognizedText by voiceInputViewModel.recognizedText.collectAsState()
    val error by voiceInputViewModel.error.collectAsState()
    val hasPermission by voiceInputViewModel.hasPermission.collectAsState()
    
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        voiceInputViewModel.onPermissionResult(isGranted)
    }
    
    LaunchedEffect(recognizedText) {
        if (recognizedText.isNotEmpty() && recognitionState == VoiceRecognitionState.Success) {
            onTextRecognized(recognizedText)
            voiceInputViewModel.clearRecognizedText()
        }
    }
    
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        VoiceButton(
            recognitionState = recognitionState,
            hasPermission = hasPermission,
            onStartListening = {
                if (hasPermission) {
                    voiceInputViewModel.startListening()
                } else {
                    permissionLauncher.launch(VoicePermissionHelper.RECORD_AUDIO_PERMISSION)
                }
            },
            onStopListening = {
                voiceInputViewModel.stopListening()
            }
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        VoiceStatusText(
            recognitionState = recognitionState,
            recognizedText = recognizedText,
            error = error
        )
    }
}

@Composable
private fun VoiceButton(
    recognitionState: VoiceRecognitionState,
    hasPermission: Boolean,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit
) {
    val isListening = recognitionState in listOf(
        VoiceRecognitionState.Initializing,
        VoiceRecognitionState.Listening,
        VoiceRecognitionState.Speaking,
        VoiceRecognitionState.Processing
    )
    
    val scale by animateFloatAsState(
        targetValue = if (isListening) 1.2f else 1f,
        animationSpec = tween(300),
        label = "voice_button_scale"
    )
    
    val buttonColor = when {
        !hasPermission -> MaterialTheme.colorScheme.error
        isListening -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.secondary
    }
    
    val icon = when {
        !hasPermission -> Icons.Default.MicOff
        isListening -> Icons.Default.Stop
        else -> Icons.Default.Mic
    }
    
    FloatingActionButton(
        onClick = {
            if (isListening) {
                onStopListening()
            } else {
                onStartListening()
            }
        },
        modifier = Modifier
            .size(64.dp)
            .scale(scale),
        containerColor = buttonColor,
        shape = CircleShape
    ) {
        Icon(
            imageVector = icon,
            contentDescription = if (isListening) {
                stringResource(R.string.stop_voice_input)
            } else {
                stringResource(R.string.start_voice_input)
            },
            tint = Color.White,
            modifier = Modifier.size(32.dp)
        )
    }
}

@Composable
private fun VoiceStatusText(
    recognitionState: VoiceRecognitionState,
    recognizedText: String,
    error: String?
) {
    val statusText = when (recognitionState) {
        VoiceRecognitionState.Idle -> ""
        VoiceRecognitionState.Initializing -> stringResource(R.string.voice_initializing)
        VoiceRecognitionState.Listening -> stringResource(R.string.voice_listening)
        VoiceRecognitionState.Speaking -> stringResource(R.string.voice_speaking)
        VoiceRecognitionState.Processing -> stringResource(R.string.voice_processing)
        VoiceRecognitionState.Success -> recognizedText
        VoiceRecognitionState.Error -> error ?: stringResource(R.string.voice_error)
    }
    
    val textColor = when (recognitionState) {
        VoiceRecognitionState.Error -> MaterialTheme.colorScheme.error
        VoiceRecognitionState.Success -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }
    
    if (statusText.isNotEmpty()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
            )
        ) {
            Text(
                text = statusText,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                textAlign = TextAlign.Center,
                color = textColor,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun VoiceInputDialog(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onTextRecognized: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (isVisible) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = stringResource(R.string.voice_input_title),
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                VoiceInputButton(
                    onTextRecognized = { text ->
                        onTextRecognized(text)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.cancel))
                }
            },
            modifier = modifier
        )
    }
}