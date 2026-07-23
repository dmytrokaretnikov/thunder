package com.dakar.thunder.feature.tasklist.domain.repository

import com.dakar.thunder.feature.tasklist.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeTasks(): Flow<List<Task>>

    suspend fun refresh(): Result<Unit>
}
