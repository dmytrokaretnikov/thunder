package com.dakar.thunder.feature.tasklist.data.local

import com.dakar.thunder.feature.tasklist.domain.model.Priority
import com.dakar.thunder.feature.tasklist.domain.model.Task

fun TaskEntity.toDomain(): Task =
    Task(
        id = id,
        title = title,
        notes = notes,
        priority = Priority.fromWireValue(priority),
        done = done,
        createdAt = createdAt,
    )
