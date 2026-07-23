package com.dakar.thunder.feature.tasklist.presentation.list

import com.dakar.thunder.feature.tasklist.data.FakeTaskRepository
import com.dakar.thunder.feature.tasklist.domain.model.Priority
import com.dakar.thunder.feature.tasklist.domain.model.Task
import com.dakar.thunder.testutil.MainDispatcherRule
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TaskListViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sampleTask = Task(id = 1, title = "Title", notes = "", priority = Priority.LOW, done = false, createdAt = 0)

    @Test
    fun `a successful initial fetch shows the fetched tasks`() =
        runTest {
            val repository = FakeTaskRepository(serverTasks = listOf(sampleTask))

            val viewModel = TaskListViewModel(repository)

            assertEquals(1, repository.refreshCallCount)
            assertEquals(TaskListUiState.Content(persistentListOf(sampleTask), isRefreshing = false, error = null), viewModel.uiState.value)
        }

    @Test
    fun `a failing initial fetch with no cache shows the full-screen error`() =
        runTest {
            val repository =
                FakeTaskRepository().apply {
                    nextRefreshResult = Result.failure(RuntimeException("boom"))
                }

            val viewModel = TaskListViewModel(repository)

            assertEquals(TaskListUiState.Error("boom"), viewModel.uiState.value)
        }

    @Test
    fun `a failing refresh with cached tasks keeps them visible with the error attached`() =
        runTest {
            val repository = FakeTaskRepository(serverTasks = listOf(sampleTask))
            val viewModel = TaskListViewModel(repository)
            check(viewModel.uiState.value is TaskListUiState.Content)

            repository.nextRefreshResult = Result.failure(RuntimeException("network hiccup"))
            viewModel.refresh()

            assertEquals(
                TaskListUiState.Content(persistentListOf(sampleTask), isRefreshing = false, error = "network hiccup"),
                viewModel.uiState.value,
            )
        }

    @Test
    fun `opening the add-task dialog resets its state`() =
        runTest {
            val viewModel = TaskListViewModel(FakeTaskRepository())

            viewModel.openAddTaskDialog()

            assertEquals(AddTaskUiState(isOpen = true), viewModel.addTaskState.value)
        }

    @Test
    fun `a successful create closes the dialog`() =
        runTest {
            val repository = FakeTaskRepository()
            val viewModel = TaskListViewModel(repository)
            viewModel.openAddTaskDialog()

            viewModel.createTask("New task", "notes", Priority.HIGH)

            assertEquals(1, repository.createCallCount)
            assertEquals(AddTaskUiState(isOpen = false), viewModel.addTaskState.value)
        }

    @Test
    fun `a failed create keeps the dialog open with the error shown`() =
        runTest {
            val repository =
                FakeTaskRepository().apply {
                    nextCreateResult = Result.failure(RuntimeException("save failed"))
                }
            val viewModel = TaskListViewModel(repository)
            viewModel.openAddTaskDialog()

            viewModel.createTask("New task", "notes", Priority.HIGH)

            assertEquals(
                AddTaskUiState(isOpen = true, isSaving = false, error = "save failed"),
                viewModel.addTaskState.value,
            )
        }

    @Test
    fun `dismissing the dialog while a save is in flight is ignored`() =
        runTest {
            val gate = CompletableDeferred<Unit>()
            val repository = FakeTaskRepository().apply { createGate = gate }
            val viewModel = TaskListViewModel(repository)
            viewModel.openAddTaskDialog()

            viewModel.createTask("New task", "", Priority.LOW)
            assertTrue(viewModel.addTaskState.value.isSaving)

            viewModel.dismissAddTaskDialog()
            assertTrue(viewModel.addTaskState.value.isOpen)
            assertTrue(viewModel.addTaskState.value.isSaving)

            gate.complete(Unit)
            assertEquals(AddTaskUiState(isOpen = false), viewModel.addTaskState.value)
        }

    @Test
    fun `toggling a task's done state delegates to the repository`() =
        runTest {
            val repository = FakeTaskRepository(serverTasks = listOf(sampleTask))
            val viewModel = TaskListViewModel(repository)

            viewModel.setTaskDone(sampleTask.id, true)

            assertEquals(1, repository.setDoneCallCount)
            assertEquals(null, viewModel.actionError.value)
        }

    @Test
    fun `a failed toggle surfaces the error without touching list content`() =
        runTest {
            val repository =
                FakeTaskRepository(serverTasks = listOf(sampleTask)).apply {
                    nextSetDoneResult = Result.failure(RuntimeException("couldn't update"))
                }
            val viewModel = TaskListViewModel(repository)

            viewModel.setTaskDone(sampleTask.id, true)

            assertEquals("couldn't update", viewModel.actionError.value)
            assertEquals(TaskListUiState.Content(persistentListOf(sampleTask), isRefreshing = false, error = null), viewModel.uiState.value)
        }

    @Test
    fun `opening the edit dialog pre-fills it from the tapped task`() =
        runTest {
            val viewModel = TaskListViewModel(FakeTaskRepository(serverTasks = listOf(sampleTask)))

            viewModel.openEditTaskDialog(sampleTask)

            assertEquals(EditTaskUiState(task = sampleTask), viewModel.editTaskState.value)
        }

    @Test
    fun `a successful edit closes the dialog`() =
        runTest {
            val repository = FakeTaskRepository(serverTasks = listOf(sampleTask))
            val viewModel = TaskListViewModel(repository)
            viewModel.openEditTaskDialog(sampleTask)

            viewModel.updateTask("Edited title", "notes", Priority.HIGH)

            assertEquals(1, repository.updateCallCount)
            assertEquals(EditTaskUiState(), viewModel.editTaskState.value)
        }

    @Test
    fun `a failed edit keeps the dialog open with the error shown`() =
        runTest {
            val repository =
                FakeTaskRepository(serverTasks = listOf(sampleTask)).apply {
                    nextUpdateResult = Result.failure(RuntimeException("save failed"))
                }
            val viewModel = TaskListViewModel(repository)
            viewModel.openEditTaskDialog(sampleTask)

            viewModel.updateTask("Edited title", "notes", Priority.HIGH)

            assertEquals(
                EditTaskUiState(task = sampleTask, isSaving = false, error = "save failed"),
                viewModel.editTaskState.value,
            )
        }

    @Test
    fun `dismissing the edit dialog while a save is in flight is ignored`() =
        runTest {
            val gate = CompletableDeferred<Unit>()
            val repository = FakeTaskRepository(serverTasks = listOf(sampleTask)).apply { updateGate = gate }
            val viewModel = TaskListViewModel(repository)
            viewModel.openEditTaskDialog(sampleTask)

            viewModel.updateTask("Edited title", "notes", Priority.HIGH)
            assertTrue(viewModel.editTaskState.value.isSaving)

            viewModel.dismissEditTaskDialog()
            assertTrue(viewModel.editTaskState.value.task != null)
            assertTrue(viewModel.editTaskState.value.isSaving)

            gate.complete(Unit)
            assertEquals(EditTaskUiState(), viewModel.editTaskState.value)
        }

    @Test
    fun `swiping a task marks it pending-delete without deleting it yet`() =
        runTest {
            val repository = FakeTaskRepository(serverTasks = listOf(sampleTask))
            val viewModel = TaskListViewModel(repository)

            viewModel.requestDelete(sampleTask.id)

            assertEquals(setOf(sampleTask.id), viewModel.pendingDeleteIds.value)
            assertEquals(0, repository.deleteCallCount)
        }

    @Test
    fun `swiping a task emits a delete request for the Snackbar to consume`() =
        runTest {
            val viewModel = TaskListViewModel(FakeTaskRepository(serverTasks = listOf(sampleTask)))

            viewModel.requestDelete(sampleTask.id)

            assertEquals(sampleTask.id, viewModel.deleteRequests.first())
        }

    @Test
    fun `undo clears the pending-delete mark and never calls delete`() =
        runTest {
            val repository = FakeTaskRepository(serverTasks = listOf(sampleTask))
            val viewModel = TaskListViewModel(repository)
            viewModel.requestDelete(sampleTask.id)

            viewModel.undoDelete(sampleTask.id)

            assertEquals(emptySet<Long>(), viewModel.pendingDeleteIds.value)
            assertEquals(0, repository.deleteCallCount)
        }

    @Test
    fun `confirming after the undo window expires calls delete and clears the pending mark`() =
        runTest {
            val repository = FakeTaskRepository(serverTasks = listOf(sampleTask))
            val viewModel = TaskListViewModel(repository)
            viewModel.requestDelete(sampleTask.id)

            viewModel.confirmDelete(sampleTask.id)

            assertEquals(1, repository.deleteCallCount)
            assertEquals(emptySet<Long>(), viewModel.pendingDeleteIds.value)
            assertEquals(TaskListUiState.Empty, viewModel.uiState.value)
        }

    @Test
    fun `a failed delete after the undo window expires restores the task with an error`() =
        runTest {
            val repository =
                FakeTaskRepository(serverTasks = listOf(sampleTask)).apply {
                    nextDeleteResult = Result.failure(RuntimeException("couldn't delete"))
                }
            val viewModel = TaskListViewModel(repository)
            viewModel.requestDelete(sampleTask.id)

            viewModel.confirmDelete(sampleTask.id)

            assertEquals("couldn't delete", viewModel.actionError.value)
            assertEquals(emptySet<Long>(), viewModel.pendingDeleteIds.value)
            assertEquals(TaskListUiState.Content(persistentListOf(sampleTask), isRefreshing = false, error = null), viewModel.uiState.value)
        }
}
