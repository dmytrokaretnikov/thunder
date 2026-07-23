package com.dakar.thunder.feature.tasklist.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dakar.thunder.feature.tasklist.domain.model.Priority
import com.dakar.thunder.feature.tasklist.domain.model.Task
import com.dakar.thunder.feature.tasklist.domain.repository.TaskRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskListViewModel(
    private val repository: TaskRepository,
) : ViewModel() {
    private val isRefreshing = MutableStateFlow(false)
    private val lastError = MutableStateFlow<String?>(null)
    private val hasSuccessfulFetch = MutableStateFlow(false)
    private var refreshJob: Job? = null

    val uiState: StateFlow<TaskListUiState> =
        combine(
            repository.observeTasks(),
            isRefreshing,
            lastError,
            hasSuccessfulFetch,
        ) { tasks, refreshing, error, succeeded ->
            taskListUiState(tasks, refreshing, error, succeeded)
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
    ) {
        if (createJob?.isActive == true) return
        createJob =
            viewModelScope.launch {
                _addTaskState.value = _addTaskState.value.copy(isSaving = true, error = null)
                repository
                    .create(title, notes, priority)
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
    ) {
        val taskId = _editTaskState.value.task?.id ?: return
        if (editJob?.isActive == true) return
        editJob =
            viewModelScope.launch {
                _editTaskState.value = _editTaskState.value.copy(isSaving = true, error = null)
                repository
                    .update(taskId, title, notes, priority)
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
