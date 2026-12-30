package com.wateri.core.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.wateri.core.data.db.entity.AchievementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievement")
    fun observeAll(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievement")
    suspend fun getAll(): List<AchievementEntity>

    @Upsert
    suspend fun upsert(achievement: AchievementEntity)
}
