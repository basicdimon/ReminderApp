package com.reminderapp.presentation.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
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
import com.reminderapp.domain.model.Reminder
import com.reminderapp.presentation.ui.component.ReminderCard
import com.reminderapp.presentation.ui.component.SearchBar
import com.reminderapp.presentation.viewmodel.ReminderViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToCreateReminder: () -> Unit,
    onNavigateToReminderDetail: (Long) -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: ReminderViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    
    var searchQuery by remember { mutableStateOf("") }
    var showSearchBar by remember { mutableStateOf(false) }
    
    // Обработка ошибок и успешных сообщений
    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            // Показать снэкбар с ошибкой
        }
    }
    
    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            // Показать снэкбар с успешным сообщением
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(
                        onClick = { showSearchBar = !showSearchBar }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(R.string.search)
                        )
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreateReminder,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.create_reminder)
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Поисковая строка
            if (showSearchBar) {
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { query ->
                        searchQuery = query
                        if (query.isNotBlank()) {
                            viewModel.searchReminders(query)
                        } else {
                            viewModel.loadReminders()
                        }
                    },
                    onSearch = { viewModel.searchReminders(searchQuery) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            
            // Фильтры быстрого доступа
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        onClick = { viewModel.loadReminders() },
                        label = { Text(stringResource(R.string.all)) },
                        selected = false
                    )
                }
                item {
                    FilterChip(
                        onClick = { viewModel.loadTodayReminders() },
                        label = { Text(stringResource(R.string.today)) },
                        selected = false
                    )
                }
                item {
                    FilterChip(
                        onClick = { viewModel.loadIncompleteReminders() },
                        label = { Text(stringResource(R.string.incomplete)) },
                        selected = false
                    )
                }
                item {
                    FilterChip(
                        onClick = { viewModel.getOverdueReminders() },
                        label = { Text(stringResource(R.string.overdue)) },
                        selected = false
                    )
                }
            }
            
            // Содержимое экрана
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                when {
                    uiState.isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    
                    reminders.isEmpty() -> {
                        EmptyState(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    
                    else -> {
                        ReminderList(
                            reminders = reminders,
                            onReminderClick = onNavigateToReminderDetail,
                            onCompleteReminder = viewModel::completeReminder,
                            onSnoozeReminder = { id -> viewModel.snoozeReminder(id, 10) },
                            onDeleteReminder = viewModel::deleteReminder,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReminderList(
    reminders: List<Reminder>,
    onReminderClick: (Long) -> Unit,
    onCompleteReminder: (Long) -> Unit,
    onSnoozeReminder: (Long) -> Unit,
    onDeleteReminder: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(
            items = reminders,
            key = { it.id }
        ) { reminder ->
            ReminderCard(
                reminder = reminder,
                onClick = { onReminderClick(reminder.id) },
                onComplete = { onCompleteReminder(reminder.id) },
                onSnooze = { onSnoozeReminder(reminder.id) },
                onDelete = { onDeleteReminder(reminder.id) }
            )
        }
    }
}

@Composable
fun EmptyState(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.no_reminders),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.create_first_reminder),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}