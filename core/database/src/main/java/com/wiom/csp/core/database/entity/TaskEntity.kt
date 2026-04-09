package com.wiom.csp.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "task_type") val taskType: String,
    @ColumnInfo(name = "current_state") val currentState: String,
    @ColumnInfo(name = "raw_json") val rawJson: String = "",
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis(),
)
