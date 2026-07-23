package com.dakar.thunder.feature.tasklist.domain.model

import androidx.compose.runtime.Immutable
import java.time.LocalDate

@Immutable
data class Task(
    val id: Long,
    val title: String,
    val notes: String,
    val priority: Priority,
    val done: Boolean,
    val createdAt: Long,
    val dueDate: LocalDate? = null,
)
