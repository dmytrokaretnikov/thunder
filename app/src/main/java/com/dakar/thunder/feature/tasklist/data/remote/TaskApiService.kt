package com.dakar.thunder.feature.tasklist.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT

/**
 * Real endpoint shape (ADR-0004). Bound to [FakeTaskApiService] in Koin until a real backend
 * exists; the real Retrofit-backed instance is also registered, ready to swap in.
 */
interface TaskApiService {
    @GET("tasks")
    suspend fun getTasks(
        @Header("Authorization") token: String,
    ): List<TaskDto>

    @POST("task")
    suspend fun createTask(
        @Header("Authorization") token: String,
        @Body request: CreateTaskRequest,
    ): TaskDto

    @PUT("task")
    suspend fun updateTask(
        @Header("Authorization") token: String,
        @Body request: TaskDto,
    ): TaskDto

    @DELETE("task")
    suspend fun deleteTask(
        @Header("Authorization") token: String,
        @Header("id") id: Long,
    )
}
