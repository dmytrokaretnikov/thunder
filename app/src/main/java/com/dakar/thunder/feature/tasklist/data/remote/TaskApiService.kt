package com.dakar.thunder.feature.tasklist.data.remote

import retrofit2.http.GET
import retrofit2.http.Header

/**
 * Real endpoint shape (ADR-0004). Bound to [FakeTaskApiService] in Koin until a real backend
 * exists; the real Retrofit-backed instance is also registered, ready to swap in.
 */
interface TaskApiService {
    @GET("tasks")
    suspend fun getTasks(@Header("Authorization") token: String): List<TaskDto>
}
