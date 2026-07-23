package com.dakar.thunder.feature.tasklist.domain.model

data class Task(
    val id: Long,
    val title: String,
    val notes: String,
    val priority: Priority,
    val done: Boolean,
    val createdAt: Long,
)
