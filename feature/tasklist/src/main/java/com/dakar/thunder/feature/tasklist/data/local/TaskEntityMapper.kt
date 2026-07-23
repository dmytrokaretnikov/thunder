package com.dakar.thunder.feature.tasklist.data.local

import com.dakar.thunder.core.domain.model.Priority
import com.dakar.thunder.core.domain.model.Task
import java.time.LocalDate

fun TaskEntity.toDomain(): Task =
    Task(
        id = id,
        title = title,
        notes = notes,
        priority = Priority.fromWireValue(priority),
        done = done,
        createdAt = createdAt,
        dueDate = dueDate?.let { LocalDate.ofEpochDay(it) },
    )
