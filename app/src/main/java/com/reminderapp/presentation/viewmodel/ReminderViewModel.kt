package com.reminderapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reminderapp.domain.model.Priority
import com.reminderapp.domain.model.Reminder
import com.reminderapp.domain.usecase.CreateReminderUseCase
import com.reminderapp.domain.usecase.DeleteReminderUseCase
import com.reminderapp.domain.usecase.GetRemindersUseCase
import com.reminderapp.domain.usecase.ManageReminderStateUseCase
import com.reminderapp.domain.usecase.UpdateReminderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import javax.inject.Inject

@HiltViewModel
class ReminderViewModel @Inject constructor(
    private val getRemindersUseCase: GetRemindersUseCase,
    private val createReminderUseCase: CreateReminderUseCase,
    private val updateReminderUseCase: UpdateReminderUseCase,
    private val deleteReminderUseCase: DeleteReminderUseCase,
    private val manageReminderStateUseCase: ManageReminderStateUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ReminderUiState())
    val uiState: StateFlow<ReminderUiState> = _uiState.asStateFlow()
    
    private val _reminders = MutableStateFlow<List<Reminder>>(emptyList())
    val reminders: StateFlow<List<Reminder>> = _reminders.asStateFlow()
    
    private val _selectedReminder = MutableStateFlow<Reminder?>(null)
    val selectedReminder: StateFlow<Reminder?> = _selectedReminder.asStateFlow()
    
    init {
        loadReminders()
    }
    
    fun loadReminders() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            getRemindersUseCase.getAllActiveReminders()
                .catch { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Ошибка загрузки напоминаний"
                    )
                }
                .collect { reminderList ->
                    _reminders.value = reminderList
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null
                    )
                }
        }
    }
    
    fun loadIncompleteReminders() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            getRemindersUseCase.getActiveIncompleteReminders()
                .catch { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Ошибка загрузки напоминаний"
                    )
                }
                .collect { reminderList ->
                    _reminders.value = reminderList
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null
                    )
                }
        }
    }
    
    fun loadTodayReminders() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            getRemindersUseCase.getTodayReminders()
                .catch { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Ошибка загрузки напоминаний"
                    )
                }
                .collect { reminderList ->
                    _reminders.value = reminderList
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null
                    )
                }
        }
    }
    
    fun searchReminders(query: String) {
        if (query.isBlank()) {
            loadReminders()
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            getRemindersUseCase.searchReminders(query)
                .catch { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Ошибка поиска напоминаний"
                    )
                }
                .collect { reminderList ->
                    _reminders.value = reminderList
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null
                    )
                }
        }
    }
    
    fun filterByPriority(priority: Priority) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            getRemindersUseCase.getRemindersByPriority(priority)
                .catch { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Ошибка фильтрации напоминаний"
                    )
                }
                .collect { reminderList ->
                    _reminders.value = reminderList
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null
                    )
                }
        }
    }
    
    fun createReminder(reminder: Reminder) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            createReminderUseCase(reminder)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Напоминание создано успешно"
                    )
                    loadReminders()
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Ошибка создания напоминания"
                    )
                }
        }
    }
    
    fun updateReminder(reminder: Reminder) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            updateReminderUseCase(reminder)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Напоминание обновлено успешно"
                    )
                    loadReminders()
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Ошибка обновления напоминания"
                    )
                }
        }
    }
    
    fun deleteReminder(reminderId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            deleteReminderUseCase(reminderId)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Напоминание удалено успешно"
                    )
                    loadReminders()
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Ошибка удаления напоминания"
                    )
                }
        }
    }
    
    fun completeReminder(reminderId: Long) {
        viewModelScope.launch {
            manageReminderStateUseCase.completeReminder(reminderId)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Напоминание отмечено как выполненное"
                    )
                    loadReminders()
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        error = exception.message ?: "Ошибка завершения напоминания"
                    )
                }
        }
    }
    
    fun snoozeReminder(reminderId: Long, minutes: Int = 10) {
        viewModelScope.launch {
            manageReminderStateUseCase.snoozeReminder(reminderId, minutes)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Напоминание отложено на $minutes минут"
                    )
                    loadReminders()
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        error = exception.message ?: "Ошибка отсрочки напоминания"
                    )
                }
        }
    }
    
    fun snoozeReminderUntil(reminderId: Long, dateTime: LocalDateTime) {
        viewModelScope.launch {
            manageReminderStateUseCase.snoozeReminderUntil(reminderId, dateTime)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Напоминание отложено до указанного времени"
                    )
                    loadReminders()
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        error = exception.message ?: "Ошибка отсрочки напоминания"
                    )
                }
        }
    }
    
    fun selectReminder(reminder: Reminder?) {
        _selectedReminder.value = reminder
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }
    
    fun getOverdueReminders() {
        viewModelScope.launch {
            getRemindersUseCase.getOverdueReminders()
                .onSuccess { overdueList ->
                    _reminders.value = overdueList
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        error = exception.message ?: "Ошибка загрузки просроченных напоминаний"
                    )
                }
        }
    }
}

data class ReminderUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)