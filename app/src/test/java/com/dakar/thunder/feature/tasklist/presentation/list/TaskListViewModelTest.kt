package com.dakar.thunder.feature.tasklist.presentation.list

import com.dakar.thunder.feature.tasklist.data.FakeTaskRepository
import com.dakar.thunder.feature.tasklist.domain.model.Priority
import com.dakar.thunder.feature.tasklist.domain.model.Task
import com.dakar.thunder.testutil.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TaskListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sampleTask = Task(id = 1, title = "Title", notes = "", priority = Priority.LOW, done = false, createdAt = 0)

    @Test
    fun `a successful initial fetch shows the fetched tasks`() = runTest {
        val repository = FakeTaskRepository(serverTasks = listOf(sampleTask))

        val viewModel = TaskListViewModel(repository)

        assertEquals(1, repository.refreshCallCount)
        assertEquals(TaskListUiState.Content(listOf(sampleTask), isRefreshing = false, error = null), viewModel.uiState.value)
    }

    @Test
    fun `a failing initial fetch with no cache shows the full-screen error`() = runTest {
        val repository = FakeTaskRepository().apply {
            nextRefreshResult = Result.failure(RuntimeException("boom"))
        }

        val viewModel = TaskListViewModel(repository)

        assertEquals(TaskListUiState.Error("boom"), viewModel.uiState.value)
    }

    @Test
    fun `a failing refresh with cached tasks keeps them visible with the error attached`() = runTest {
        val repository = FakeTaskRepository(serverTasks = listOf(sampleTask))
        val viewModel = TaskListViewModel(repository)
        check(viewModel.uiState.value is TaskListUiState.Content)

        repository.nextRefreshResult = Result.failure(RuntimeException("network hiccup"))
        viewModel.refresh()

        assertEquals(
            TaskListUiState.Content(listOf(sampleTask), isRefreshing = false, error = "network hiccup"),
            viewModel.uiState.value,
        )
    }
}
