package com.dakar.thunder.feature.tasklist.presentation.list

import androidx.compose.runtime.Immutable

@Immutable
data class AddTaskUiState(
    val isOpen: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
)
