package com.wateri.core.data.repository

import com.wateri.core.data.db.dao.CupDao
import com.wateri.core.data.mapper.toEntity
import com.wateri.core.data.mapper.toModel
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.model.drink.Cup
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomCupRepository @Inject constructor(private val dao: CupDao) : CupRepository {
    override fun observeActive(): Flow<List<Cup>> = dao.observeActive().map { rows -> rows.map { it.toModel() } }

    override suspend fun getActive(): List<Cup> = dao.getActive().map { it.toModel() }

    override suspend fun get(id: Long): Cup? = dao.get(id)?.toModel()

    /** Id 0 inserts a new cup; any other id replaces that row. */
    override suspend fun upsert(cup: Cup): Long = upsertedId(cup.id, dao.upsert(cup.toEntity()))

    override suspend fun reorder(idsInOrder: List<Long>) = dao.reorder(idsInOrder)

    override suspend fun archive(id: Long) = dao.archive(id)
}

/** `@Upsert` returns -1 when it updated an existing row; the caller's id is the answer then. */
internal fun upsertedId(requestedId: Long, rowId: Long): Long = if (rowId > 0) rowId else requestedId
