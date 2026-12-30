package com.wateri.core.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.wateri.core.data.db.entity.CupEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class CupDao {
    @Query("SELECT * FROM cup WHERE isArchived = 0 ORDER BY orderIndex, id")
    abstract fun observeActive(): Flow<List<CupEntity>>

    @Query("SELECT * FROM cup WHERE isArchived = 0 ORDER BY orderIndex, id")
    abstract suspend fun getActive(): List<CupEntity>

    @Query("SELECT * FROM cup WHERE id = :id")
    abstract suspend fun get(id: Long): CupEntity?

    /** Returns the new row id on insert, -1 when an existing row was updated. */
    @Upsert
    abstract suspend fun upsert(cup: CupEntity): Long

    @Query("UPDATE cup SET orderIndex = :orderIndex WHERE id = :id")
    abstract suspend fun setOrder(id: Long, orderIndex: Int)

    @Query("UPDATE cup SET isArchived = 1 WHERE id = :id")
    abstract suspend fun archive(id: Long)

    @Transaction
    open suspend fun reorder(idsInOrder: List<Long>) {
        idsInOrder.forEachIndexed { index, id -> setOrder(id, index) }
    }
}
