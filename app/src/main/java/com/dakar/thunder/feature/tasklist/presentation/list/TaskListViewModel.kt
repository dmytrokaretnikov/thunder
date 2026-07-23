package com.dakar.thunder.feature.tasklist.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dakar.thunder.feature.tasklist.domain.repository.TaskRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskListViewModel(private val repository: TaskRepository) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val lastError = MutableStateFlow<String?>(null)
    private val hasSuccessfulFetch = MutableStateFlow(false)
    private var refreshJob: Job? = null

    val uiState: StateFlow<TaskListUiState> = combine(
        repository.observeTasks(),
        isRefreshing,
        lastError,
        hasSuccessfulFetch,
    ) { tasks, refreshing, error, succeeded ->
        taskListUiState(tasks, refreshing, error, succeeded)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, TaskListUiState.Loading)

    init {
        refresh()
    }

    fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            isRefreshing.value = true
            repository.refresh()
                .onSuccess {
                    lastError.value = null
                    hasSuccessfulFetch.value = true
                }
                .onFailure { throwable ->
                    lastError.value = throwable.message ?: "Something went wrong"
                }
            isRefreshing.value = false
        }
    }
}
