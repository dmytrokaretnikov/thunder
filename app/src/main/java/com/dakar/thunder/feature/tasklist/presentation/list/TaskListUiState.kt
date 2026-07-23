package com.dakar.thunder.feature.tasklist.presentation.list

import com.dakar.thunder.feature.tasklist.domain.model.Task

sealed interface TaskListUiState {
    data object Loading : TaskListUiState

    data object Empty : TaskListUiState

    data class Content(
        val tasks: List<Task>,
        val isRefreshing: Boolean,
        val error: String? = null,
    ) : TaskListUiState

    data class Error(
        val message: String,
    ) : TaskListUiState
}

/**
 * Pure state-reduction: cached tasks always win over a background-refresh failure
 * (stale-while-error). Full-screen error only fires when there's no cache to fall back on.
 */
fun taskListUiState(
    tasks: List<Task>,
    isRefreshing: Boolean,
    error: String?,
    hasSuccessfulFetch: Boolean,
): TaskListUiState =
    when {
        tasks.isEmpty() && error != null -> TaskListUiState.Error(error)
        !hasSuccessfulFetch && isRefreshing -> TaskListUiState.Loading
        tasks.isEmpty() -> TaskListUiState.Empty
        else -> TaskListUiState.Content(tasks = tasks, isRefreshing = isRefreshing, error = error)
    }
