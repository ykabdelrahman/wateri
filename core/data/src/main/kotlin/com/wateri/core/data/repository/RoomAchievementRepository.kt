package com.wateri.core.data.repository

import com.wateri.core.data.db.dao.AchievementDao
import com.wateri.core.data.db.entity.AchievementEntity
import com.wateri.core.data.mapper.toEntity
import com.wateri.core.data.mapper.toModelOrNull
import com.wateri.core.domain.repository.AchievementRepository
import com.wateri.core.model.achievement.Achievement
import com.wateri.core.model.achievement.AchievementId
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Always returns one entry per [AchievementId] (locked, 0 progress when never stored), in enum order. */
class RoomAchievementRepository @Inject constructor(private val dao: AchievementDao) : AchievementRepository {
    override fun observeAll(): Flow<List<Achievement>> = dao.observeAll().map(::complete)

    override suspend fun getAll(): List<Achievement> = complete(dao.getAll())

    override suspend fun upsert(achievement: Achievement) = dao.upsert(achievement.toEntity())

    companion object {
        internal fun complete(rows: List<AchievementEntity>): List<Achievement> {
            val stored = rows.mapNotNull { it.toModelOrNull() }.associateBy { it.id }
            return AchievementId.entries.map { stored[it] ?: Achievement(it) }
        }
    }
}
