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

/**
 * Applied on top of the already-resolved [state] (Loading/Error/Empty untouched) — a search query
 * only ever narrows a [TaskListUiState.Content], and narrowing it to zero matches reuses the
 * existing Empty state rather than a separate "no results" state.
 */
fun applySearch(
    state: TaskListUiState,
    query: String,
): TaskListUiState {
    val trimmed = query.trim()
    if (state !is TaskListUiState.Content || trimmed.isEmpty()) return state
    val filtered = state.tasks.filter { it.title.contains(trimmed, ignoreCase = true) }
    return if (filtered.isEmpty()) {
        TaskListUiState.Empty
    } else {
        state.copy(tasks = filtered.toImmutableList())
    }
}
