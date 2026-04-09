package com.wiom.csp.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.wiom.csp.core.database.entity.PendingActionEntity

@Dao
interface PendingActionDao {
    @Insert
    suspend fun insert(action: PendingActionEntity)

    @Query("SELECT * FROM pending_actions ORDER BY created_at ASC")
    suspend fun getAll(): List<PendingActionEntity>

    @Query("DELETE FROM pending_actions WHERE id = :actionId")
    suspend fun deleteById(actionId: Long)
}
