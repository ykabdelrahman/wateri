package com.wateri.core.domain.repository

import com.wateri.core.model.achievement.Achievement
import kotlinx.coroutines.flow.Flow

/** Unlock state and progress for every `AchievementId`. */
interface AchievementRepository {
    fun observeAll(): Flow<List<Achievement>>

    suspend fun getAll(): List<Achievement>

    suspend fun upsert(achievement: Achievement)
}
