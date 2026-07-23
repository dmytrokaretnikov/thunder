package com.dakar.thunder.feature.tasklist.presentation.list

import com.dakar.thunder.feature.tasklist.domain.model.Task

data class EditTaskUiState(
    val task: Task? = null,
    val isSaving: Boolean = false,
    val error: String? = null,
)
