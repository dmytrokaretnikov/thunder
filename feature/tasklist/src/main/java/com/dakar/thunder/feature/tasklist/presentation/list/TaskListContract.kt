package com.dakar.thunder.feature.tasklist.presentation.list

import androidx.compose.runtime.Immutable
import com.dakar.thunder.core.domain.model.Priority
import com.dakar.thunder.core.domain.model.Task
import com.dakar.thunder.core.mvi.UiEffect
import com.dakar.thunder.core.mvi.UiIntent
import com.dakar.thunder.core.mvi.UiState
import java.time.LocalDate

// ── Sort ──────────────────────────────────────────────────────────────────────

enum class SortMode { CREATION, PRIORITY, COMPLETION }

// ── Dialog sub-states ─────────────────────────────────────────────────────────

@Immutable
data class AddTaskUiState(
    val isOpen: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
)

@Immutable
data class EditTaskUiState(
    val task: Task? = null,
    val isSaving: Boolean = false,
    val error: String? = null,
)

// ── Screen state ──────────────────────────────────────────────────────────────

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

// ── Intents ───────────────────────────────────────────────────────────────────

/** All user actions that can be sent to [TaskListViewModel]. */
sealed interface TaskListIntent : UiIntent {
    data object OpenSearch : TaskListIntent

    data object CloseSearch : TaskListIntent

    data class UpdateSearchQuery(
        val query: String,
    ) : TaskListIntent

    data class SetSortMode(
        val mode: SortMode,
    ) : TaskListIntent

    data object Refresh : TaskListIntent

    data object OpenAddTaskDialog : TaskListIntent

    data object DismissAddTaskDialog : TaskListIntent

    data class CreateTask(
        val title: String,
        val notes: String,
        val priority: Priority,
        val dueDate: LocalDate? = null,
    ) : TaskListIntent

    data class SetTaskDone(
        val taskId: Long,
        val done: Boolean,
    ) : TaskListIntent

    data class OpenEditTaskDialog(
        val task: Task,
    ) : TaskListIntent

    data object DismissEditTaskDialog : TaskListIntent

    data class UpdateTask(
        val title: String,
        val notes: String,
        val priority: Priority,
        val dueDate: LocalDate? = null,
    ) : TaskListIntent

    data class RequestDelete(
        val taskId: Long,
    ) : TaskListIntent

    data class UndoDelete(
        val taskId: Long,
    ) : TaskListIntent

    data class ConfirmDelete(
        val taskId: Long,
    ) : TaskListIntent
}

// ── Effects ───────────────────────────────────────────────────────────────────

/** One-shot side effects emitted by [TaskListViewModel]. */
sealed interface TaskListEffect : UiEffect {
    /** Ask the UI to show a delete-undo Snackbar for the given task. */
    data class ShowDeleteSnackbar(
        val taskId: Long,
    ) : TaskListEffect
}
