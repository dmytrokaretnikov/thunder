package com.dakar.thunder.feature.tasklist.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dakar.thunder.core.theme.AppThemeViewModel
import com.dakar.thunder.core.theme.ThemeIntent
import com.dakar.thunder.core.ui.SettingsDialog
import com.dakar.thunder.core.ui.ThunderTopAppBar
import com.dakar.thunder.feature.tasklist.domain.model.Priority
import com.dakar.thunder.feature.tasklist.domain.model.Task
import com.dakar.thunder.feature.tasklist.presentation.dialog.TaskFormDialog
import com.dakar.thunder.ui.theme.LocalIsDarkTheme
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    modifier: Modifier = Modifier,
    viewModel: TaskListViewModel = koinViewModel(),
    themeViewModel: AppThemeViewModel = koinViewModel(),
) {
    val screenState by viewModel.state.collectAsStateWithLifecycle()
    val themeState by themeViewModel.state.collectAsStateWithLifecycle()
    var isSettingsOpen by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Background-refresh error inline with content
    val backgroundError = (screenState.uiState as? TaskListUiState.Content)?.error
    LaunchedEffect(backgroundError) {
        backgroundError?.let { snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short) }
    }

    // Action errors (setDone / delete failures)
    LaunchedEffect(screenState.actionError) {
        screenState.actionError?.let { snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short) }
    }

    // One-shot effects (delete-undo Snackbar)
    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is TaskListEffect.ShowDeleteSnackbar -> {
                    val result =
                        snackbarHostState.showSnackbar(
                            message = "Task deleted",
                            actionLabel = "Undo",
                            duration = SnackbarDuration.Short,
                        )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.onIntent(TaskListIntent.UndoDelete(effect.taskId))
                    } else {
                        viewModel.onIntent(TaskListIntent.ConfirmDelete(effect.taskId))
                    }
                }
            }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            ThunderTopAppBar(
                isSearchActive = screenState.isSearchActive,
                searchQuery = screenState.searchQuery,
                onSearchQueryChange = { viewModel.onIntent(TaskListIntent.UpdateSearchQuery(it)) },
                onOpenSearch = { viewModel.onIntent(TaskListIntent.OpenSearch) },
                onCloseSearch = { viewModel.onIntent(TaskListIntent.CloseSearch) },
                navigationIcon = {
                    IconButton(onClick = { isSettingsOpen = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                actions = {
                    SortMenuButton(
                        selected = screenState.sortMode,
                        onSelect = { viewModel.onIntent(TaskListIntent.SetSortMode(it)) },
                    )
                },
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.onIntent(TaskListIntent.OpenAddTaskDialog) }) {
                Icon(Icons.Default.Add, contentDescription = "Add task")
            }
        },
    ) { innerPadding ->
        when (val state = screenState.uiState) {
            is TaskListUiState.Loading -> LoadingState(modifier = Modifier.padding(innerPadding))
            is TaskListUiState.Empty -> EmptyState(modifier = Modifier.padding(innerPadding))
            is TaskListUiState.Error ->
                ErrorState(
                    message = state.message,
                    onRetry = { viewModel.onIntent(TaskListIntent.Refresh) },
                    modifier = Modifier.padding(innerPadding),
                )
            is TaskListUiState.Content -> {
                PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = { viewModel.onIntent(TaskListIntent.Refresh) },
                    modifier = Modifier.padding(innerPadding),
                ) {
                    TaskListContent(
                        state = state,
                        listState = listState,
                        pendingDeleteIds = screenState.pendingDeleteIds,
                        onDoneChange = { taskId, done ->
                            viewModel.onIntent(TaskListIntent.SetTaskDone(taskId, done))
                        },
                        onTaskClick = { viewModel.onIntent(TaskListIntent.OpenEditTaskDialog(it)) },
                        onSwipeToDelete = { viewModel.onIntent(TaskListIntent.RequestDelete(it)) },
                    )
                }
            }
        }
    }

    if (screenState.addTaskState.isOpen) {
        TaskFormDialog(
            dialogTitle = "Add task",
            initialTitle = "",
            initialNotes = "",
            initialPriority = Priority.MEDIUM,
            isSaving = screenState.addTaskState.isSaving,
            errorMessage = screenState.addTaskState.error,
            onDismiss = { viewModel.onIntent(TaskListIntent.DismissAddTaskDialog) },
            onSave = { title, notes, priority, dueDate ->
                viewModel.onIntent(TaskListIntent.CreateTask(title, notes, priority, dueDate))
            },
        )
    }

    val editingTask = screenState.editTaskState.task
    if (editingTask != null) {
        TaskFormDialog(
            dialogTitle = "Edit task",
            initialTitle = editingTask.title,
            initialNotes = editingTask.notes,
            initialPriority = editingTask.priority,
            initialDueDate = editingTask.dueDate,
            isSaving = screenState.editTaskState.isSaving,
            errorMessage = screenState.editTaskState.error,
            onDismiss = { viewModel.onIntent(TaskListIntent.DismissEditTaskDialog) },
            onSave = { title, notes, priority, dueDate ->
                viewModel.onIntent(TaskListIntent.UpdateTask(title, notes, priority, dueDate))
            },
        )
    }

    if (isSettingsOpen) {
        SettingsDialog(
            selectedThemeMode = themeState.themeMode,
            onSelectThemeMode = { themeViewModel.onIntent(ThemeIntent.SetThemeMode(it)) },
            onDismiss = { isSettingsOpen = false },
        )
    }
}

@Composable
private fun TaskListContent(
    state: TaskListUiState.Content,
    listState: LazyListState,
    pendingDeleteIds: Set<Long>,
    onDoneChange: (taskId: Long, done: Boolean) -> Unit,
    onTaskClick: (Task) -> Unit,
    onSwipeToDelete: (taskId: Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(state = listState, modifier = modifier) {
        itemsIndexed(state.tasks, key = { _, task -> task.id }) { index, task ->
            // Rows stay mounted continuously (never added/removed from the list) rather than
            // being filtered out of `state.tasks`. Removing an item outright caused its
            // SwipeToDismissBoxState to be retained (via LazyColumn's slot reuse) and shown
            // stuck in its swiped-away position when the item reappeared after Undo, on the
            // test device/emulator used during development.
            if (task.id !in pendingDeleteIds) {
                SwipeableTaskRow(
                    task = task,
                    onDoneChange = { done -> onDoneChange(task.id, done) },
                    onClick = { onTaskClick(task) },
                    onSwipeToDelete = { onSwipeToDelete(task.id) },
                )
                if (index != state.tasks.lastIndex) {
                    HorizontalDivider()
                }
            }
        }
    }
}

private fun SortMode.label(): String =
    when (this) {
        SortMode.CREATION -> "Creation date"
        SortMode.PRIORITY -> "Priority"
        SortMode.COMPLETION -> "Completion status"
    }

@Composable
private fun SortMenuButton(
    selected: SortMode,
    onSelect: (SortMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Sort tasks")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            SortMode.entries.forEach { mode ->
                DropdownMenuItem(
                    text = { Text(mode.label()) },
                    trailingIcon = { if (mode == selected) Icon(Icons.Default.Check, contentDescription = null) },
                    onClick = {
                        onSelect(mode)
                        expanded = false
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableTaskRow(
    task: Task,
    onDoneChange: (Boolean) -> Unit,
    onClick: () -> Unit,
    onSwipeToDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dismissState =
        rememberSwipeToDismissBoxState(
            confirmValueChange = { value ->
                if (value == SwipeToDismissBoxValue.StartToEnd || value == SwipeToDismissBoxValue.EndToStart) {
                    onSwipeToDelete()
                }
                true
            },
        )
    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        backgroundContent = {
            val isDark = LocalIsDarkTheme.current
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(Priority.HIGH.color())
                        .padding(horizontal = 24.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete task",
                    tint = if (isDark) Color.Black else Color.White,
                )
            }
        },
    ) {
        TaskRow(task = task, onDoneChange = onDoneChange, onClick = onClick)
    }
}
