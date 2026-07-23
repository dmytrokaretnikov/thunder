package com.dakar.thunder.feature.tasklist.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class TaskDto(
    val id: Long,
    val title: String,
    val notes: String,
    val priority: String,
    val done: Boolean,
    val createdAt: Long,
    /** Epoch day, not epoch millis — see [com.dakar.thunder.feature.tasklist.data.local.TaskEntity.dueDate]. */
    val dueDate: Long? = null,
)
