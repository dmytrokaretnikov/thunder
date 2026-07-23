package com.dakar.thunder.feature.tasklist.presentation.list

import androidx.lifecycle.SavedStateHandle
import com.dakar.thunder.core.domain.model.Priority
import com.dakar.thunder.core.domain.model.Task
import com.dakar.thunder.core.domain.usecase.CreateTaskUseCase
import com.dakar.thunder.core.domain.usecase.DeleteTaskUseCase
import com.dakar.thunder.core.domain.usecase.ObserveTasksUseCase
import com.dakar.thunder.core.domain.usecase.RefreshTasksUseCase
import com.dakar.thunder.core.domain.usecase.SetTaskDoneUseCase
import com.dakar.thunder.core.domain.usecase.TaskUseCases
import com.dakar.thunder.core.domain.usecase.UpdateTaskUseCase
import com.dakar.thunder.feature.tasklist.data.FakeTaskRepository
import com.dakar.thunder.testutil.MainDispatcherRule
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class TaskListViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sampleTask = Task(id = 1, title = "Title", notes = "", priority = Priority.LOW, done = false, createdAt = 0)

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Wraps [FakeTaskRepository] in the use-case layer, mirroring the production DI graph. */
    private fun FakeTaskRepository.asUseCases() =
        TaskUseCases(
            observeTasks = ObserveTasksUseCase(this),
            refresh = RefreshTasksUseCase(this),
            createTask = CreateTaskUseCase(this),
            setDone = SetTaskDoneUseCase(this),
            updateTask = UpdateTaskUseCase(this),
            deleteTask = DeleteTaskUseCase(this),
        )

    private fun makeViewModel(
        repository: FakeTaskRepository = FakeTaskRepository(),
        handle: SavedStateHandle = SavedStateHandle(),
    ) = TaskListViewModel(repository.asUseCases(), handle)

    // ── Tests ─────────────────────────────────────────────────────────────────

    @Test
    fun `a successful initial fetch shows the fetched tasks`() =
        runTest {
            val repository = FakeTaskRepository(serverTasks = listOf(sampleTask))

            val viewModel = makeViewModel(repository)

            assertEquals(1, repository.refreshCallCount)
            assertEquals(
                TaskListUiState.Content(persistentListOf(sampleTask), isRefreshing = false, error = null),
                viewModel.state.value.uiState,
            )
        }

    @Test
    fun `a failing initial fetch with no cache shows the full-screen error`() =
        runTest {
            val repository =
                FakeTaskRepository().apply {
                    nextRefreshResult = Result.failure(RuntimeException("boom"))
                }

            val viewModel = makeViewModel(repository)

            assertEquals(TaskListUiState.Error("boom"), viewModel.state.value.uiState)
        }

    @Test
    fun `a failing refresh with cached tasks keeps them visible with the error attached`() =
        runTest {
            val repository = FakeTaskRepository(serverTasks = listOf(sampleTask))
            val viewModel = makeViewModel(repository)
            check(viewModel.state.value.uiState is TaskListUiState.Content)

            repository.nextRefreshResult = Result.failure(RuntimeException("network hiccup"))
            viewModel.onIntent(TaskListIntent.Refresh)

            assertEquals(
                TaskListUiState.Content(persistentListOf(sampleTask), isRefreshing = false, error = "network hiccup"),
                viewModel.state.value.uiState,
            )
        }

    @Test
    fun `opening the add-task dialog resets its state`() =
        runTest {
            val viewModel = makeViewModel()

            viewModel.onIntent(TaskListIntent.OpenAddTaskDialog)

            assertEquals(AddTaskUiState(isOpen = true), viewModel.state.value.addTaskState)
        }

    @Test
    fun `a successful create closes the dialog`() =
        runTest {
            val repository = FakeTaskRepository()
            val viewModel = makeViewModel(repository)
            viewModel.onIntent(TaskListIntent.OpenAddTaskDialog)

            viewModel.onIntent(TaskListIntent.CreateTask("New task", "notes", Priority.HIGH))

            assertEquals(1, repository.createCallCount)
            assertEquals(AddTaskUiState(isOpen = false), viewModel.state.value.addTaskState)
        }

    @Test
    fun `a failed create keeps the dialog open with the error shown`() =
        runTest {
            val repository =
                FakeTaskRepository().apply {
                    nextCreateResult = Result.failure(RuntimeException("save failed"))
                }
            val viewModel = makeViewModel(repository)
            viewModel.onIntent(TaskListIntent.OpenAddTaskDialog)

            viewModel.onIntent(TaskListIntent.CreateTask("New task", "notes", Priority.HIGH))

            assertEquals(
                AddTaskUiState(isOpen = true, isSaving = false, error = "save failed"),
                viewModel.state.value.addTaskState,
            )
        }

    @Test
    fun `dismissing the dialog while a save is in flight is ignored`() =
        runTest {
            val gate = CompletableDeferred<Unit>()
            val repository = FakeTaskRepository().apply { createGate = gate }
            val viewModel = makeViewModel(repository)
            viewModel.onIntent(TaskListIntent.OpenAddTaskDialog)

            viewModel.onIntent(TaskListIntent.CreateTask("New task", "", Priority.LOW))
            assertTrue(viewModel.state.value.addTaskState.isSaving)

            viewModel.onIntent(TaskListIntent.DismissAddTaskDialog)
            assertTrue(viewModel.state.value.addTaskState.isOpen)
            assertTrue(viewModel.state.value.addTaskState.isSaving)

            gate.complete(Unit)
            assertEquals(AddTaskUiState(isOpen = false), viewModel.state.value.addTaskState)
        }

    @Test
    fun `toggling a task's done state delegates to the repository`() =
        runTest {
            val repository = FakeTaskRepository(serverTasks = listOf(sampleTask))
            val viewModel = makeViewModel(repository)

            viewModel.onIntent(TaskListIntent.SetTaskDone(sampleTask.id, true))

            assertEquals(1, repository.setDoneCallCount)
            assertEquals(null, viewModel.state.value.actionError)
        }

    @Test
    fun `a failed toggle surfaces the error without touching list content`() =
        runTest {
            val repository =
                FakeTaskRepository(serverTasks = listOf(sampleTask)).apply {
                    nextSetDoneResult = Result.failure(RuntimeException("couldn't update"))
                }
            val viewModel = makeViewModel(repository)

            viewModel.onIntent(TaskListIntent.SetTaskDone(sampleTask.id, true))

            assertEquals("couldn't update", viewModel.state.value.actionError)
            assertEquals(
                TaskListUiState.Content(persistentListOf(sampleTask), isRefreshing = false, error = null),
                viewModel.state.value.uiState,
            )
        }

    @Test
    fun `opening the edit dialog pre-fills it from the tapped task`() =
        runTest {
            val viewModel = makeViewModel(FakeTaskRepository(serverTasks = listOf(sampleTask)))

            viewModel.onIntent(TaskListIntent.OpenEditTaskDialog(sampleTask))

            assertEquals(EditTaskUiState(task = sampleTask), viewModel.state.value.editTaskState)
        }

    @Test
    fun `a successful edit closes the dialog`() =
        runTest {
            val repository = FakeTaskRepository(serverTasks = listOf(sampleTask))
            val viewModel = makeViewModel(repository)
            viewModel.onIntent(TaskListIntent.OpenEditTaskDialog(sampleTask))

            viewModel.onIntent(TaskListIntent.UpdateTask("Edited title", "notes", Priority.HIGH))

            assertEquals(1, repository.updateCallCount)
            assertEquals(EditTaskUiState(), viewModel.state.value.editTaskState)
        }

    @Test
    fun `a failed edit keeps the dialog open with the error shown`() =
        runTest {
            val repository =
                FakeTaskRepository(serverTasks = listOf(sampleTask)).apply {
                    nextUpdateResult = Result.failure(RuntimeException("save failed"))
                }
            val viewModel = makeViewModel(repository)
            viewModel.onIntent(TaskListIntent.OpenEditTaskDialog(sampleTask))

            viewModel.onIntent(TaskListIntent.UpdateTask("Edited title", "notes", Priority.HIGH))

            assertEquals(
                EditTaskUiState(task = sampleTask, isSaving = false, error = "save failed"),
                viewModel.state.value.editTaskState,
            )
        }

    @Test
    fun `dismissing the edit dialog while a save is in flight is ignored`() =
        runTest {
            val gate = CompletableDeferred<Unit>()
            val repository = FakeTaskRepository(serverTasks = listOf(sampleTask)).apply { updateGate = gate }
            val viewModel = makeViewModel(repository)
            viewModel.onIntent(TaskListIntent.OpenEditTaskDialog(sampleTask))

            viewModel.onIntent(TaskListIntent.UpdateTask("Edited title", "notes", Priority.HIGH))
            assertTrue(viewModel.state.value.editTaskState.isSaving)

            viewModel.onIntent(TaskListIntent.DismissEditTaskDialog)
            assertTrue(viewModel.state.value.editTaskState.task != null)
            assertTrue(viewModel.state.value.editTaskState.isSaving)

            gate.complete(Unit)
            assertEquals(EditTaskUiState(), viewModel.state.value.editTaskState)
        }

    @Test
    fun `swiping a task marks it pending-delete without deleting it yet`() =
        runTest {
            val repository = FakeTaskRepository(serverTasks = listOf(sampleTask))
            val viewModel = makeViewModel(repository)

            viewModel.onIntent(TaskListIntent.RequestDelete(sampleTask.id))

            assertEquals(setOf(sampleTask.id), viewModel.state.value.pendingDeleteIds)
            assertEquals(0, repository.deleteCallCount)
        }

    @Test
    fun `swiping a task emits a ShowDeleteSnackbar effect`() =
        runTest {
            val viewModel = makeViewModel(FakeTaskRepository(serverTasks = listOf(sampleTask)))

            viewModel.onIntent(TaskListIntent.RequestDelete(sampleTask.id))

            assertEquals(
                TaskListEffect.ShowDeleteSnackbar(sampleTask.id),
                viewModel.effects.first(),
            )
        }

    @Test
    fun `undo clears the pending-delete mark and never calls delete`() =
        runTest {
            val repository = FakeTaskRepository(serverTasks = listOf(sampleTask))
            val viewModel = makeViewModel(repository)
            viewModel.onIntent(TaskListIntent.RequestDelete(sampleTask.id))

            viewModel.onIntent(TaskListIntent.UndoDelete(sampleTask.id))

            assertEquals(emptySet<Long>(), viewModel.state.value.pendingDeleteIds)
            assertEquals(0, repository.deleteCallCount)
        }

    @Test
    fun `confirming after the undo window expires calls delete and clears the pending mark`() =
        runTest {
            val repository = FakeTaskRepository(serverTasks = listOf(sampleTask))
            val viewModel = makeViewModel(repository)
            viewModel.onIntent(TaskListIntent.RequestDelete(sampleTask.id))

            viewModel.onIntent(TaskListIntent.ConfirmDelete(sampleTask.id))

            assertEquals(1, repository.deleteCallCount)
            assertEquals(emptySet<Long>(), viewModel.state.value.pendingDeleteIds)
            assertEquals(TaskListUiState.Empty, viewModel.state.value.uiState)
        }

    @Test
    fun `a failed delete after the undo window expires restores the task with an error`() =
        runTest {
            val repository =
                FakeTaskRepository(serverTasks = listOf(sampleTask)).apply {
                    nextDeleteResult = Result.failure(RuntimeException("couldn't delete"))
                }
            val viewModel = makeViewModel(repository)
            viewModel.onIntent(TaskListIntent.RequestDelete(sampleTask.id))

            viewModel.onIntent(TaskListIntent.ConfirmDelete(sampleTask.id))

            assertEquals("couldn't delete", viewModel.state.value.actionError)
            assertEquals(emptySet<Long>(), viewModel.state.value.pendingDeleteIds)
            assertEquals(
                TaskListUiState.Content(persistentListOf(sampleTask), isRefreshing = false, error = null),
                viewModel.state.value.uiState,
            )
        }

    @Test
    fun `opening search does not change the visible tasks until a query is typed`() =
        runTest {
            val viewModel = makeViewModel(FakeTaskRepository(serverTasks = listOf(sampleTask)))

            viewModel.onIntent(TaskListIntent.OpenSearch)

            assertTrue(viewModel.state.value.isSearchActive)
            assertEquals(
                TaskListUiState.Content(persistentListOf(sampleTask), isRefreshing = false, error = null),
                viewModel.state.value.uiState,
            )
        }

    @Test
    fun `typing a search query filters the list once the debounce window elapses`() =
        runTest {
            val bread = Task(id = 2, title = "Buy bread", notes = "", priority = Priority.LOW, done = false, createdAt = 0)
            val viewModel = makeViewModel(FakeTaskRepository(serverTasks = listOf(sampleTask, bread)))
            viewModel.onIntent(TaskListIntent.OpenSearch)

            viewModel.onIntent(TaskListIntent.UpdateSearchQuery("bread"))
            assertEquals(2, (viewModel.state.value.uiState as TaskListUiState.Content).tasks.size)

            advanceTimeBy(301)
            advanceUntilIdle()

            assertEquals(
                TaskListUiState.Content(persistentListOf(bread), isRefreshing = false, error = null),
                viewModel.state.value.uiState,
            )
        }

    @Test
    fun `only the final keystroke's query survives rapid typing within the debounce window`() =
        runTest {
            val bread = Task(id = 2, title = "Buy bread", notes = "", priority = Priority.LOW, done = false, createdAt = 0)
            val viewModel = makeViewModel(FakeTaskRepository(serverTasks = listOf(sampleTask, bread)))
            viewModel.onIntent(TaskListIntent.OpenSearch)

            viewModel.onIntent(TaskListIntent.UpdateSearchQuery("b"))
            advanceTimeBy(100)
            viewModel.onIntent(TaskListIntent.UpdateSearchQuery("br"))
            advanceTimeBy(100)
            viewModel.onIntent(TaskListIntent.UpdateSearchQuery("bread"))
            advanceTimeBy(301)
            advanceUntilIdle()

            assertEquals(
                TaskListUiState.Content(persistentListOf(bread), isRefreshing = false, error = null),
                viewModel.state.value.uiState,
            )
        }

    @Test
    fun `closing search clears the query and restores the full list`() =
        runTest {
            val bread = Task(id = 2, title = "Buy bread", notes = "", priority = Priority.LOW, done = false, createdAt = 0)
            val viewModel = makeViewModel(FakeTaskRepository(serverTasks = listOf(sampleTask, bread)))
            viewModel.onIntent(TaskListIntent.OpenSearch)
            viewModel.onIntent(TaskListIntent.UpdateSearchQuery("bread"))
            advanceTimeBy(301)
            advanceUntilIdle()

            viewModel.onIntent(TaskListIntent.CloseSearch)
            advanceUntilIdle()

            assertFalse(viewModel.state.value.isSearchActive)
            assertEquals("", viewModel.state.value.searchQuery)
            assertEquals(2, (viewModel.state.value.uiState as TaskListUiState.Content).tasks.size)
        }

    @Test
    fun `changing sort mode reorders the visible list`() =
        runTest {
            val high = Task(id = 2, title = "High", notes = "", priority = Priority.HIGH, done = false, createdAt = 2)
            val viewModel = makeViewModel(FakeTaskRepository(serverTasks = listOf(sampleTask, high)))
            check((viewModel.state.value.uiState as TaskListUiState.Content).tasks == persistentListOf(sampleTask, high))

            viewModel.onIntent(TaskListIntent.SetSortMode(SortMode.PRIORITY))

            assertEquals(SortMode.PRIORITY, viewModel.state.value.sortMode)
            assertEquals(
                TaskListUiState.Content(persistentListOf(high, sampleTask), isRefreshing = false, error = null),
                viewModel.state.value.uiState,
            )
        }

    @Test
    fun `creating a task with a due date passes it through to the repository`() =
        runTest {
            val repository = FakeTaskRepository()
            val viewModel = makeViewModel(repository)
            viewModel.onIntent(TaskListIntent.OpenAddTaskDialog)
            val dueDate = LocalDate.of(2026, 8, 1)

            viewModel.onIntent(TaskListIntent.CreateTask("New task", "", Priority.LOW, dueDate))

            assertEquals(dueDate, (viewModel.state.value.uiState as TaskListUiState.Content).tasks.first().dueDate)
        }

    @Test
    fun `editing a task's due date passes it through to the repository`() =
        runTest {
            val repository = FakeTaskRepository(serverTasks = listOf(sampleTask))
            val viewModel = makeViewModel(repository)
            viewModel.onIntent(TaskListIntent.OpenEditTaskDialog(sampleTask))
            val dueDate = LocalDate.of(2026, 9, 15)

            viewModel.onIntent(TaskListIntent.UpdateTask("Edited title", "notes", Priority.HIGH, dueDate))

            assertEquals(dueDate, (viewModel.state.value.uiState as TaskListUiState.Content).tasks.first().dueDate)
        }

    @Test
    fun `search, sort, and add-dialog state survive process death via SavedStateHandle`() =
        runTest {
            val handle = SavedStateHandle()
            val original = makeViewModel(FakeTaskRepository(), handle)
            original.onIntent(TaskListIntent.OpenSearch)
            original.onIntent(TaskListIntent.UpdateSearchQuery("bread"))
            original.onIntent(TaskListIntent.SetSortMode(SortMode.PRIORITY))
            original.onIntent(TaskListIntent.OpenAddTaskDialog)

            // A fresh ViewModel backed by the SAME handle simulates the process-death restore
            // path: Android hands the recreated ViewModel the previously-saved handle contents.
            val restored = makeViewModel(FakeTaskRepository(), handle)

            assertTrue(restored.state.value.isSearchActive)
            assertEquals("bread", restored.state.value.searchQuery)
            assertEquals(SortMode.PRIORITY, restored.state.value.sortMode)
            assertTrue(restored.state.value.addTaskState.isOpen)
        }

    @Test
    fun `the edit dialog reopens with the live task once restored from process death`() =
        runTest {
            val handle = SavedStateHandle()
            val repository = FakeTaskRepository(serverTasks = listOf(sampleTask))
            val original = makeViewModel(repository, handle)
            original.onIntent(TaskListIntent.OpenEditTaskDialog(sampleTask))

            val restored = makeViewModel(repository, handle)

            assertEquals(sampleTask, restored.state.value.editTaskState.task)
        }

    @Test
    fun `closing search clears the persisted breadcrumbs too`() =
        runTest {
            val handle = SavedStateHandle()
            val original = makeViewModel(FakeTaskRepository(), handle)
            original.onIntent(TaskListIntent.OpenSearch)
            original.onIntent(TaskListIntent.UpdateSearchQuery("bread"))

            original.onIntent(TaskListIntent.CloseSearch)
            val restored = makeViewModel(FakeTaskRepository(), handle)

            assertFalse(restored.state.value.isSearchActive)
            assertEquals("", restored.state.value.searchQuery)
        }
}
