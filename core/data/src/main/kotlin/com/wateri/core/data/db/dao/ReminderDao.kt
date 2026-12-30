package com.wateri.core.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.wateri.core.data.db.entity.ReminderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminder ORDER BY timeOfDaySeconds, id")
    fun observeAll(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminder ORDER BY timeOfDaySeconds, id")
    suspend fun getAll(): List<ReminderEntity>

    /** Returns the new row id on insert, -1 when an existing row was updated. */
    @Upsert
    suspend fun upsert(reminder: ReminderEntity): Long

    @Query("DELETE FROM reminder WHERE id = :id")
    suspend fun delete(id: Long)
}
