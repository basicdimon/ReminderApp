package com.reminderapp.data.export

import com.reminderapp.domain.model.Reminder
import kotlinx.serialization.Serializable

@Serializable
data class ExportData(
    val version: Int,
    val exportDate: String,
    val reminders: List<Reminder>
)

@Serializable
data class ImportResult(
    val totalReminders: Int,
    val importedReminders: Int,
    val skippedReminders: Int
)

@Serializable
data class SettingsExportData(
    val version: Int,
    val exportDate: String,
    val settings: Map<String, @Serializable(with = AnySerializer::class) Any?>
)

@Serializable
data class BackupData(
    val version: Int,
    val exportDate: String,
    val reminders: List<Reminder>,
    val settings: Map<String, @Serializable(with = AnySerializer::class) Any?>
)