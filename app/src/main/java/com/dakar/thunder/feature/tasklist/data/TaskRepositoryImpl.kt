package com.dakar.thunder.feature.tasklist.data

import com.dakar.thunder.core.token.UserTokenRepository
import com.dakar.thunder.feature.tasklist.data.local.TaskDao
import com.dakar.thunder.feature.tasklist.data.local.toDomain
import com.dakar.thunder.feature.tasklist.data.remote.TaskApiService
import com.dakar.thunder.feature.tasklist.data.remote.toEntity
import com.dakar.thunder.feature.tasklist.domain.model.Task
import com.dakar.thunder.feature.tasklist.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepositoryImpl(
    private val api: TaskApiService,
    private val dao: TaskDao,
    private val tokenRepository: UserTokenRepository,
) : TaskRepository {

    override fun observeTasks(): Flow<List<Task>> =
        dao.observeTasks().map { entities -> entities.map { it.toDomain() } }

    override suspend fun refresh(): Result<Unit> = runCatching {
        val token = tokenRepository.getToken()
        val dtos = api.getTasks(token)
        dao.replaceAll(dtos.map { it.toEntity() })
    }
}
