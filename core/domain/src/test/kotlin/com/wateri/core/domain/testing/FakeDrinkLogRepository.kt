package com.wateri.core.domain.testing

import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.time.DayWindow
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.unit.Milliliters
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** In-memory [DrinkLogRepository]; archived rows are hidden like the real implementation. */
class FakeDrinkLogRepository(private val dayStartAt: () -> LocalTime = { LocalTime.MIDNIGHT }) : DrinkLogRepository {
    val rows = MutableStateFlow<List<DrinkLog>>(emptyList())
    private var nextId = 1L

    private fun visible() = rows.map { list -> list.filterNot { it.isArchived }.sortedBy { it.loggedAt } }

    override fun observeLogsForDay(day: LocalDate): Flow<List<DrinkLog>> {
        val window = DayWindow.forDay(day, dayStartAt(), TEST_ZONE)
        return visible().map { list -> list.filter { it.loggedAt in window } }
    }

    override fun observeLogsBetween(from: Instant, to: Instant): Flow<List<DrinkLog>> =
        visible().map { list -> list.filter { !it.loggedAt.isBefore(from) && !it.loggedAt.isAfter(to) } }

    override suspend fun lastLoggedAt(): Instant? = visible().first().maxOfOrNull { it.loggedAt }

    override suspend fun totalHydratedForDay(day: LocalDate): Milliliters =
        observeLogsForDay(day).first().fold(Milliliters.ZERO) { sum, log -> sum + log.hydrated }

    override suspend fun get(id: Long): DrinkLog? = rows.value.firstOrNull { it.id == id }

    override suspend fun insert(log: DrinkLog): Long {
        val id = if (log.id == 0L) nextId++ else log.id.also { nextId = maxOf(nextId, it + 1) }
        rows.value = rows.value.filterNot { it.id == id } + log.copy(id = id)
        return id
    }

    override suspend fun update(log: DrinkLog) {
        rows.value = rows.value.map { if (it.id == log.id) log else it }
    }

    override suspend fun archive(id: Long) {
        rows.value = rows.value.map { if (it.id == id) it.copy(isArchived = true) else it }
    }

    override suspend fun deleteAll() {
        rows.value = emptyList()
    }
}
