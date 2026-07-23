package com.dakar.thunder.feature.tasklist.data.local

import com.dakar.thunder.feature.tasklist.data.local.TaskDao
import com.dakar.thunder.feature.tasklist.data.local.TaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory test double: exercises TaskDao's default replaceAll() transaction, no real Room. */
class FakeTaskDao : TaskDao {
    private val state = MutableStateFlow<List<TaskEntity>>(emptyList())

    override fun observeTasks(): Flow<List<TaskEntity>> = state.map { entities -> entities.sortedBy(TaskEntity::createdAt) }

    override suspend fun getById(id: Long): TaskEntity? = state.value.find { it.id == id }

    override suspend fun insertAll(tasks: List<TaskEntity>) {
        val byId = state.value.associateBy(TaskEntity::id).toMutableMap()
        tasks.forEach { byId[it.id] = it }
        state.value = byId.values.toList()
    }

    override suspend fun clearAll() {
        state.value = emptyList()
    }

    override suspend fun deleteById(id: Long) {
        state.value = state.value.filterNot { it.id == id }
    }

    override suspend fun count(): Int = state.value.size
}
