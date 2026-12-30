package com.wateri.core.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.wateri.core.data.db.entity.DrinkLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DrinkLogDao {
    /** Non-archived logs with `from <= loggedAt <= to` (epoch millis), oldest first. */
    @Query("SELECT * FROM drink_log WHERE isArchived = 0 AND loggedAt BETWEEN :from AND :to ORDER BY loggedAt, id")
    fun observeBetween(from: Long, to: Long): Flow<List<DrinkLogEntity>>

    @Query("SELECT MAX(loggedAt) FROM drink_log WHERE isArchived = 0")
    suspend fun lastLoggedAt(): Long?

    @Query("SELECT COALESCE(SUM(hydratedMl), 0) FROM drink_log WHERE isArchived = 0 AND loggedAt BETWEEN :from AND :to")
    suspend fun sumHydratedBetween(from: Long, to: Long): Double

    /** Any row by id, archived or not. */
    @Query("SELECT * FROM drink_log WHERE id = :id")
    suspend fun get(id: Long): DrinkLogEntity?

    @Insert
    suspend fun insert(log: DrinkLogEntity): Long

    @Update
    suspend fun update(log: DrinkLogEntity)

    @Query("UPDATE drink_log SET isArchived = 1 WHERE id = :id")
    suspend fun archive(id: Long)

    @Query("DELETE FROM drink_log")
    suspend fun deleteAll()
}
