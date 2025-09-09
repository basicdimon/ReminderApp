package com.reminderapp.presentation.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.reminderapp.R
import com.reminderapp.domain.model.RepeatType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepeatSelector(
    selectedRepeat: RepeatType,
    onRepeatChange: (RepeatType) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.repeat),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
        
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = getRepeatDisplayName(selectedRepeat),
                onValueChange = { },
                readOnly = true,
                label = { Text(stringResource(R.string.reminder_repeat)) },
                trailingIcon = {
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Repeat,
                        contentDescription = null,
                        tint = if (selectedRepeat != RepeatType.NONE) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                RepeatType.entries.forEach { repeatType ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    text = getRepeatDisplayName(repeatType),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (repeatType == selectedRepeat) FontWeight.Bold else FontWeight.Normal
                                )
                                if (repeatType != RepeatType.NONE) {
                                    Text(
                                        text = getRepeatDescription(repeatType),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        onClick = {
                            onRepeatChange(repeatType)
                            expanded = false
                        },
                        modifier = Modifier.selectable(
                            selected = repeatType == selectedRepeat,
                            onClick = {
                                onRepeatChange(repeatType)
                                expanded = false
                            }
                        )
                    )
                }
            }
        }
        
        // Показываем дополнительную информацию для выбранного типа повторения
        if (selectedRepeat != RepeatType.NONE) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Repeat,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = getRepeatAdditionalInfo(selectedRepeat),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun getRepeatDisplayName(repeatType: RepeatType): String {
    return when (repeatType) {
        RepeatType.NONE -> stringResource(R.string.repeat_none)
        RepeatType.DAILY -> stringResource(R.string.repeat_daily)
        RepeatType.WEEKLY -> stringResource(R.string.repeat_weekly)
        RepeatType.MONTHLY -> stringResource(R.string.repeat_monthly)
        RepeatType.YEARLY -> stringResource(R.string.repeat_yearly)
        RepeatType.WEEKDAYS -> stringResource(R.string.repeat_weekdays)
        RepeatType.CUSTOM -> stringResource(R.string.repeat_custom)
    }
}

@Composable
fun getRepeatDescription(repeatType: RepeatType): String {
    return when (repeatType) {
        RepeatType.NONE -> ""
        RepeatType.DAILY -> stringResource(R.string.repeat_daily_description)
        RepeatType.WEEKLY -> stringResource(R.string.repeat_weekly_description)
        RepeatType.MONTHLY -> stringResource(R.string.repeat_monthly_description)
        RepeatType.YEARLY -> "Repeats every year"
        RepeatType.WEEKDAYS -> "Repeats on weekdays"
        RepeatType.CUSTOM -> "Custom repeat pattern"
    }
}

@Composable
fun getRepeatAdditionalInfo(repeatType: RepeatType): String {
    return when (repeatType) {
        RepeatType.NONE -> ""
        RepeatType.DAILY -> stringResource(R.string.repeat_daily_info)
        RepeatType.WEEKLY -> stringResource(R.string.repeat_weekly_info)
        RepeatType.MONTHLY -> stringResource(R.string.repeat_monthly_info)
        RepeatType.YEARLY -> "Annual reminder"
        RepeatType.WEEKDAYS -> "Monday to Friday"
        RepeatType.CUSTOM -> "User-defined schedule"
    }
}