package com.wateri.core.domain.repository

import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.unit.Milliliters
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

/** Drink history. "Day" boundaries respect `Profile.dayStartAt`; archived rows are excluded unless stated. */
interface DrinkLogRepository {
    fun observeLogsForDay(day: LocalDate): Flow<List<DrinkLog>>

    fun observeLogsBetween(from: Instant, to: Instant): Flow<List<DrinkLog>>

    /** Newest non-archived entry time, or null when nothing was ever logged. */
    suspend fun lastLoggedAt(): Instant?

    suspend fun totalHydratedForDay(day: LocalDate): Milliliters

    /** One entry by id, archived or not; null when it does not exist. */
    suspend fun get(id: Long): DrinkLog?

    suspend fun insert(log: DrinkLog): Long

    suspend fun update(log: DrinkLog)

    suspend fun archive(id: Long)

    suspend fun deleteAll()
}
