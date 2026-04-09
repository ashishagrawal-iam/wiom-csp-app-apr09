package com.wiom.csp.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.wiom.csp.core.database.dao.PendingActionDao
import com.wiom.csp.core.database.dao.TaskDao
import com.wiom.csp.core.database.entity.PendingActionEntity
import com.wiom.csp.core.database.entity.TaskEntity

@Database(
    entities = [
        TaskEntity::class,
        PendingActionEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun pendingActionDao(): PendingActionDao
}
