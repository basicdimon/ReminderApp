package com.reminderapp.presentation.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reminderapp.R
import com.reminderapp.domain.model.Priority
import com.reminderapp.domain.model.Reminder
import com.reminderapp.domain.model.RepeatType
import com.reminderapp.presentation.ui.component.DateTimePicker
import com.reminderapp.presentation.ui.component.PrioritySelector
import com.reminderapp.presentation.ui.component.RepeatSelector
import com.reminderapp.presentation.ui.component.TagInput
import com.reminderapp.presentation.ui.components.VoiceInputDialog
import com.reminderapp.presentation.viewmodel.ReminderViewModel
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEditReminderScreen(
    reminderId: Long? = null,
    onNavigateBack: () -> Unit,
    viewModel: ReminderViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedReminder by viewModel.selectedReminder.collectAsStateWithLifecycle()
    
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dateTime by remember { 
        mutableStateOf(
            Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                .let { 
                    LocalDateTime(
                        year = it.year,
                        month = it.month,
                        dayOfMonth = it.dayOfMonth,
                        hour = it.hour,
                        minute = it.minute + 10,
                        second = it.second,
                        nanosecond = it.nanosecond
                    )
                } // Добавляем 10 минут к текущему времени
        )
    }
    var priority by remember { mutableStateOf(Priority.MEDIUM) }
    var repeatType by remember { mutableStateOf(RepeatType.NONE) }
    var tags by remember { mutableStateOf<List<String>>(listOf()) }
    var enableNotifications by remember { mutableStateOf(true) }
    var showVoiceDialog by remember { mutableStateOf(false) }
    
    val isEditMode = reminderId != null
    
    // Загружаем данные для редактирования
    LaunchedEffect(reminderId) {
        reminderId?.let { id ->
            // Здесь можно загрузить напоминание по ID
            // viewModel.loadReminderById(id)
        }
    }
    
    // Заполняем поля при загрузке напоминания для редактирования
    LaunchedEffect(selectedReminder) {
        selectedReminder?.let { reminder ->
            title = reminder.title
            description = reminder.description ?: ""
            dateTime = reminder.dateTime
            priority = reminder.priority
            repeatType = reminder.repeatType
            tags = reminder.tags
            enableNotifications = !reminder.isSilent
        }
    }
    
    val canSave = title.isNotBlank() && dateTime > Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) {
                            stringResource(R.string.edit_reminder)
                        } else {
                            stringResource(R.string.create_reminder)
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val reminder = if (isEditMode) {
                                selectedReminder?.let { existing ->
                                    Reminder(
                                        id = existing.id,
                                        title = title,
                                        description = description.takeIf { it.isNotBlank() } ?: "",
                                        note = existing.note,
                                        dateTime = dateTime,
                                        isCompleted = existing.isCompleted,
                                        isActive = existing.isActive,
                                        isDeleted = existing.isDeleted,
                                        repeatType = repeatType,
                                        repeatInterval = existing.repeatInterval,
                                        repeatDaysOfWeek = existing.repeatDaysOfWeek,
                                        repeatEndDate = existing.repeatEndDate,
                                        customRRule = existing.customRRule,
                                        priority = priority,
                                        tags = tags,
                                        reminderMinutesBefore = existing.reminderMinutesBefore,
                                        soundUri = existing.soundUri,
                                        vibrationPattern = existing.vibrationPattern,
                                        isSilent = existing.isSilent,
                                        snoozeCount = existing.snoozeCount,
                                        maxSnoozeCount = existing.maxSnoozeCount,
                                        snoozeIntervalMinutes = existing.snoozeIntervalMinutes,
                                        lastSnoozeTime = existing.lastSnoozeTime,
                                        createdAt = existing.createdAt,
                                        updatedAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()),
                                        completedAt = existing.completedAt,
                                        locationLatitude = existing.locationLatitude,
                                        locationLongitude = existing.locationLongitude,
                                        locationRadius = existing.locationRadius,
                                        locationTriggerType = existing.locationTriggerType
                                    )
                                }
                            } else {
                                Reminder(
                                    id = 0L,
                                    title = title,
                                    description = description.takeIf { it.isNotBlank() } ?: "",
                                    note = "",
                                    dateTime = dateTime,
                                    isCompleted = false,
                                    isActive = true,
                                    isDeleted = false,
                                    repeatType = repeatType,
                                    repeatInterval = 1,
                                    repeatDaysOfWeek = emptyList(),
                                    repeatEndDate = null,
                                    customRRule = null,
                                    priority = priority,
                                    tags = tags,
                                    reminderMinutesBefore = 0,
                                    soundUri = null,
                                    vibrationPattern = null,
                                    isSilent = false,
                                    snoozeCount = 0,
                                    maxSnoozeCount = 3,
                                    snoozeIntervalMinutes = 10,
                                    lastSnoozeTime = null,
                                    createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()),
                                    updatedAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()),
                                    completedAt = null,
                                    locationLatitude = null,
                                    locationLongitude = null,
                                    locationRadius = null,
                                    locationTriggerType = null
                                )
                            }
                            
                            reminder?.let {
                                if (isEditMode) {
                                    viewModel.updateReminder(it)
                                } else {
                                    viewModel.createReminder(it)
                                }
                                onNavigateBack()
                            }
                        },
                        enabled = canSave
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = stringResource(R.string.save)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Заголовок с голосовым вводом
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.reminder_title)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = title.isBlank(),
                trailingIcon = {
                    IconButton(
                        onClick = { showVoiceDialog = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = stringResource(R.string.voice_input_title)
                        )
                    }
                }
            )
            
            // Описание
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(stringResource(R.string.reminder_note)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5
            )
            
            // Дата и время
            DateTimePicker(
                dateTime = dateTime,
                onDateTimeChange = { dateTime = it },
                modifier = Modifier.fillMaxWidth()
            )
            
            // Приоритет
            PrioritySelector(
                selectedPriority = priority,
                onPriorityChange = { priority = it },
                modifier = Modifier.fillMaxWidth()
            )
            
            // Повторение
            RepeatSelector(
                selectedRepeat = repeatType,
                onRepeatChange = { repeatType = it },
                modifier = Modifier.fillMaxWidth()
            )
            
            // Теги
            TagInput(
                tags = tags,
                onTagsChange = { tags = it },
                modifier = Modifier.fillMaxWidth()
            )
            
            // Уведомления
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.enable_notifications),
                    style = MaterialTheme.typography.bodyLarge
                )
                Switch(
                    checked = enableNotifications,
                    onCheckedChange = { enableNotifications = it }
                )
            }
            
            // Показываем ошибки
            if (uiState.error != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    val errorMessage = uiState.error
                    if (errorMessage != null) {
                        Text(
                            text = errorMessage,
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
            
            // Индикатор загрузки
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
        
        // Диалог голосового ввода
        VoiceInputDialog(
            isVisible = showVoiceDialog,
            onDismiss = { showVoiceDialog = false },
            onTextRecognized = { recognizedText ->
                title = recognizedText
                showVoiceDialog = false
            }
        )
    }
}