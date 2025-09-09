package com.reminderapp.domain.usecase

import android.net.Uri
import com.reminderapp.data.export.DataExportImportManager
import com.reminderapp.data.export.ImportResult
import javax.inject.Inject

class ExportImportUseCase @Inject constructor(
    private val dataExportImportManager: DataExportImportManager
) {
    
    suspend fun exportRemindersToJson(): Result<String> {
        return dataExportImportManager.exportRemindersToJson()
    }
    
    suspend fun exportRemindersToFile(uri: Uri): Result<Unit> {
        return dataExportImportManager.exportRemindersToFile(uri)
    }
    
    suspend fun importRemindersFromJson(jsonString: String): Result<ImportResult> {
        return dataExportImportManager.importRemindersFromJson(jsonString)
    }
    
    suspend fun importRemindersFromFile(uri: Uri): Result<ImportResult> {
        return dataExportImportManager.importRemindersFromFile(uri)
    }
    
    suspend fun exportSettings(): Result<String> {
        return dataExportImportManager.exportSettings()
    }
    
    suspend fun importSettings(jsonString: String): Result<Unit> {
        return dataExportImportManager.importSettings(jsonString)
    }
    
    suspend fun createFullBackup(): Result<String> {
        return try {
            val remindersResult = exportRemindersToJson()
            val settingsResult = exportSettings()
            
            if (remindersResult.isFailure) {
                return Result.failure(remindersResult.exceptionOrNull()!!)
            }
            
            if (settingsResult.isFailure) {
                return Result.failure(settingsResult.exceptionOrNull()!!)
            }
            
            // Combine both exports into a full backup
            val backupData = mapOf(
                "reminders" to remindersResult.getOrThrow(),
                "settings" to settingsResult.getOrThrow(),
                "version" to 1,
                "exportDate" to kotlinx.datetime.Clock.System.now().toString()
            )
            
            val json = kotlinx.serialization.json.Json { prettyPrint = true }
            val backupJson = json.encodeToString(
                kotlinx.serialization.serializer<Map<String, String>>(),
                backupData.mapValues { it.value.toString() }
            )
            
            Result.success(backupJson)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}