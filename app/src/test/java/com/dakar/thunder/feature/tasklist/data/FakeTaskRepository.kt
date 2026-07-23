package com.dakar.thunder.feature.tasklist.data

import com.dakar.thunder.feature.tasklist.domain.model.Task
import com.dakar.thunder.feature.tasklist.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** Test double: refresh() outcome and what it populates into the observed tasks are both controllable. */
class FakeTaskRepository(private val serverTasks: List<Task> = emptyList()) : TaskRepository {
    val tasks = MutableStateFlow<List<Task>>(emptyList())
    var nextRefreshResult: Result<Unit> = Result.success(Unit)
    var refreshCallCount = 0
        private set

    override fun observeTasks(): Flow<List<Task>> = tasks

    override suspend fun refresh(): Result<Unit> {
        refreshCallCount++
        val result = nextRefreshResult
        if (result.isSuccess) tasks.value = serverTasks
        return result
    }
}
