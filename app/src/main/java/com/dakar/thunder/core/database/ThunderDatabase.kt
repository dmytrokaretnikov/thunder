package com.dakar.thunder.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.dakar.thunder.feature.tasklist.data.local.TaskDao
import com.dakar.thunder.feature.tasklist.data.local.TaskEntity

@Database(entities = [TaskEntity::class], version = 2)
abstract class ThunderDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}

val MIGRATION_1_2 =
    object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE tasks ADD COLUMN dueDate INTEGER")
        }
    }
