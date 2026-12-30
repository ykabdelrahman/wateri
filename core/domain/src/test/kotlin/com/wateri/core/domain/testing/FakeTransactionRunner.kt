package com.wateri.core.domain.testing

import com.wateri.core.domain.repository.TransactionRunner
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Emulates a database transaction over the fakes' [tables]: when the block throws, every table goes back to the
 * value it had before, as Room's rollback would.
 */
class FakeTransactionRunner(private vararg val tables: MutableStateFlow<*>) : TransactionRunner {
    var runs = 0
        private set

    override suspend fun <T> run(block: suspend () -> T): T {
        runs++
        val before = tables.map { it.value }
        try {
            return block()
        } catch (e: Throwable) {
            tables.forEachIndexed { index, table ->
                @Suppress("UNCHECKED_CAST")
                (table as MutableStateFlow<Any?>).value = before[index]
            }
            throw e
        }
    }
}
