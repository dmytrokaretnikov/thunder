package com.dakar.thunder.feature.tasklist.presentation.list

import com.dakar.thunder.feature.tasklist.domain.model.Priority
import com.dakar.thunder.feature.tasklist.domain.model.Task
import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskListUiStateTest {
    private val sampleTask = Task(id = 1, title = "Title", notes = "", priority = Priority.LOW, done = false, createdAt = 0)

    @Test
    fun `loading before the first fetch has resolved`() {
        val state = taskListUiState(tasks = emptyList(), isRefreshing = true, error = null, hasSuccessfulFetch = false)
        assertEquals(TaskListUiState.Loading, state)
    }

    @Test
    fun `empty after a successful fetch returns no tasks`() {
        val state = taskListUiState(tasks = emptyList(), isRefreshing = false, error = null, hasSuccessfulFetch = true)
        assertEquals(TaskListUiState.Empty, state)
    }

    @Test
    fun `content once tasks exist`() {
        val state = taskListUiState(tasks = listOf(sampleTask), isRefreshing = false, error = null, hasSuccessfulFetch = true)
        assertEquals(TaskListUiState.Content(persistentListOf(sampleTask), isRefreshing = false, error = null), state)
    }

    @Test
    fun `full-screen error when the very first fetch fails`() {
        val state = taskListUiState(tasks = emptyList(), isRefreshing = false, error = "boom", hasSuccessfulFetch = false)
        assertEquals(TaskListUiState.Error("boom"), state)
    }

    @Test
    fun `full-screen error when a refresh fails while the list is still empty`() {
        val state = taskListUiState(tasks = emptyList(), isRefreshing = false, error = "boom", hasSuccessfulFetch = true)
        assertEquals(TaskListUiState.Error("boom"), state)
    }

    @Test
    fun `stale-while-error keeps cached tasks visible with the error attached`() {
        val state = taskListUiState(tasks = listOf(sampleTask), isRefreshing = false, error = "boom", hasSuccessfulFetch = true)
        assertEquals(TaskListUiState.Content(persistentListOf(sampleTask), isRefreshing = false, error = "boom"), state)
    }

    @Test
    fun `isRefreshing carries through on content while a background refresh runs`() {
        val state = taskListUiState(tasks = listOf(sampleTask), isRefreshing = true, error = null, hasSuccessfulFetch = true)
        assertEquals(TaskListUiState.Content(persistentListOf(sampleTask), isRefreshing = true, error = null), state)
    }

    @Test
    fun `blank query leaves content unfiltered`() {
        val content = TaskListUiState.Content(persistentListOf(sampleTask), isRefreshing = false, error = null)
        assertEquals(content, applySearch(content, ""))
        assertEquals(content, applySearch(content, "   "))
    }

    @Test
    fun `query narrows content to titles containing it, case-insensitively`() {
        val bread = Task(id = 2, title = "Buy bread", notes = "", priority = Priority.LOW, done = false, createdAt = 0)
        val content = TaskListUiState.Content(persistentListOf(sampleTask, bread), isRefreshing = false, error = null)

        val result = applySearch(content, "BREAD")

        assertEquals(TaskListUiState.Content(persistentListOf(bread), isRefreshing = false, error = null), result)
    }

    @Test
    fun `a query matching nothing reuses the existing Empty state`() {
        val content = TaskListUiState.Content(persistentListOf(sampleTask), isRefreshing = false, error = null)

        assertEquals(TaskListUiState.Empty, applySearch(content, "no such task"))
    }

    @Test
    fun `search is only applied to Content, other states pass through unchanged`() {
        assertEquals(TaskListUiState.Loading, applySearch(TaskListUiState.Loading, "anything"))
        assertEquals(TaskListUiState.Empty, applySearch(TaskListUiState.Empty, "anything"))
        assertEquals(TaskListUiState.Error("boom"), applySearch(TaskListUiState.Error("boom"), "anything"))
    }

    @Test
    fun `creation sort orders tasks oldest first`() {
        val older = sampleTask.copy(id = 1, createdAt = 100)
        val newer = sampleTask.copy(id = 2, createdAt = 200)
        val content = TaskListUiState.Content(persistentListOf(newer, older), isRefreshing = false, error = null)

        val result = applySort(content, SortMode.CREATION)

        assertEquals(TaskListUiState.Content(persistentListOf(older, newer), isRefreshing = false, error = null), result)
    }

    @Test
    fun `priority sort orders High, then Medium, then Low, with creation order as tiebreaker`() {
        val low = Task(id = 1, title = "Low", notes = "", priority = Priority.LOW, done = false, createdAt = 1)
        val highOld = Task(id = 2, title = "High old", notes = "", priority = Priority.HIGH, done = false, createdAt = 2)
        val medium = Task(id = 3, title = "Medium", notes = "", priority = Priority.MEDIUM, done = false, createdAt = 3)
        val highNew = Task(id = 4, title = "High new", notes = "", priority = Priority.HIGH, done = false, createdAt = 4)
        val content = TaskListUiState.Content(persistentListOf(low, highOld, medium, highNew), isRefreshing = false, error = null)

        val result = applySort(content, SortMode.PRIORITY)

        assertEquals(
            TaskListUiState.Content(persistentListOf(highOld, highNew, medium, low), isRefreshing = false, error = null),
            result,
        )
    }

    @Test
    fun `completion sort orders incomplete before done, with creation order as tiebreaker`() {
        val doneOld = sampleTask.copy(id = 1, done = true, createdAt = 1)
        val incompleteNew = sampleTask.copy(id = 2, done = false, createdAt = 2)
        val incompleteOld = sampleTask.copy(id = 3, done = false, createdAt = 3)
        val content =
            TaskListUiState.Content(persistentListOf(doneOld, incompleteNew, incompleteOld), isRefreshing = false, error = null)

        val result = applySort(content, SortMode.COMPLETION)

        assertEquals(
            TaskListUiState.Content(persistentListOf(incompleteNew, incompleteOld, doneOld), isRefreshing = false, error = null),
            result,
        )
    }

    @Test
    fun `sort is only applied to Content, other states pass through unchanged`() {
        assertEquals(TaskListUiState.Loading, applySort(TaskListUiState.Loading, SortMode.PRIORITY))
        assertEquals(TaskListUiState.Empty, applySort(TaskListUiState.Empty, SortMode.PRIORITY))
        assertEquals(TaskListUiState.Error("boom"), applySort(TaskListUiState.Error("boom"), SortMode.PRIORITY))
    }
}
