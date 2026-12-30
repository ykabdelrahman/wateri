package com.wateri.core.domain.repository

/**
 * Runs repository writes as one database transaction: every write in [run]'s block lands, or (when it throws)
 * none does. Only the database-backed repositories (logs, cups, drink types, static reminders, achievements) take
 * part; profile and settings live in DataStore and must be written after the block returned.
 */
interface TransactionRunner {
    suspend fun <T> run(block: suspend () -> T): T
}
