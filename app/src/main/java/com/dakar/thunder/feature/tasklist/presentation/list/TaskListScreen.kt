package com.dakar.thunder.feature.tasklist.presentation.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dakar.thunder.core.ui.ThunderTopAppBar
import com.dakar.thunder.feature.tasklist.domain.model.Priority
import com.dakar.thunder.feature.tasklist.domain.model.Task
import com.dakar.thunder.feature.tasklist.presentation.dialog.TaskFormDialog
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    modifier: Modifier = Modifier,
    viewModel: TaskListViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val addTaskState by viewModel.addTaskState.collectAsStateWithLifecycle()
    val editTaskState by viewModel.editTaskState.collectAsStateWithLifecycle()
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

    Scaffold(
        modifier = modifier,
        topBar = { ThunderTopAppBar() },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = viewModel::openAddTaskDialog) {
                Icon(Icons.Default.Add, contentDescription = "Add task")
            }
        },
    ) { innerPadding ->
        when (val state = uiState) {
            is TaskListUiState.Loading -> LoadingState(modifier = Modifier.padding(innerPadding))
            is TaskListUiState.Empty -> EmptyState(modifier = Modifier.padding(innerPadding))
            is TaskListUiState.Error -> ErrorState(
                message = state.message,
                onRetry = viewModel::refresh,
                modifier = Modifier.padding(innerPadding),
            )
            is TaskListUiState.Content -> TaskListContent(
                state = state,
                listState = listState,
                onDoneChange = viewModel::setTaskDone,
                onTaskClick = viewModel::openEditTaskDialog,
                modifier = Modifier.padding(innerPadding),
            )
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
            isSaving = editTaskState.isSaving,
            errorMessage = editTaskState.error,
            onDismiss = viewModel::dismissEditTaskDialog,
            onSave = viewModel::updateTask,
        )
    }
}

@Composable
private fun TaskListContent(
    state: TaskListUiState.Content,
    listState: LazyListState,
    onDoneChange: (taskId: Long, done: Boolean) -> Unit,
    onTaskClick: (Task) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(state = listState, modifier = modifier) {
        itemsIndexed(state.tasks, key = { _, task -> task.id }) { _, task ->
            TaskRow(
                task = task,
                onDoneChange = { done -> onDoneChange(task.id, done) },
                onClick = { onTaskClick(task) },
            )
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
