package com.wateri.core.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.wateri.core.data.db.entity.DrinkTypeEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class DrinkTypeDao {
    @Query("SELECT * FROM drink_type ORDER BY orderIndex, id")
    abstract fun observeAll(): Flow<List<DrinkTypeEntity>>

    @Query("SELECT * FROM drink_type WHERE isActive = 1 ORDER BY orderIndex, id")
    abstract fun observeActive(): Flow<List<DrinkTypeEntity>>

    @Query("SELECT * FROM drink_type WHERE id = :id")
    abstract suspend fun get(id: Long): DrinkTypeEntity?

    /** Returns the new row id on insert, -1 when an existing row was updated. */
    @Upsert
    abstract suspend fun upsert(type: DrinkTypeEntity): Long

    @Query("UPDATE drink_type SET isActive = :active WHERE id = :id")
    abstract suspend fun setActive(id: Long, active: Boolean)

    @Query("UPDATE drink_type SET orderIndex = :orderIndex WHERE id = :id")
    abstract suspend fun setOrder(id: Long, orderIndex: Int)

    @Query(
        "SELECT EXISTS(SELECT 1 FROM drink_log WHERE drinkTypeId = :id) OR " +
            "EXISTS(SELECT 1 FROM cup WHERE drinkTypeId = :id)",
    )
    abstract suspend fun isReferenced(id: Long): Boolean

    @Query("DELETE FROM drink_type WHERE id = :id AND isCustom = 1")
    abstract suspend fun deleteCustom(id: Long)

    @Query("UPDATE drink_type SET isArchived = 1, isActive = 0 WHERE id = :id AND isCustom = 1")
    abstract suspend fun archiveCustom(id: Long)

    /** Archives the custom drink [id] when a log or cup points at it, otherwise deletes it; true = archived. */
    @Transaction
    open suspend fun removeCustom(id: Long): Boolean {
        val referenced = isReferenced(id)
        if (referenced) archiveCustom(id) else deleteCustom(id)
        return referenced
    }

    @Transaction
    open suspend fun reorder(idsInOrder: List<Long>) {
        idsInOrder.forEachIndexed { index, id -> setOrder(id, index) }
    }
}
