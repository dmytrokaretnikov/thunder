package com.dakar.thunder.feature.tasklist.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val notes: String,
    val priority: String,
    val done: Boolean,
    val createdAt: Long,
)
