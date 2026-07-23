package com.dakar.thunder.core.domain.usecase

import com.dakar.thunder.core.domain.model.Priority
import com.dakar.thunder.core.domain.model.Task
import com.dakar.thunder.core.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

// ── Individual use cases ──────────────────────────────────────────────────────

/** Returns a live [Flow] of all tasks from the local cache. */
class ObserveTasksUseCase(
    private val repository: TaskRepository,
) {
    operator fun invoke(): Flow<List<Task>> = repository.observeTasks()
}

/** Triggers a network sync and returns [Result.success] or a wrapped failure. */
class RefreshTasksUseCase(
    private val repository: TaskRepository,
) {
    suspend operator fun invoke(): Result<Unit> = repository.refresh()
}

/** Creates a new task on the server and inserts it locally on success. */
class CreateTaskUseCase(
    private val repository: TaskRepository,
) {
    suspend operator fun invoke(
        title: String,
        notes: String,
        priority: Priority,
        dueDate: LocalDate? = null,
    ): Result<Unit> = repository.create(title, notes, priority, dueDate)
}

/** Optimistically marks / un-marks a task as done and rolls back on failure. */
class SetTaskDoneUseCase(
    private val repository: TaskRepository,
) {
    suspend operator fun invoke(
        taskId: Long,
        done: Boolean,
    ): Result<Unit> = repository.setDone(taskId, done)
}

/** Updates a task on the server and applies the change locally on success. */
class UpdateTaskUseCase(
    private val repository: TaskRepository,
) {
    suspend operator fun invoke(
        taskId: Long,
        title: String,
        notes: String,
        priority: Priority,
        dueDate: LocalDate? = null,
    ): Result<Unit> = repository.update(taskId, title, notes, priority, dueDate)
}

/** Optimistically deletes a task locally and confirms / restores on server response. */
class DeleteTaskUseCase(
    private val repository: TaskRepository,
) {
    suspend operator fun invoke(taskId: Long): Result<Unit> = repository.delete(taskId)
}

// ── Grouped wrapper ───────────────────────────────────────────────────────────

/**
 * Bundles all task-related use cases into a single injectable unit.
 *
 * Keeps the [com.dakar.thunder.feature.tasklist.presentation.list.TaskListViewModel]
 * constructor concise while preserving individual use-case boundaries.
 */
data class TaskUseCases(
    val observeTasks: ObserveTasksUseCase,
    val refresh: RefreshTasksUseCase,
    val createTask: CreateTaskUseCase,
    val setDone: SetTaskDoneUseCase,
    val updateTask: UpdateTaskUseCase,
    val deleteTask: DeleteTaskUseCase,
)
