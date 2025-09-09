package com.reminderapp.presentation.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.reminderapp.R
import com.reminderapp.domain.model.Priority

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrioritySelector(
    selectedPriority: Priority,
    onPriorityChange: (Priority) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.priority),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
        
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = getPriorityDisplayName(selectedPriority),
                onValueChange = { },
                readOnly = true,
                label = { Text(stringResource(R.string.reminder_priority)) },
                trailingIcon = {
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null
                    )
                },
                leadingIcon = {
                    PriorityIndicator(
                        priority = selectedPriority,
                        size = 16.dp
                    )
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = getPriorityColor(selectedPriority),
                    focusedLabelColor = getPriorityColor(selectedPriority)
                )
            )
            
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                Priority.entries.forEach { priority ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PriorityIndicator(
                                    priority = priority,
                                    size = 16.dp
                                )
                                Column {
                                    Text(
                                        text = getPriorityDisplayName(priority),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (priority == selectedPriority) FontWeight.Bold else FontWeight.Normal
                                    )
                                    Text(
                                        text = getPriorityDescription(priority),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        onClick = {
                            onPriorityChange(priority)
                            expanded = false
                        },
                        modifier = Modifier.selectable(
                            selected = priority == selectedPriority,
                            onClick = {
                                onPriorityChange(priority)
                                expanded = false
                            }
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun PriorityIndicator(
    priority: Priority,
    size: androidx.compose.ui.unit.Dp = 12.dp,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(size / 2),
        colors = CardDefaults.cardColors(
            containerColor = getPriorityColor(priority)
        )
    ) {}
}

@Composable
fun getPriorityColor(priority: Priority): Color {
    return when (priority) {
        Priority.LOW -> MaterialTheme.colorScheme.tertiary
        Priority.MEDIUM -> MaterialTheme.colorScheme.primary
        Priority.HIGH -> MaterialTheme.colorScheme.error
        Priority.CRITICAL -> MaterialTheme.colorScheme.error
    }
}

@Composable
fun getPriorityDisplayName(priority: Priority): String {
    return when (priority) {
        Priority.LOW -> stringResource(R.string.priority_low)
        Priority.MEDIUM -> stringResource(R.string.priority_medium)
        Priority.HIGH -> stringResource(R.string.priority_high)
        Priority.CRITICAL -> stringResource(R.string.priority_critical)
    }
}

@Composable
fun getPriorityDescription(priority: Priority): String {
    return when (priority) {
        Priority.LOW -> stringResource(R.string.priority_low_description)
        Priority.MEDIUM -> stringResource(R.string.priority_medium_description)
        Priority.HIGH -> stringResource(R.string.priority_high_description)
        Priority.CRITICAL -> "Critical priority task"
    }
}