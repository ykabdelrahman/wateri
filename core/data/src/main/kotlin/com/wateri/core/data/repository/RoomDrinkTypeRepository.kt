package com.wateri.core.data.repository

import com.wateri.core.data.db.dao.DrinkTypeDao
import com.wateri.core.data.mapper.toEntity
import com.wateri.core.data.mapper.toModel
import com.wateri.core.domain.repository.DrinkTypeRepository
import com.wateri.core.model.drink.DrinkType
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomDrinkTypeRepository @Inject constructor(private val dao: DrinkTypeDao) : DrinkTypeRepository {
    override fun observeAll(): Flow<List<DrinkType>> = dao.observeAll().map { rows -> rows.map { it.toModel() } }

    override fun observeActive(): Flow<List<DrinkType>> = dao.observeActive().map { rows -> rows.map { it.toModel() } }

    override suspend fun get(id: Long): DrinkType? = dao.get(id)?.toModel()

    override suspend fun upsert(type: DrinkType): Long = upsertedId(type.id, dao.upsert(type.toEntity()))

    override suspend fun setActive(id: Long, active: Boolean) = dao.setActive(id, active)

    override suspend fun reorder(idsInOrder: List<Long>) = dao.reorder(idsInOrder)

    override suspend fun removeCustom(id: Long): Boolean = dao.removeCustom(id)
}
