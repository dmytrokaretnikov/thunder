package com.dakar.thunder.feature.tasklist.presentation.list

import androidx.compose.runtime.Immutable
import com.dakar.thunder.core.mvi.UiState

/**
 * Consolidated UI state for the task-list screen.
 *
 * All screen-level state lives here so the UI has a single source of truth.
 * Derives from [UiState] to participate in the MVI contract.
 */
@Immutable
data class TaskListState(
    val uiState: TaskListUiState = TaskListUiState.Loading,
    val isSearchActive: Boolean = false,
    val searchQuery: String = "",
    val sortMode: SortMode = SortMode.CREATION,
    val pendingDeleteIds: Set<Long> = emptySet(),
    val addTaskState: AddTaskUiState = AddTaskUiState(),
    val editTaskState: EditTaskUiState = EditTaskUiState(),
    val actionError: String? = null,
) : UiState
