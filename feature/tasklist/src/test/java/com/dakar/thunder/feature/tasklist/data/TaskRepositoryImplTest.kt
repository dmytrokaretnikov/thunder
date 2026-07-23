package com.dakar.thunder.feature.tasklist.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.dakar.thunder.core.token.UserTokenRepository
import com.dakar.thunder.feature.tasklist.data.local.FakeTaskDao
import com.dakar.thunder.feature.tasklist.data.remote.FakeTaskApiService
import com.dakar.thunder.feature.tasklist.domain.model.Priority
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.time.LocalDate

class TaskRepositoryImplTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun newTokenRepository() =
        UserTokenRepository(
            PreferenceDataStoreFactory.create(produceFile = { File(tempFolder.root, "test.preferences_pb") }),
        )

    @Test
    fun `refresh reconciles the full server response into the dao`() =
        runTest {
            val dao = FakeTaskDao()
            val api = FakeTaskApiService(failureSource = { false }, delayRangeMs = 0L..0L)
            val repository = TaskRepositoryImpl(api, dao, newTokenRepository())

            val result = repository.refresh()

            assertTrue(result.isSuccess)
            val tasks = repository.observeTasks().first()
            assertEquals(4, tasks.size)
            assertEquals("Renew domain registration", tasks.first().title)
        }

    @Test
    fun `a failed refresh leaves previously reconciled data untouched`() =
        runTest {
            val dao = FakeTaskDao()
            val tokenRepository = newTokenRepository()
            val successApi = FakeTaskApiService(failureSource = { false }, delayRangeMs = 0L..0L)
            TaskRepositoryImpl(successApi, dao, tokenRepository).refresh()

            val failingApi = FakeTaskApiService(failureSource = { true }, delayRangeMs = 0L..0L)
            val repository = TaskRepositoryImpl(failingApi, dao, tokenRepository)
            val result = repository.refresh()

            assertTrue(result.isFailure)
            assertEquals(4, repository.observeTasks().first().size)
        }

    @Test
    fun `create inserts the server-confirmed task into the dao`() =
        runTest {
            val dao = FakeTaskDao()
            val api = FakeTaskApiService(failureSource = { false }, delayRangeMs = 0L..0L)
            val repository = TaskRepositoryImpl(api, dao, newTokenRepository())

            val result = repository.create(title = "New task", notes = "Some notes", priority = Priority.HIGH)

            assertTrue(result.isSuccess)
            val tasks = repository.observeTasks().first()
            assertEquals(1, tasks.size)
            assertEquals("New task", tasks.first().title)
            assertEquals(Priority.HIGH, tasks.first().priority)
        }

    @Test
    fun `create persists the given due date`() =
        runTest {
            val dao = FakeTaskDao()
            val api = FakeTaskApiService(failureSource = { false }, delayRangeMs = 0L..0L)
            val repository = TaskRepositoryImpl(api, dao, newTokenRepository())
            val dueDate = LocalDate.of(2026, 8, 1)

            val result = repository.create(title = "New task", notes = "", priority = Priority.HIGH, dueDate = dueDate)

            assertTrue(result.isSuccess)
            assertEquals(
                dueDate,
                repository
                    .observeTasks()
                    .first()
                    .first()
                    .dueDate,
            )
        }

    @Test
    fun `create with no due date leaves it null`() =
        runTest {
            val dao = FakeTaskDao()
            val api = FakeTaskApiService(failureSource = { false }, delayRangeMs = 0L..0L)
            val repository = TaskRepositoryImpl(api, dao, newTokenRepository())

            val result = repository.create(title = "New task", notes = "", priority = Priority.HIGH)

            assertTrue(result.isSuccess)
            assertEquals(
                null,
                repository
                    .observeTasks()
                    .first()
                    .first()
                    .dueDate,
            )
        }

    @Test
    fun `a failed create leaves the dao untouched`() =
        runTest {
            val dao = FakeTaskDao()
            val api = FakeTaskApiService(failureSource = { true }, delayRangeMs = 0L..0L)
            val repository = TaskRepositoryImpl(api, dao, newTokenRepository())

            val result = repository.create(title = "New task", notes = "", priority = Priority.LOW)

            assertTrue(result.isFailure)
            assertEquals(0, repository.observeTasks().first().size)
        }

    @Test
    fun `setDone applies the change and reconciles with the server response on success`() =
        runTest {
            val dao = FakeTaskDao()
            val tokenRepository = newTokenRepository()
            TaskRepositoryImpl(FakeTaskApiService(failureSource = { false }, delayRangeMs = 0L..0L), dao, tokenRepository).refresh()
            val taskId =
                dao
                    .observeTasks()
                    .first()
                    .first()
                    .id
            val repository = TaskRepositoryImpl(FakeTaskApiService(failureSource = { false }, delayRangeMs = 0L..0L), dao, tokenRepository)

            val result = repository.setDone(taskId, true)

            assertTrue(result.isSuccess)
            assertEquals(
                true,
                repository
                    .observeTasks()
                    .first()
                    .first { it.id == taskId }
                    .done,
            )
        }

    @Test
    fun `a failed setDone rolls the task back to its prior state`() =
        runTest {
            val dao = FakeTaskDao()
            val tokenRepository = newTokenRepository()
            TaskRepositoryImpl(FakeTaskApiService(failureSource = { false }, delayRangeMs = 0L..0L), dao, tokenRepository).refresh()
            val taskId =
                dao
                    .observeTasks()
                    .first()
                    .first { !it.done }
                    .id
            val repository = TaskRepositoryImpl(FakeTaskApiService(failureSource = { true }, delayRangeMs = 0L..0L), dao, tokenRepository)

            val result = repository.setDone(taskId, true)

            assertTrue(result.isFailure)
            assertEquals(
                false,
                repository
                    .observeTasks()
                    .first()
                    .first { it.id == taskId }
                    .done,
            )
        }

    @Test
    fun `update writes the edited fields once the server confirms them`() =
        runTest {
            val dao = FakeTaskDao()
            val tokenRepository = newTokenRepository()
            TaskRepositoryImpl(FakeTaskApiService(failureSource = { false }, delayRangeMs = 0L..0L), dao, tokenRepository).refresh()
            val taskId =
                dao
                    .observeTasks()
                    .first()
                    .first()
                    .id
            val repository = TaskRepositoryImpl(FakeTaskApiService(failureSource = { false }, delayRangeMs = 0L..0L), dao, tokenRepository)

            val result = repository.update(taskId, title = "Edited title", notes = "Edited notes", priority = Priority.LOW)

            assertTrue(result.isSuccess)
            val updated = repository.observeTasks().first().first { it.id == taskId }
            assertEquals("Edited title", updated.title)
            assertEquals("Edited notes", updated.notes)
            assertEquals(Priority.LOW, updated.priority)
        }

    @Test
    fun `update writes the given due date`() =
        runTest {
            val dao = FakeTaskDao()
            val tokenRepository = newTokenRepository()
            TaskRepositoryImpl(FakeTaskApiService(failureSource = { false }, delayRangeMs = 0L..0L), dao, tokenRepository).refresh()
            val taskId =
                dao
                    .observeTasks()
                    .first()
                    .first()
                    .id
            val repository = TaskRepositoryImpl(FakeTaskApiService(failureSource = { false }, delayRangeMs = 0L..0L), dao, tokenRepository)
            val dueDate = LocalDate.of(2026, 9, 15)

            val result = repository.update(taskId, title = "Edited title", notes = "", priority = Priority.LOW, dueDate = dueDate)

            assertTrue(result.isSuccess)
            assertEquals(
                dueDate,
                repository
                    .observeTasks()
                    .first()
                    .first { it.id == taskId }
                    .dueDate,
            )
        }

    @Test
    fun `a failed update leaves the task at its prior values`() =
        runTest {
            val dao = FakeTaskDao()
            val tokenRepository = newTokenRepository()
            val seedRepository =
                TaskRepositoryImpl(FakeTaskApiService(failureSource = { false }, delayRangeMs = 0L..0L), dao, tokenRepository)
            seedRepository.refresh()
            val original = seedRepository.observeTasks().first().first()
            val repository = TaskRepositoryImpl(FakeTaskApiService(failureSource = { true }, delayRangeMs = 0L..0L), dao, tokenRepository)

            val result = repository.update(original.id, title = "Edited title", notes = "Edited notes", priority = Priority.LOW)

            assertTrue(result.isFailure)
            val unchanged = repository.observeTasks().first().first { it.id == original.id }
            assertEquals(original.title, unchanged.title)
            assertEquals(original.notes, unchanged.notes)
            assertEquals(original.priority, unchanged.priority)
        }

    @Test
    fun `delete removes the task once the server confirms it`() =
        runTest {
            val dao = FakeTaskDao()
            val tokenRepository = newTokenRepository()
            TaskRepositoryImpl(FakeTaskApiService(failureSource = { false }, delayRangeMs = 0L..0L), dao, tokenRepository).refresh()
            val taskId =
                dao
                    .observeTasks()
                    .first()
                    .first()
                    .id
            val repository = TaskRepositoryImpl(FakeTaskApiService(failureSource = { false }, delayRangeMs = 0L..0L), dao, tokenRepository)

            val result = repository.delete(taskId)

            assertTrue(result.isSuccess)
            assertEquals(3, repository.observeTasks().first().size)
            assertTrue(repository.observeTasks().first().none { it.id == taskId })
        }

    @Test
    fun `a failed delete restores the task`() =
        runTest {
            val dao = FakeTaskDao()
            val tokenRepository = newTokenRepository()
            TaskRepositoryImpl(FakeTaskApiService(failureSource = { false }, delayRangeMs = 0L..0L), dao, tokenRepository).refresh()
            val taskId =
                dao
                    .observeTasks()
                    .first()
                    .first()
                    .id
            val repository = TaskRepositoryImpl(FakeTaskApiService(failureSource = { true }, delayRangeMs = 0L..0L), dao, tokenRepository)

            val result = repository.delete(taskId)

            assertTrue(result.isFailure)
            assertEquals(4, repository.observeTasks().first().size)
            assertTrue(repository.observeTasks().first().any { it.id == taskId })
        }
}
