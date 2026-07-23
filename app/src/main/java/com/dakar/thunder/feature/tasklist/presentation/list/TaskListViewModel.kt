package com.dakar.thunder.feature.tasklist.presentation.list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dakar.thunder.feature.tasklist.domain.model.Priority
import com.dakar.thunder.feature.tasklist.domain.model.Task
import com.dakar.thunder.feature.tasklist.domain.repository.TaskRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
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
    private val repository: TaskRepository,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : ViewModel() {
    private val isRefreshing = MutableStateFlow(false)
    private val lastError = MutableStateFlow<String?>(null)
    private val hasSuccessfulFetch = MutableStateFlow(false)
    private var refreshJob: Job? = null

    private val baseUiState: StateFlow<TaskListUiState> =
        combine(
            repository.observeTasks(),
            isRefreshing,
            lastError,
            hasSuccessfulFetch,
        ) { tasks, refreshing, error, succeeded ->
            taskListUiState(tasks, refreshing, error, succeeded)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, TaskListUiState.Loading)

    private val _isSearchActive = MutableStateFlow(savedStateHandle[KEY_SEARCH_ACTIVE] ?: false)
    val isSearchActive: StateFlow<Boolean> = _isSearchActive.asStateFlow()

    private val _searchQuery = MutableStateFlow(savedStateHandle[KEY_SEARCH_QUERY] ?: "")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // No delay while the query is blank (the common case, e.g. right after closing search) so
    // the list doesn't lag behind unnecessarily; only actual search text gets debounced.
    private val debouncedSearchQuery =
        _searchQuery
            .debounce { if (it.isBlank()) 0L else SEARCH_DEBOUNCE_MS }
            .distinctUntilChanged()

    private val _sortMode =
        MutableStateFlow(
            savedStateHandle.get<String>(KEY_SORT_MODE)?.let { runCatching { SortMode.valueOf(it) }.getOrNull() }
                ?: SortMode.CREATION,
        )
    val sortMode: StateFlow<SortMode> = _sortMode.asStateFlow()

    val uiState: StateFlow<TaskListUiState> =
        combine(baseUiState, debouncedSearchQuery, _sortMode) { state, query, mode ->
            applySort(applySearch(state, query), mode)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, TaskListUiState.Loading)

    /** Swiped-away tasks awaiting the Snackbar undo window — hidden in place, never removed from the list. */
    private val _pendingDeleteIds = MutableStateFlow<Set<Long>>(emptySet())
    val pendingDeleteIds: StateFlow<Set<Long>> = _pendingDeleteIds.asStateFlow()

    private val _addTaskState = MutableStateFlow(AddTaskUiState(isOpen = savedStateHandle[KEY_ADD_DIALOG_OPEN] ?: false))
    val addTaskState: StateFlow<AddTaskUiState> = _addTaskState.asStateFlow()
    private var createJob: Job? = null

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    private val _editTaskState = MutableStateFlow(EditTaskUiState())
    val editTaskState: StateFlow<EditTaskUiState> = _editTaskState.asStateFlow()
    private var editJob: Job? = null

    private val _deleteRequests = Channel<Long>(Channel.BUFFERED)

    /**
     * One-shot events, not state — plain [Flow] rather than [StateFlow] so each swipe is
     * delivered to the collector exactly once instead of being replayed as a "current value".
     * One delete-undo Snackbar at a time, in swipe order — collect and resolve via [undoDelete]/[confirmDelete].
     */
    val deleteRequests: Flow<Long> = _deleteRequests.receiveAsFlow()

    init {
        refresh()
        // Process-death restore: SavedStateHandle only carries the edited task's id, not the
        // Task itself, so the edit dialog is repopulated from the (possibly newer) live data
        // once it's available, rather than from a stale snapshot.
        val editingTaskId = savedStateHandle.get<Long>(KEY_EDITING_TASK_ID)
        if (editingTaskId != null) {
            viewModelScope.launch {
                val task =
                    baseUiState
                        .filterIsInstance<TaskListUiState.Content>()
                        .first()
                        .tasks
                        .find { it.id == editingTaskId }
                if (task != null) _editTaskState.value = EditTaskUiState(task = task)
            }
        }
    }

    fun openSearch() {
        _isSearchActive.value = true
        savedStateHandle[KEY_SEARCH_ACTIVE] = true
    }

    fun closeSearch() {
        _isSearchActive.value = false
        _searchQuery.value = ""
        savedStateHandle[KEY_SEARCH_ACTIVE] = false
        savedStateHandle[KEY_SEARCH_QUERY] = ""
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        savedStateHandle[KEY_SEARCH_QUERY] = query
    }

    fun setSortMode(mode: SortMode) {
        _sortMode.value = mode
        savedStateHandle[KEY_SORT_MODE] = mode.name
    }

    fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob =
            viewModelScope.launch {
                isRefreshing.value = true
                repository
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

    fun openAddTaskDialog() {
        _addTaskState.value = AddTaskUiState(isOpen = true)
        savedStateHandle[KEY_ADD_DIALOG_OPEN] = true
    }

    fun dismissAddTaskDialog() {
        if (_addTaskState.value.isSaving) return
        _addTaskState.value = AddTaskUiState(isOpen = false)
        savedStateHandle[KEY_ADD_DIALOG_OPEN] = false
    }

    fun createTask(
        title: String,
        notes: String,
        priority: Priority,
        dueDate: LocalDate? = null,
    ) {
        if (createJob?.isActive == true) return
        createJob =
            viewModelScope.launch {
                _addTaskState.value = _addTaskState.value.copy(isSaving = true, error = null)
                repository
                    .create(title, notes, priority, dueDate)
                    .onSuccess {
                        _addTaskState.value = AddTaskUiState(isOpen = false)
                        savedStateHandle[KEY_ADD_DIALOG_OPEN] = false
                    }.onFailure { throwable ->
                        _addTaskState.value =
                            _addTaskState.value.copy(
                                isSaving = false,
                                error = throwable.message ?: "Couldn't save task",
                            )
                    }
            }
    }

    fun setTaskDone(
        taskId: Long,
        done: Boolean,
    ) {
        viewModelScope.launch {
            repository
                .setDone(taskId, done)
                .onFailure { throwable ->
                    _actionError.value = throwable.message ?: "Couldn't update task"
                }
        }
    }

    fun openEditTaskDialog(task: Task) {
        _editTaskState.value = EditTaskUiState(task = task)
        savedStateHandle[KEY_EDITING_TASK_ID] = task.id
    }

    fun dismissEditTaskDialog() {
        if (_editTaskState.value.isSaving) return
        _editTaskState.value = EditTaskUiState()
        savedStateHandle[KEY_EDITING_TASK_ID] = null
    }

    fun updateTask(
        title: String,
        notes: String,
        priority: Priority,
        dueDate: LocalDate? = null,
    ) {
        val taskId = _editTaskState.value.task?.id ?: return
        if (editJob?.isActive == true) return
        editJob =
            viewModelScope.launch {
                _editTaskState.value = _editTaskState.value.copy(isSaving = true, error = null)
                repository
                    .update(taskId, title, notes, priority, dueDate)
                    .onSuccess {
                        _editTaskState.value = EditTaskUiState()
                        savedStateHandle[KEY_EDITING_TASK_ID] = null
                    }.onFailure { throwable ->
                        _editTaskState.value =
                            _editTaskState.value.copy(
                                isSaving = false,
                                error = throwable.message ?: "Couldn't save task",
                            )
                    }
            }
    }

    fun requestDelete(taskId: Long) {
        _pendingDeleteIds.value = _pendingDeleteIds.value + taskId
        _deleteRequests.trySend(taskId)
    }

    fun undoDelete(taskId: Long) {
        _pendingDeleteIds.value = _pendingDeleteIds.value - taskId
    }

    fun confirmDelete(taskId: Long) {
        viewModelScope.launch {
            repository
                .delete(taskId)
                .onFailure { throwable ->
                    _actionError.value = throwable.message ?: "Couldn't delete task"
                }
            _pendingDeleteIds.value = _pendingDeleteIds.value - taskId
        }
    }
}
