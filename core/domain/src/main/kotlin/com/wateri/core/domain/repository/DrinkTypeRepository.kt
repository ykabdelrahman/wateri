package com.wateri.core.domain.repository

import com.wateri.core.model.drink.DrinkType
import kotlinx.coroutines.flow.Flow

/** Catalogue of beverage kinds (seeded + custom). [observeAll] includes archived custom drinks (for history). */
interface DrinkTypeRepository {
    fun observeAll(): Flow<List<DrinkType>>

    fun observeActive(): Flow<List<DrinkType>>

    suspend fun get(id: Long): DrinkType?

    suspend fun upsert(type: DrinkType): Long

    suspend fun setActive(id: Long, active: Boolean)

    suspend fun reorder(idsInOrder: List<Long>)

    /**
     * Removes a custom drink: archived (kept, hidden, inactive) when a log or cup still points at it, deleted
     * otherwise. Seeded drinks are never touched. Returns true when it was archived.
     */
    suspend fun removeCustom(id: Long): Boolean
}
