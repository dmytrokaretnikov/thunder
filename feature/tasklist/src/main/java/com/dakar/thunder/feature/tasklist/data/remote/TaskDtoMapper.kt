package com.dakar.thunder.feature.tasklist.data.remote

import com.dakar.thunder.feature.tasklist.data.local.TaskEntity

fun TaskDto.toEntity(): TaskEntity =
    TaskEntity(
        id = id,
        title = title,
        notes = notes,
        priority = priority,
        done = done,
        createdAt = createdAt,
        dueDate = dueDate,
    )

fun TaskEntity.toDto(): TaskDto =
    TaskDto(
        id = id,
        title = title,
        notes = notes,
        priority = priority,
        done = done,
        createdAt = createdAt,
        dueDate = dueDate,
    )
