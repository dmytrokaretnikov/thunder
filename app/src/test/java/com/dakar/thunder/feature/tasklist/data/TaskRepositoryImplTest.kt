package com.dakar.thunder.feature.tasklist.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.dakar.thunder.core.token.UserTokenRepository
import com.dakar.thunder.feature.tasklist.data.local.FakeTaskDao
import com.dakar.thunder.feature.tasklist.data.remote.FakeTaskApiService
import com.dakar.thunder.feature.tasklist.domain.model.Priority
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class TaskRepositoryImplTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun newTokenRepository() = UserTokenRepository(
        PreferenceDataStoreFactory.create(produceFile = { File(tempFolder.root, "test.preferences_pb") })
    )

    @Test
    fun `refresh reconciles the full server response into the dao`() = runTest {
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
    fun `a failed refresh leaves previously reconciled data untouched`() = runTest {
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
    fun `create inserts the server-confirmed task into the dao`() = runTest {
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
    fun `a failed create leaves the dao untouched`() = runTest {
        val dao = FakeTaskDao()
        val api = FakeTaskApiService(failureSource = { true }, delayRangeMs = 0L..0L)
        val repository = TaskRepositoryImpl(api, dao, newTokenRepository())

        val result = repository.create(title = "New task", notes = "", priority = Priority.LOW)

        assertTrue(result.isFailure)
        assertEquals(0, repository.observeTasks().first().size)
    }
}
