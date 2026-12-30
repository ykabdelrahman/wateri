package com.wateri.core.domain.repository

import com.wateri.core.model.drink.Cup
import kotlinx.coroutines.flow.Flow

/** The user's quick-log presets ("My Cups"), ordered by `Cup.orderIndex`. */
interface CupRepository {
    fun observeActive(): Flow<List<Cup>>

    suspend fun getActive(): List<Cup>

    suspend fun get(id: Long): Cup?

    suspend fun upsert(cup: Cup): Long

    suspend fun reorder(idsInOrder: List<Long>)

    suspend fun archive(id: Long)
}
