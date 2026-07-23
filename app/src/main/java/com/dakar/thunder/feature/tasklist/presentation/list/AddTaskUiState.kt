package com.dakar.thunder.feature.tasklist.presentation.list

data class AddTaskUiState(
    val isOpen: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
)
