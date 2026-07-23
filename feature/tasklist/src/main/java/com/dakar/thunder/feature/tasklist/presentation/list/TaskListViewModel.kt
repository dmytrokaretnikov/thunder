package com.dakar.thunder.feature.tasklist.presentation.list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.dakar.thunder.core.domain.model.Priority
import com.dakar.thunder.core.domain.model.Task
import com.dakar.thunder.core.domain.usecase.TaskUseCases
import com.dakar.thunder.core.mvi.MviViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

private const val SEARCH_DEBOUNCE_MS = 300L
private const val KEY_SEARCH_ACTIVE = "search_active"
private const val KEY_SEARCH_QUERY = "search_query"
private const val KEY_SORT_MODE = "sort_mode"
private const val KEY_ADD_DIALOG_OPEN = "add_dialog_open"
private const val KEY_EDITING_TASK_ID = "editing_task_id"

@OptIn(FlowPreview::class)
class TaskListViewModel(
    private val useCases: TaskUseCases,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : MviViewModel<TaskListState, TaskListIntent, TaskListEffect>() {
    // ── Internal reactive state ───────────────────────────────────────────────

    private val isRefreshing = MutableStateFlow(false)
    private val lastError = MutableStateFlow<String?>(null)
    private val hasSuccessfulFetch = MutableStateFlow(false)
    private var refreshJob: Job? = null
    private var createJob: Job? = null
    private var editJob: Job? = null

    /** Base task-list state derived from the repository + refresh/error signals. */
    private val baseUiState: StateFlow<TaskListUiState> =
        combine(
            useCases.observeTasks(),
            isRefreshing,
            lastError,
            hasSuccessfulFetch,
        ) { tasks, refreshing, error, succeeded ->
            taskListUiState(tasks, refreshing, error, succeeded)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, TaskListUiState.Loading)

    private val isSearchActiveMutable = MutableStateFlow(savedStateHandle[KEY_SEARCH_ACTIVE] ?: false)
    private val searchQueryMutable = MutableStateFlow(savedStateHandle[KEY_SEARCH_QUERY] ?: "")
    private val sortModeMutable =
        MutableStateFlow(
            savedStateHandle
                .get<String>(KEY_SORT_MODE)
                ?.let { runCatching { SortMode.valueOf(it) }.getOrNull() }
                ?: SortMode.CREATION,
        )
    private val pendingDeleteIdsMutable = MutableStateFlow<Set<Long>>(emptySet())
    private val addTaskStateMutable =
        MutableStateFlow(
            AddTaskUiState(isOpen = savedStateHandle[KEY_ADD_DIALOG_OPEN] ?: false),
        )
    private val editTaskStateMutable = MutableStateFlow(EditTaskUiState())
    private val actionErrorMutable = MutableStateFlow<String?>(null)

    // No delay while the query is blank (common case after closing search) so the list doesn't
    // lag unnecessarily; only actual search text is debounced.
    private val debouncedSearchQuery =
        searchQueryMutable
            .debounce { if (it.isBlank()) 0L else SEARCH_DEBOUNCE_MS }
            .distinctUntilChanged()

    /** Base state with search filter and sort applied. */
    private val taskListWithFilters: StateFlow<TaskListUiState> =
        combine(baseUiState, debouncedSearchQuery, sortModeMutable) { base, query, mode ->
            applySort(applySearch(base, query), mode)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, TaskListUiState.Loading)

    /**
     * Dialog + error signals packed into a single flow so that the final [state] combine stays
     * within the 5-argument overload limit.
     */
    private val dialogState =
        combine(addTaskStateMutable, editTaskStateMutable, actionErrorMutable) { add, edit, err ->
            Triple(add, edit, err)
        }.stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            Triple(AddTaskUiState(), EditTaskUiState(), null),
        )

    // ── MVI contract ─────────────────────────────────────────────────────────

    override val state: StateFlow<TaskListState> =
        combine(
            taskListWithFilters,
            isSearchActiveMutable,
            searchQueryMutable,
            sortModeMutable,
            pendingDeleteIdsMutable,
        ) { uiState, isSearchActive, searchQuery, sortMode, pendingDeleteIds ->
            TaskListState(
                uiState = uiState,
                isSearchActive = isSearchActive,
                searchQuery = searchQuery,
                sortMode = sortMode,
                pendingDeleteIds = pendingDeleteIds,
            )
        }.combine(dialogState) { partial, (addTask, editTask, actionError) ->
            partial.copy(
                addTaskState = addTask,
                editTaskState = editTask,
                actionError = actionError,
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            TaskListState(
                isSearchActive = savedStateHandle[KEY_SEARCH_ACTIVE] ?: false,
                searchQuery = savedStateHandle[KEY_SEARCH_QUERY] ?: "",
                sortMode =
                    savedStateHandle
                        .get<String>(KEY_SORT_MODE)
                        ?.let { runCatching { SortMode.valueOf(it) }.getOrNull() }
                        ?: SortMode.CREATION,
                addTaskState = AddTaskUiState(isOpen = savedStateHandle[KEY_ADD_DIALOG_OPEN] ?: false),
            ),
        )

    init {
        // Startup strategy: check the current DB snapshot once.
        // • Empty DB  → cold start, fetch seed data from the fake server (shows 2 s loading).
        // • Populated → warm start, use existing DB tasks immediately without hitting the server.
        viewModelScope.launch {
            if (useCases.observeTasks().first().isEmpty()) {
                refresh()
            } else {
                hasSuccessfulFetch.value = true
            }
        }
        // Process-death restore: SavedStateHandle carries only the edited task's id, not the
        // Task itself. Repopulate from live data once it's available.
        val editingTaskId = savedStateHandle.get<Long>(KEY_EDITING_TASK_ID)
        if (editingTaskId != null) {
            viewModelScope.launch {
                val task =
                    baseUiState
                        .filterIsInstance<TaskListUiState.Content>()
                        .first()
                        .tasks
                        .find { it.id == editingTaskId }
                if (task != null) editTaskStateMutable.value = EditTaskUiState(task = task)
            }
        }
    }

    override fun onIntent(intent: TaskListIntent) {
        when (intent) {
            TaskListIntent.OpenSearch -> openSearch()
            TaskListIntent.CloseSearch -> closeSearch()
            is TaskListIntent.UpdateSearchQuery -> updateSearchQuery(intent.query)
            is TaskListIntent.SetSortMode -> setSortMode(intent.mode)
            TaskListIntent.Refresh -> refresh()
            TaskListIntent.OpenAddTaskDialog -> openAddTaskDialog()
            TaskListIntent.DismissAddTaskDialog -> dismissAddTaskDialog()
            is TaskListIntent.CreateTask -> createTask(intent.title, intent.notes, intent.priority, intent.dueDate)
            is TaskListIntent.SetTaskDone -> setTaskDone(intent.taskId, intent.done)
            is TaskListIntent.OpenEditTaskDialog -> openEditTaskDialog(intent.task)
            TaskListIntent.DismissEditTaskDialog -> dismissEditTaskDialog()
            is TaskListIntent.UpdateTask -> updateTask(intent.title, intent.notes, intent.priority, intent.dueDate)
            is TaskListIntent.RequestDelete -> requestDelete(intent.taskId)
            is TaskListIntent.UndoDelete -> undoDelete(intent.taskId)
            is TaskListIntent.ConfirmDelete -> confirmDelete(intent.taskId)
        }
    }

    // ── Private handlers ─────────────────────────────────────────────────────

    private fun openSearch() {
        isSearchActiveMutable.value = true
        savedStateHandle[KEY_SEARCH_ACTIVE] = true
    }

    private fun closeSearch() {
        isSearchActiveMutable.value = false
        searchQueryMutable.value = ""
        savedStateHandle[KEY_SEARCH_ACTIVE] = false
        savedStateHandle[KEY_SEARCH_QUERY] = ""
    }

    private fun updateSearchQuery(query: String) {
        searchQueryMutable.value = query
        savedStateHandle[KEY_SEARCH_QUERY] = query
    }

    private fun setSortMode(mode: SortMode) {
        sortModeMutable.value = mode
        savedStateHandle[KEY_SORT_MODE] = mode.name
    }

    private fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob =
            viewModelScope.launch {
                isRefreshing.value = true
                useCases
                    .refresh()
                    .onSuccess {
                        lastError.value = null
                        hasSuccessfulFetch.value = true
                    }.onFailure { throwable ->
                        lastError.value = throwable.message ?: "Something went wrong"
                    }
                isRefreshing.value = false
            }
    }

    private fun openAddTaskDialog() {
        addTaskStateMutable.value = AddTaskUiState(isOpen = true)
        savedStateHandle[KEY_ADD_DIALOG_OPEN] = true
    }

    private fun dismissAddTaskDialog() {
        if (addTaskStateMutable.value.isSaving) return
        addTaskStateMutable.value = AddTaskUiState(isOpen = false)
        savedStateHandle[KEY_ADD_DIALOG_OPEN] = false
    }

    private fun createTask(
        title: String,
        notes: String,
        priority: Priority,
        dueDate: LocalDate?,
    ) {
        if (createJob?.isActive == true) return
        createJob =
            viewModelScope.launch {
                addTaskStateMutable.value = addTaskStateMutable.value.copy(isSaving = true, error = null)
                useCases
                    .createTask(title, notes, priority, dueDate)
                    .onSuccess {
                        addTaskStateMutable.value = AddTaskUiState(isOpen = false)
                        savedStateHandle[KEY_ADD_DIALOG_OPEN] = false
                    }.onFailure { throwable ->
                        addTaskStateMutable.value =
                            addTaskStateMutable.value.copy(
                                isSaving = false,
                                error = throwable.message ?: "Couldn't save task",
                            )
                    }
            }
    }

    private fun setTaskDone(
        taskId: Long,
        done: Boolean,
    ) {
        viewModelScope.launch {
            useCases
                .setDone(taskId, done)
                .onFailure { throwable ->
                    actionErrorMutable.value = throwable.message ?: "Couldn't update task"
                }
        }
    }

    private fun openEditTaskDialog(task: Task) {
        editTaskStateMutable.value = EditTaskUiState(task = task)
        savedStateHandle[KEY_EDITING_TASK_ID] = task.id
    }

    private fun dismissEditTaskDialog() {
        if (editTaskStateMutable.value.isSaving) return
        editTaskStateMutable.value = EditTaskUiState()
        savedStateHandle[KEY_EDITING_TASK_ID] = null
    }

    private fun updateTask(
        title: String,
        notes: String,
        priority: Priority,
        dueDate: LocalDate?,
    ) {
        val taskId = editTaskStateMutable.value.task?.id ?: return
        if (editJob?.isActive == true) return
        editJob =
            viewModelScope.launch {
                editTaskStateMutable.value = editTaskStateMutable.value.copy(isSaving = true, error = null)
                useCases
                    .updateTask(taskId, title, notes, priority, dueDate)
                    .onSuccess {
                        editTaskStateMutable.value = EditTaskUiState()
                        savedStateHandle[KEY_EDITING_TASK_ID] = null
                    }.onFailure { throwable ->
                        editTaskStateMutable.value =
                            editTaskStateMutable.value.copy(
                                isSaving = false,
                                error = throwable.message ?: "Couldn't save task",
                            )
                    }
            }
    }

    private fun requestDelete(taskId: Long) {
        pendingDeleteIdsMutable.value = pendingDeleteIdsMutable.value + taskId
        sendEffect(TaskListEffect.ShowDeleteSnackbar(taskId))
    }

    private fun undoDelete(taskId: Long) {
        pendingDeleteIdsMutable.value = pendingDeleteIdsMutable.value - taskId
    }

    private fun confirmDelete(taskId: Long) {
        viewModelScope.launch {
            useCases
                .deleteTask(taskId)
                .onFailure { throwable ->
                    actionErrorMutable.value = throwable.message ?: "Couldn't delete task"
                }
            pendingDeleteIdsMutable.value = pendingDeleteIdsMutable.value - taskId
        }
    }
}
