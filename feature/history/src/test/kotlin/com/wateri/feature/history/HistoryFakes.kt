package com.wateri.feature.history

import com.wateri.core.domain.profile.ProfileDefaults
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.DrinkTypeRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.drink.DrinkLogSource
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.Milliliters
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

const val WATER = 1L
const val COFFEE = 2L
const val JUICE = 3L

val GOAL = Milliliters(2_000.0)

fun drinkType(id: Long, name: String, active: Boolean = true) = DrinkType(
    id = id,
    name = name,
    icon = name.lowercase(),
    colorHex = "#3498db",
    hydrationFactor = HydrationFactor.WATER,
    caffeineMgPer100ml = 0.0,
    isActive = active,
    orderIndex = id.toInt(),
    isCustom = false,
)

val TYPES = listOf(drinkType(WATER, "Water"), drinkType(COFFEE, "Coffee"), drinkType(JUICE, "Juice", active = false))

fun log(id: Long, at: String, ml: Double, type: Long = WATER, archived: Boolean = false) = DrinkLog(
    id = id,
    loggedAt = Instant.parse(at),
    volume = Milliliters(ml),
    hydrated = Milliliters(ml),
    drinkTypeId = type,
    cupName = "Cup $id",
    cupIcon = "glass",
    cupColorHex = "#3498db",
    hydrationFactor = HydrationFactor.WATER,
    source = DrinkLogSource.APP,
    isArchived = archived,
)

class FakeDrinkLogRepository(initial: List<DrinkLog> = emptyList()) : DrinkLogRepository {
    val rows = MutableStateFlow(initial)

    override fun observeLogsForDay(day: LocalDate): Flow<List<DrinkLog>> = error("unused")

    override fun observeLogsBetween(from: Instant, to: Instant): Flow<List<DrinkLog>> = rows.map { list ->
        list.filter { !it.isArchived && !it.loggedAt.isBefore(from) && !it.loggedAt.isAfter(to) }
    }

    override suspend fun lastLoggedAt(): Instant? = rows.value.maxOfOrNull { it.loggedAt }

    override suspend fun totalHydratedForDay(day: LocalDate): Milliliters = error("unused")

    override suspend fun get(id: Long): DrinkLog? = rows.value.firstOrNull { it.id == id }

    override suspend fun insert(log: DrinkLog): Long = log.id.also { rows.value = rows.value + log }

    override suspend fun update(log: DrinkLog) = Unit

    override suspend fun archive(id: Long) = Unit

    override suspend fun deleteAll() = Unit
}

class FakeDrinkTypeRepository(initial: List<DrinkType> = TYPES) : DrinkTypeRepository {
    private val rows = MutableStateFlow(initial)

    override fun observeAll(): Flow<List<DrinkType>> = rows

    override fun observeActive(): Flow<List<DrinkType>> = rows.map { list -> list.filter { it.isActive } }

    override suspend fun get(id: Long): DrinkType? = rows.value.firstOrNull { it.id == id }

    override suspend fun upsert(type: DrinkType): Long = type.id

    override suspend fun setActive(id: Long, active: Boolean) = Unit

    override suspend fun reorder(idsInOrder: List<Long>) = Unit

    override suspend fun removeCustom(id: Long): Boolean = false
}

class FakeProfileRepository(initial: Profile = ProfileDefaults.PROFILE.copy(goal = GOAL)) : ProfileRepository {
    val state = MutableStateFlow(initial)

    override fun observe(): Flow<Profile> = state

    override suspend fun get(): Profile = state.value

    override suspend fun update(transform: (Profile) -> Profile) {
        state.value = transform(state.value)
    }
}

class FakeSettingsRepository(initial: AppSettings = AppSettings()) : SettingsRepository {
    val state = MutableStateFlow(initial)

    override fun observe(): Flow<AppSettings> = state

    override suspend fun get(): AppSettings = state.value

    override suspend fun update(transform: (AppSettings) -> AppSettings) {
        state.value = transform(state.value)
    }
}
