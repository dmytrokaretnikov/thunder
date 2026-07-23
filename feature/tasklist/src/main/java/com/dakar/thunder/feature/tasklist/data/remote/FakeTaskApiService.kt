package com.dakar.thunder.feature.tasklist.data.remote

import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import java.time.LocalDate

/**
 * In-memory stand-in for the real backend (ADR-0004): simulates latency and an occasional
 * failure, and behaves like a stateful server across calls (seeded with the sample tasks).
 *
 * [getTasksDelayMs] is kept separate from [delayRangeMs] so that the initial load always shows
 * a visible loading state (default 2 s) while create/update/delete feel snappy.
 */
class FakeTaskApiService(
    private val failureSource: FailureSource = RandomFailureSource(),
    private val delayRangeMs: LongRange = 300L..800L,
    private val getTasksDelayMs: Long = 2_000L,
) : TaskApiService {
    private val mutex = Mutex()
    private val tasks =
        mutableListOf(
            TaskDto(
                id = 1L,
                title = "Renew domain registration",
                notes = "Expires end of month",
                priority = "High",
                done = false,
                createdAt = SEED_BASE_TIME,
                dueDate = LocalDate.now().minusDays(2).toEpochDay(),
            ),
            TaskDto(
                id = 2L,
                title = "Reply to design feedback",
                notes = "",
                priority = "Medium",
                done = false,
                createdAt = SEED_BASE_TIME + 1_000,
                dueDate = LocalDate.now().plusDays(3).toEpochDay(),
            ),
            TaskDto(
                id = 3L,
                title = "Book dentist",
                notes = "",
                priority = "Low",
                done = true,
                createdAt = SEED_BASE_TIME + 2_000,
            ),
            TaskDto(
                id = 4L,
                title = "Migrate the analytics pipeline to the new warehouse and validate dashboards",
                notes = "Long one — check layout",
                priority = "Medium",
                done = false,
                createdAt = SEED_BASE_TIME + 3_000,
            ),
        )
    private var nextId = 5L

    override suspend fun getTasks(token: String): List<TaskDto> {
        delay(getTasksDelayMs)
        if (failureSource.shouldFail()) throw IOException("Simulated network failure")
        val priorities = listOf("Low", "Medium", "High")
        return mutex.withLock { tasks.map { it.copy(priority = priorities.random()) } }
    }

    override suspend fun createTask(
        token: String,
        request: CreateTaskRequest,
    ): TaskDto {
        simulateNetwork()
        return mutex.withLock {
            val created =
                TaskDto(
                    id = nextId++,
                    title = request.title,
                    notes = request.notes,
                    priority = request.priority,
                    done = request.done,
                    createdAt = System.currentTimeMillis(),
                    dueDate = request.dueDate,
                )
            tasks.add(created)
            created
        }
    }

    override suspend fun updateTask(
        token: String,
        request: TaskDto,
    ): TaskDto {
        simulateNetwork()
        return mutex.withLock {
            val index = tasks.indexOfFirst { it.id == request.id }
            if (index >= 0) tasks[index] = request else tasks.add(request)
            request
        }
    }

    override suspend fun deleteTask(
        token: String,
        id: Long,
    ) {
        simulateNetwork()
        mutex.withLock { tasks.removeAll { it.id == id } }
    }

    private suspend fun simulateNetwork() {
        delay(delayRangeMs.random())
        if (failureSource.shouldFail()) throw IOException("Simulated network failure")
    }

    private companion object {
        const val SEED_BASE_TIME = 1_700_000_000_000L
    }
}
