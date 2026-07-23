package com.dakar.thunder.feature.tasklist.presentation.list

import com.dakar.thunder.core.mvi.UiIntent
import com.dakar.thunder.feature.tasklist.domain.model.Priority
import com.dakar.thunder.feature.tasklist.domain.model.Task
import java.time.LocalDate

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
