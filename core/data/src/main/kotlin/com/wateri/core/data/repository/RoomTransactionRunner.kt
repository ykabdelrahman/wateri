package com.wateri.core.data.repository

import androidx.room.withTransaction
import com.wateri.core.data.db.WateriDatabase
import com.wateri.core.domain.repository.TransactionRunner
import javax.inject.Inject

/** [TransactionRunner] over Room: the block's DAO calls share one transaction, rolled back if it throws. */
class RoomTransactionRunner @Inject constructor(private val db: WateriDatabase) : TransactionRunner {
    override suspend fun <T> run(block: suspend () -> T): T = db.withTransaction { block() }
}
