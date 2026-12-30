package com.wateri.core.data.repository

import com.wateri.core.data.db.dao.DrinkLogDao
import com.wateri.core.data.mapper.toEntity
import com.wateri.core.data.mapper.toModel
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.time.DayWindow
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.unit.Milliliters
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

/** Room-backed history. Day queries follow the profile's `dayStartAt`; ranges are inclusive at both ends. */
class RoomDrinkLogRepository @Inject constructor(
    private val dao: DrinkLogDao,
    private val profiles: ProfileRepository,
    private val clock: Clock,
) : DrinkLogRepository {
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeLogsForDay(day: LocalDate): Flow<List<DrinkLog>> = profiles.observe()
        .map { it.dayStartAt }
        .distinctUntilChanged()
        .flatMapLatest { dayStartAt ->
            val window = DayWindow.forDay(day, dayStartAt, clock.zone)
            observeLogsBetween(window.start, window.endInclusive)
        }

    override fun observeLogsBetween(from: Instant, to: Instant): Flow<List<DrinkLog>> =
        dao.observeBetween(from.toEpochMilli(), to.toEpochMilli()).map { rows -> rows.map { it.toModel() } }

    override suspend fun lastLoggedAt(): Instant? = dao.lastLoggedAt()?.let(Instant::ofEpochMilli)

    override suspend fun totalHydratedForDay(day: LocalDate): Milliliters {
        val window = DayWindow.forDay(day, profiles.get().dayStartAt, clock.zone)
        return Milliliters(dao.sumHydratedBetween(window.start.toEpochMilli(), window.endInclusive.toEpochMilli()))
    }

    override suspend fun get(id: Long): DrinkLog? = dao.get(id)?.toModel()

    override suspend fun insert(log: DrinkLog): Long = dao.insert(log.toEntity())

    override suspend fun update(log: DrinkLog) = dao.update(log.toEntity())

    override suspend fun archive(id: Long) = dao.archive(id)

    override suspend fun deleteAll() = dao.deleteAll()
}
