package com.dakar.thunder.feature.tasklist.presentation.list

import com.dakar.thunder.core.mvi.UiEffect

/** One-shot side effects emitted by [TaskListViewModel]. */
sealed interface TaskListEffect : UiEffect {
    /** Ask the UI to show a delete-undo Snackbar for the given task. */
    data class ShowDeleteSnackbar(
        val taskId: Long,
    ) : TaskListEffect
}
