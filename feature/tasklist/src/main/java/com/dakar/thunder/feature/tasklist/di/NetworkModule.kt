package com.dakar.thunder.feature.tasklist.di

import com.dakar.thunder.feature.tasklist.data.remote.FakeTaskApiService
import com.dakar.thunder.feature.tasklist.data.remote.TaskApiService
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create

private const val BASE_URL = "https://api.thunder.example.com/"

val networkModule =
    module {
        single { Json { ignoreUnknownKeys = true } }

        single<Retrofit> {
            Retrofit
                .Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(get<Json>().asConverterFactory("application/json".toMediaType()))
                .build()
        }

        // Real, backend-ready implementation (ADR-0004) — unused today, but constructible.
        single(named("real")) { get<Retrofit>().create<TaskApiService>() }

        // Active binding: swap this for the "real" one above once a backend exists.
        single<TaskApiService> { FakeTaskApiService() }
    }
