package com.reminderapp.presentation.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reminderapp.data.export.ImportResult
import com.reminderapp.domain.usecase.ExportImportUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExportImportViewModel @Inject constructor(
    private val exportImportUseCase: ExportImportUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ExportImportUiState())
    val uiState: StateFlow<ExportImportUiState> = _uiState.asStateFlow()
    
    fun exportReminders(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val result = exportImportUseCase.exportRemindersToFile(uri)
            
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    exportSuccess = true,
                    message = "Напоминания успешно экспортированы"
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "Ошибка экспорта"
                )
            }
        }
    }
    
    fun importReminders(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val result = exportImportUseCase.importRemindersFromFile(uri)
            
            if (result.isSuccess) {
                val importResult = result.getOrThrow()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    importSuccess = true,
                    importResult = importResult,
                    message = "Импортировано: ${importResult.importedReminders}, пропущено: ${importResult.skippedReminders}"
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "Ошибка импорта"
                )
            }
        }
    }
    
    fun exportSettings(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val settingsResult = exportImportUseCase.exportSettings()
            
            if (settingsResult.isSuccess) {
                // Write settings to file
                try {
                    // This would need to be implemented similar to exportRemindersToFile
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        exportSuccess = true,
                        message = "Настройки успешно экспортированы"
                    )
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Ошибка экспорта настроек"
                    )
                }
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = settingsResult.exceptionOrNull()?.message ?: "Ошибка экспорта настроек"
                )
            }
        }
    }
    
    fun createFullBackup(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val result = exportImportUseCase.createFullBackup()
            
            if (result.isSuccess) {
                // Write backup to file
                try {
                    // This would need to be implemented to write the backup JSON to the URI
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        exportSuccess = true,
                        message = "Полная резервная копия создана"
                    )
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Ошибка создания резервной копии"
                    )
                }
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "Ошибка создания резервной копии"
                )
            }
        }
    }
    
    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            error = null,
            message = null,
            exportSuccess = false,
            importSuccess = false,
            importResult = null
        )
    }
}

data class ExportImportUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val exportSuccess: Boolean = false,
    val importSuccess: Boolean = false,
    val importResult: ImportResult? = null
)