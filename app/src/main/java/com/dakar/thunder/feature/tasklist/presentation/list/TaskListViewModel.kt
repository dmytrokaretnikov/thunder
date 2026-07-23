package com.dakar.thunder.feature.tasklist.presentation.list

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
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

private const val SEARCH_DEBOUNCE_MS = 300L

@OptIn(FlowPreview::class)
class TaskListViewModel(
    private val repository: TaskRepository,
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

    private val _isSearchActive = MutableStateFlow(false)
    val isSearchActive: StateFlow<Boolean> = _isSearchActive.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // No delay while the query is blank (the common case, e.g. right after closing search) so
    // the list doesn't lag behind unnecessarily; only actual search text gets debounced.
    private val debouncedSearchQuery =
        _searchQuery
            .debounce { if (it.isBlank()) 0L else SEARCH_DEBOUNCE_MS }
            .distinctUntilChanged()

    private val _sortMode = MutableStateFlow(SortMode.CREATION)
    val sortMode: StateFlow<SortMode> = _sortMode.asStateFlow()

    val uiState: StateFlow<TaskListUiState> =
        combine(baseUiState, debouncedSearchQuery, _sortMode) { state, query, mode ->
            applySort(applySearch(state, query), mode)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, TaskListUiState.Loading)

    /** Swiped-away tasks awaiting the Snackbar undo window — hidden in place, never removed from the list. */
    private val _pendingDeleteIds = MutableStateFlow<Set<Long>>(emptySet())
    val pendingDeleteIds: StateFlow<Set<Long>> = _pendingDeleteIds.asStateFlow()

    private val _addTaskState = MutableStateFlow(AddTaskUiState())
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
    }

    fun openSearch() {
        _isSearchActive.value = true
    }

    fun closeSearch() {
        _isSearchActive.value = false
        _searchQuery.value = ""
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortMode(mode: SortMode) {
        _sortMode.value = mode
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
    }

    fun dismissAddTaskDialog() {
        if (_addTaskState.value.isSaving) return
        _addTaskState.value = AddTaskUiState(isOpen = false)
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
    }

    fun dismissEditTaskDialog() {
        if (_editTaskState.value.isSaving) return
        _editTaskState.value = EditTaskUiState()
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
