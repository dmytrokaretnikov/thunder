package com.dakar.thunder.feature.tasklist.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class CreateTaskRequest(
    val title: String,
    val notes: String,
    val priority: String,
    val done: Boolean,
    val dueDate: Long? = null,
)
