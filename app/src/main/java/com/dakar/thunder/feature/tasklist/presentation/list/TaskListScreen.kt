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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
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
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val addTaskState by viewModel.addTaskState.collectAsStateWithLifecycle()
    val editTaskState by viewModel.editTaskState.collectAsStateWithLifecycle()
    val themeMode by themeViewModel.themeMode.collectAsStateWithLifecycle()
    var isSettingsOpen by remember { mutableStateOf(false) }
    val isSearchActive by viewModel.isSearchActive.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val sortMode by viewModel.sortMode.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Reached the bottom of a genuinely scrollable list (not just "everything fits on screen"),
    // keyed so the effect only fires on the false->true edge, never repeatedly while parked there.
    val isAtBottom by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            totalItems > 0 &&
                layoutInfo.visibleItemsInfo.size < totalItems &&
                lastVisible >= totalItems - 1
        }
    }
    LaunchedEffect(isAtBottom) {
        if (isAtBottom) viewModel.refresh()
    }

    val backgroundError = (uiState as? TaskListUiState.Content)?.error
    LaunchedEffect(backgroundError) {
        backgroundError?.let { snackbarHostState.showSnackbar(it) }
    }

    val actionError by viewModel.actionError.collectAsStateWithLifecycle()
    LaunchedEffect(actionError) {
        actionError?.let { snackbarHostState.showSnackbar(it) }
    }

    LaunchedEffect(Unit) {
        viewModel.deleteRequests.collect { taskId ->
            val result =
                snackbarHostState.showSnackbar(
                    message = "Task deleted",
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short,
                )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoDelete(taskId)
            } else {
                viewModel.confirmDelete(taskId)
            }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            ThunderTopAppBar(
                isSearchActive = isSearchActive,
                searchQuery = searchQuery,
                onSearchQueryChange = viewModel::updateSearchQuery,
                onOpenSearch = viewModel::openSearch,
                onCloseSearch = viewModel::closeSearch,
                navigationIcon = {
                    IconButton(onClick = { isSettingsOpen = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                actions = {
                    SortMenuButton(selected = sortMode, onSelect = viewModel::setSortMode)
                },
            )
        },
        snackbarHost = {
            // Renders directly rather than via SnackbarHost's default (AnimatedVisibility-wrapped)
            // implementation: on the test device/emulator used during development, that wrapper
            // never became visible even though showSnackbar() resolved with the correct timing.
            // Revisit if this turns out to be emulator-specific rather than a real device issue.
            val data = snackbarHostState.currentSnackbarData
            if (data != null) {
                Snackbar(snackbarData = data, modifier = Modifier.padding(16.dp))
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = viewModel::openAddTaskDialog) {
                Icon(Icons.Default.Add, contentDescription = "Add task")
            }
        },
    ) { innerPadding ->
        when (val state = uiState) {
            is TaskListUiState.Loading -> LoadingState(modifier = Modifier.padding(innerPadding))
            is TaskListUiState.Empty -> EmptyState(modifier = Modifier.padding(innerPadding))
            is TaskListUiState.Error ->
                ErrorState(
                    message = state.message,
                    onRetry = viewModel::refresh,
                    modifier = Modifier.padding(innerPadding),
                )
            is TaskListUiState.Content -> {
                val pendingDeleteIds by viewModel.pendingDeleteIds.collectAsStateWithLifecycle()
                TaskListContent(
                    state = state,
                    listState = listState,
                    pendingDeleteIds = pendingDeleteIds,
                    onDoneChange = viewModel::setTaskDone,
                    onTaskClick = viewModel::openEditTaskDialog,
                    onSwipeToDelete = viewModel::requestDelete,
                    modifier = Modifier.padding(innerPadding),
                )
            }
        }
    }

    if (addTaskState.isOpen) {
        TaskFormDialog(
            dialogTitle = "Add task",
            initialTitle = "",
            initialNotes = "",
            initialPriority = Priority.MEDIUM,
            isSaving = addTaskState.isSaving,
            errorMessage = addTaskState.error,
            onDismiss = viewModel::dismissAddTaskDialog,
            onSave = viewModel::createTask,
        )
    }

    val editingTask = editTaskState.task
    if (editingTask != null) {
        TaskFormDialog(
            dialogTitle = "Edit task",
            initialTitle = editingTask.title,
            initialNotes = editingTask.notes,
            initialPriority = editingTask.priority,
            initialDueDate = editingTask.dueDate,
            isSaving = editTaskState.isSaving,
            errorMessage = editTaskState.error,
            onDismiss = viewModel::dismissEditTaskDialog,
            onSave = viewModel::updateTask,
        )
    }

    if (isSettingsOpen) {
        SettingsDialog(
            selectedThemeMode = themeMode,
            onSelectThemeMode = themeViewModel::setThemeMode,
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
        if (state.isRefreshing) {
            item {
                Box(
                    modifier = Modifier.padding(16.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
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
