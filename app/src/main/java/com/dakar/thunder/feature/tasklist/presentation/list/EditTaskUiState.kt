package com.dakar.thunder.feature.tasklist.presentation.list

import androidx.compose.runtime.Immutable
import com.dakar.thunder.feature.tasklist.domain.model.Task

@Immutable
data class EditTaskUiState(
    val task: Task? = null,
    val isSaving: Boolean = false,
    val error: String? = null,
)
