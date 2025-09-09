package com.reminderapp.presentation.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.reminderapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagInput(
    tags: List<String>,
    onTagsChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
    maxTags: Int = 10
) {
    var newTagText by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current
    
    fun addTag() {
        val trimmedTag = newTagText.trim()
        if (trimmedTag.isNotEmpty() && 
            !tags.contains(trimmedTag) && 
            tags.size < maxTags &&
            trimmedTag.length <= 20
        ) {
            onTagsChange(tags + trimmedTag)
            newTagText = ""
        }
    }
    
    fun removeTag(tag: String) {
        onTagsChange(tags - tag)
    }
    
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.reminder_tags),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
        
        // Поле ввода нового тега
        OutlinedTextField(
            value = newTagText,
            onValueChange = { 
                if (it.length <= 20) {
                    newTagText = it
                }
            },
            label = { Text(stringResource(R.string.add_tag)) },
            placeholder = { Text(stringResource(R.string.tag_placeholder)) },
            trailingIcon = {
                IconButton(
                    onClick = { addTag() },
                    enabled = newTagText.trim().isNotEmpty() && 
                             !tags.contains(newTagText.trim()) && 
                             tags.size < maxTags
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.add_tag)
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    addTag()
                    keyboardController?.hide()
                }
            ),
            supportingText = {
                Text(
                    text = stringResource(
                        R.string.tags_count_info,
                        tags.size,
                        maxTags,
                        newTagText.length,
                        20
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (tags.size >= maxTags || newTagText.length >= 20) {
                        Color.Red
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        )
        
        // Отображение существующих тегов
        if (tags.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(tags) { tag ->
                    TagChip(
                        tag = tag,
                        onRemove = { removeTag(tag) }
                    )
                }
            }
        } else {
            // Показываем подсказку, если тегов нет
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            ) {
                Text(
                    text = stringResource(R.string.no_tags_hint),
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagChip(
    tag: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    InputChip(
        onClick = { },
        selected = false,
        label = {
            Text(
                text = tag,
                style = MaterialTheme.typography.bodySmall
            )
        },
        trailingIcon = {
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(18.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.remove_tag),
                    modifier = Modifier.size(14.dp)
                )
            }
        },
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = InputChipDefaults.inputChipColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            labelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            trailingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    )
}

@Composable
fun TagDisplay(
    tag: String,
    modifier: Modifier = Modifier
) {
    AssistChip(
        onClick = { },
        label = {
            Text(
                text = tag,
                style = MaterialTheme.typography.bodySmall
            )
        },
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            labelColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    )
}