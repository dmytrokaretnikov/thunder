package com.dakar.thunder.feature.tasklist.domain.repository

import com.dakar.thunder.feature.tasklist.domain.model.Priority
import com.dakar.thunder.feature.tasklist.domain.model.Task
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface TaskRepository {
    fun observeTasks(): Flow<List<Task>>

    suspend fun refresh(): Result<Unit>

    /** Blocking create (ADR-0002): no local row exists until the server confirms it. */
    suspend fun create(
        title: String,
        notes: String,
        priority: Priority,
        dueDate: LocalDate? = null,
    ): Result<Unit>

    /** Optimistic update (ADR-0002): applied to Room immediately, rolled back if the PUT fails. */
    suspend fun setDone(
        taskId: Long,
        done: Boolean,
    ): Result<Unit>

    /** Blocking edit, same model as create: Room is untouched until the PUT succeeds. */
    suspend fun update(
        taskId: Long,
        title: String,
        notes: String,
        priority: Priority,
        dueDate: LocalDate? = null,
    ): Result<Unit>

    /** Optimistic delete (ADR-0002): removed from Room immediately, restored if the DELETE fails. */
    suspend fun delete(taskId: Long): Result<Unit>
}
