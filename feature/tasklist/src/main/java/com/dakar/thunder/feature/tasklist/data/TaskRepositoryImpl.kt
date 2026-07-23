package com.dakar.thunder.feature.tasklist.data

import com.dakar.thunder.core.domain.model.Priority
import com.dakar.thunder.core.domain.model.Task
import com.dakar.thunder.core.domain.repository.TaskRepository
import com.dakar.thunder.core.token.UserTokenRepository
import com.dakar.thunder.feature.tasklist.data.local.TaskDao
import com.dakar.thunder.feature.tasklist.data.local.toDomain
import com.dakar.thunder.feature.tasklist.data.remote.CreateTaskRequest
import com.dakar.thunder.feature.tasklist.data.remote.TaskApiService
import com.dakar.thunder.feature.tasklist.data.remote.toDto
import com.dakar.thunder.feature.tasklist.data.remote.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class TaskRepositoryImpl(
    private val api: TaskApiService,
    private val dao: TaskDao,
    private val tokenRepository: UserTokenRepository,
) : TaskRepository {
    override fun observeTasks(): Flow<List<Task>> = dao.observeTasks().map { entities -> entities.map { it.toDomain() } }

    override suspend fun refresh(): Result<Unit> =
        runCatching {
            // If the database already has tasks, use them as-is — the seeded server tasks are
            // only fetched on a cold start (empty database) to populate the initial data.
            if (dao.count() > 0) return@runCatching
            val token = tokenRepository.getToken()
            val dtos = api.getTasks(token)
            dao.replaceAll(dtos.map { it.toEntity() })
        }

    override suspend fun create(
        title: String,
        notes: String,
        priority: Priority,
        dueDate: LocalDate?,
    ): Result<Unit> =
        runCatching {
            val token = tokenRepository.getToken()
            val request =
                CreateTaskRequest(
                    title = title,
                    notes = notes,
                    priority = priority.wireValue,
                    done = false,
                    dueDate = dueDate?.toEpochDay(),
                )
            val created = api.createTask(token, request)
            dao.insertAll(listOf(created.toEntity()))
        }

    override suspend fun setDone(
        taskId: Long,
        done: Boolean,
    ): Result<Unit> {
        val original = dao.getById(taskId) ?: return Result.failure(IllegalStateException("Task $taskId not found"))
        if (original.done == done) return Result.success(Unit)

        dao.insertAll(listOf(original.copy(done = done)))
        return runCatching {
            val token = tokenRepository.getToken()
            val updated = api.updateTask(token, original.copy(done = done).toDto())
            dao.insertAll(listOf(updated.toEntity()))
        }.onFailure {
            dao.insertAll(listOf(original))
        }
    }

    override suspend fun update(
        taskId: Long,
        title: String,
        notes: String,
        priority: Priority,
        dueDate: LocalDate?,
    ): Result<Unit> =
        runCatching {
            val original = dao.getById(taskId) ?: error("Task $taskId not found")
            val token = tokenRepository.getToken()
            val request =
                original
                    .copy(title = title, notes = notes, priority = priority.wireValue, dueDate = dueDate?.toEpochDay())
                    .toDto()
            val updated = api.updateTask(token, request)
            dao.insertAll(listOf(updated.toEntity()))
        }

    override suspend fun delete(taskId: Long): Result<Unit> {
        val original = dao.getById(taskId) ?: return Result.failure(IllegalStateException("Task $taskId not found"))

        dao.deleteById(taskId)
        return runCatching {
            val token = tokenRepository.getToken()
            api.deleteTask(token, taskId)
        }.onFailure {
            dao.insertAll(listOf(original))
        }
    }
}
