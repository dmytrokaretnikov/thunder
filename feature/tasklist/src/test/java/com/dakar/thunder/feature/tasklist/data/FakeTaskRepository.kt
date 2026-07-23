package com.dakar.thunder.feature.tasklist.data

import com.dakar.thunder.feature.tasklist.domain.model.Priority
import com.dakar.thunder.feature.tasklist.domain.model.Task
import com.dakar.thunder.feature.tasklist.domain.repository.TaskRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.LocalDate

/** Test double: refresh()/create() outcomes and what they populate into the observed tasks are both controllable. */
class FakeTaskRepository(
    private val serverTasks: List<Task> = emptyList(),
) : TaskRepository {
    val tasks = MutableStateFlow<List<Task>>(emptyList())
    var nextRefreshResult: Result<Unit> = Result.success(Unit)
    var nextCreateResult: Result<Unit> = Result.success(Unit)

    /** When set, create() suspends here until the test completes it — lets tests observe the in-flight state. */
    var createGate: CompletableDeferred<Unit>? = null
    var nextSetDoneResult: Result<Unit> = Result.success(Unit)
    var nextUpdateResult: Result<Unit> = Result.success(Unit)

    /** When set, update() suspends here until the test completes it. */
    var updateGate: CompletableDeferred<Unit>? = null
    var refreshCallCount = 0
        private set
    var createCallCount = 0
        private set
    var setDoneCallCount = 0
        private set
    var updateCallCount = 0
        private set
    var deleteCallCount = 0
        private set
    var nextDeleteResult: Result<Unit> = Result.success(Unit)
    private var nextId = 1000L

    override fun observeTasks(): Flow<List<Task>> = tasks

    override suspend fun refresh(): Result<Unit> {
        refreshCallCount++
        val result = nextRefreshResult
        if (result.isSuccess) tasks.value = serverTasks
        return result
    }

    override suspend fun create(
        title: String,
        notes: String,
        priority: Priority,
        dueDate: LocalDate?,
    ): Result<Unit> {
        createCallCount++
        createGate?.await()
        val result = nextCreateResult
        if (result.isSuccess) {
            tasks.value = tasks.value + Task(nextId++, title, notes, priority, done = false, createdAt = 0, dueDate = dueDate)
        }
        return result
    }

    override suspend fun setDone(
        taskId: Long,
        done: Boolean,
    ): Result<Unit> {
        setDoneCallCount++
        val result = nextSetDoneResult
        if (result.isSuccess) {
            tasks.value = tasks.value.map { if (it.id == taskId) it.copy(done = done) else it }
        }
        return result
    }

    override suspend fun update(
        taskId: Long,
        title: String,
        notes: String,
        priority: Priority,
        dueDate: LocalDate?,
    ): Result<Unit> {
        updateCallCount++
        updateGate?.await()
        val result = nextUpdateResult
        if (result.isSuccess) {
            tasks.value =
                tasks.value.map {
                    if (it.id == taskId) it.copy(title = title, notes = notes, priority = priority, dueDate = dueDate) else it
                }
        }
        return result
    }

    override suspend fun delete(taskId: Long): Result<Unit> {
        deleteCallCount++
        val result = nextDeleteResult
        if (result.isSuccess) {
            tasks.value = tasks.value.filterNot { it.id == taskId }
        }
        return result
    }
}
