package com.dakar.thunder.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.dakar.thunder.feature.tasklist.data.local.TaskDao
import com.dakar.thunder.feature.tasklist.data.local.TaskEntity

@Database(entities = [TaskEntity::class], version = 1)
abstract class ThunderDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}
