package com.reminderapp.data.export

import android.content.Context
import android.net.Uri
import com.reminderapp.domain.model.Reminder
import com.reminderapp.domain.repository.ReminderRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataExportImportManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val reminderRepository: ReminderRepository
) {
    
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }
    
    suspend fun exportRemindersToJson(): Result<String> = withContext(Dispatchers.IO) {
        try {
            val reminders = reminderRepository.exportReminders()
            val exportData = ExportData(
                version = EXPORT_VERSION,
                exportDate = kotlinx.datetime.Clock.System.now().toString(),
                reminders = reminders
            )
            val jsonString = json.encodeToString(exportData)
            Result.success(jsonString)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun exportRemindersToFile(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val jsonResult = exportRemindersToJson()
            if (jsonResult.isFailure) {
                return@withContext Result.failure(jsonResult.exceptionOrNull()!!)
            }
            
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                outputStream.write(jsonResult.getOrThrow().toByteArray())
                outputStream.flush()
            } ?: return@withContext Result.failure(IOException("Не удалось открыть файл для записи"))
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun importRemindersFromJson(jsonString: String): Result<ImportResult> = withContext(Dispatchers.IO) {
        try {
            val exportData = json.decodeFromString<ExportData>(jsonString)
            
            if (exportData.version > EXPORT_VERSION) {
                return@withContext Result.failure(
                    UnsupportedOperationException("Версия файла не поддерживается")
                )
            }
            
            val existingReminders = reminderRepository.exportReminders()
            val newReminders = exportData.reminders.filter { importReminder ->
                existingReminders.none { existing ->
                    existing.title == importReminder.title &&
                    existing.dateTime == importReminder.dateTime &&
                    existing.description == importReminder.description
                }
            }
            
            if (newReminders.isNotEmpty()) {
                val remindersToImport = newReminders.map { it.copy(id = 0L) }
                reminderRepository.importReminders(remindersToImport)
            }
            
            val importResult = ImportResult(
                totalReminders = exportData.reminders.size,
                importedReminders = newReminders.size,
                skippedReminders = exportData.reminders.size - newReminders.size
            )
            
            Result.success(importResult)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun importRemindersFromFile(uri: Uri): Result<ImportResult> = withContext(Dispatchers.IO) {
        try {
            val jsonString = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                inputStream.readBytes().toString(Charsets.UTF_8)
            } ?: return@withContext Result.failure(IOException("Не удалось прочитать файл"))
            
            importRemindersFromJson(jsonString)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun exportSettings(): Result<String> = withContext(Dispatchers.IO) {
        try {
            val sharedPrefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
            val settings = mutableMapOf<String, Any?>()
            
            sharedPrefs.all.forEach { (key, value) ->
                settings[key] = value
            }
            
            val settingsData = SettingsExportData(
                version = SETTINGS_VERSION,
                exportDate = kotlinx.datetime.Clock.System.now().toString(),
                settings = settings
            )
            
            val jsonString = json.encodeToString(settingsData)
            Result.success(jsonString)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun importSettings(jsonString: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val settingsData = json.decodeFromString<SettingsExportData>(jsonString)
            
            if (settingsData.version > SETTINGS_VERSION) {
                return@withContext Result.failure(
                    UnsupportedOperationException("Версия настроек не поддерживается")
                )
            }
            
            val sharedPrefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
            val editor = sharedPrefs.edit()
            
            settingsData.settings.forEach { (key, value) ->
                when (value) {
                    is String -> editor.putString(key, value)
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putLong(key, value)
                    is Float -> editor.putFloat(key, value)
                    is Boolean -> editor.putBoolean(key, value)
                }
            }
            
            editor.apply()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    companion object {
        private const val EXPORT_VERSION = 1
        private const val SETTINGS_VERSION = 1
    }
}