package com.dakar.thunder.feature.tasklist.presentation.list

import androidx.compose.runtime.Immutable
import com.dakar.thunder.feature.tasklist.domain.model.Task
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

sealed interface TaskListUiState {
    data object Loading : TaskListUiState

    data object Empty : TaskListUiState

    @Immutable
    data class Content(
        val tasks: ImmutableList<Task>,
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
        else -> TaskListUiState.Content(tasks = tasks.toImmutableList(), isRefreshing = isRefreshing, error = error)
    }
