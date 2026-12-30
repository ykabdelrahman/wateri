package com.wateri.feature.achievements

import com.wateri.core.domain.profile.ProfileDefaults
import com.wateri.core.domain.repository.AchievementRepository
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.domain.time.DayWindow
import com.wateri.core.model.achievement.Achievement
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.drink.DrinkLogSource
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.Milliliters
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

val GOAL = Milliliters(2_000.0)

fun log(id: Long, at: String, ml: Double, type: Long = 1L) = DrinkLog(
    id = id,
    loggedAt = Instant.parse(at),
    volume = Milliliters(ml),
    hydrated = Milliliters(ml),
    drinkTypeId = type,
    cupName = "Cup",
    cupIcon = "glass",
    cupColorHex = "#3498db",
    hydrationFactor = HydrationFactor.WATER,
    source = DrinkLogSource.APP,
)

class FakeDrinkLogRepository(initial: List<DrinkLog> = emptyList()) : DrinkLogRepository {
    val rows = MutableStateFlow(initial)

    override fun observeLogsForDay(day: LocalDate): Flow<List<DrinkLog>> {
        val window = DayWindow.forDay(day, LocalTime.MIDNIGHT, ZoneOffset.UTC)
        return rows.map { list -> list.filter { it.loggedAt in window } }
    }

    override fun observeLogsBetween(from: Instant, to: Instant): Flow<List<DrinkLog>> =
        rows.map { list -> list.filter { !it.loggedAt.isBefore(from) && !it.loggedAt.isAfter(to) } }

    override suspend fun lastLoggedAt(): Instant? = rows.value.maxOfOrNull { it.loggedAt }

    override suspend fun totalHydratedForDay(day: LocalDate): Milliliters = error("unused")

    override suspend fun get(id: Long): DrinkLog? = null

    override suspend fun insert(log: DrinkLog): Long = log.id

    override suspend fun update(log: DrinkLog) = Unit

    override suspend fun archive(id: Long) = Unit

    override suspend fun deleteAll() = Unit
}

class FakeAchievementRepository(initial: List<Achievement> = emptyList()) : AchievementRepository {
    private val rows = MutableStateFlow(initial.associateBy { it.id })

    override fun observeAll(): Flow<List<Achievement>> = rows.map { all(it) }

    override suspend fun getAll(): List<Achievement> = all(rows.value)

    override suspend fun upsert(achievement: Achievement) {
        rows.value = rows.value + (achievement.id to achievement)
    }

    private fun all(map: Map<AchievementId, Achievement>) = AchievementId.entries.map { map[it] ?: Achievement(it) }
}

class FakeProfileRepository(initial: Profile = ProfileDefaults.PROFILE.copy(goal = GOAL)) : ProfileRepository {
    private val state = MutableStateFlow(initial)

    override fun observe(): Flow<Profile> = state

    override suspend fun get(): Profile = state.value

    override suspend fun update(transform: (Profile) -> Profile) {
        state.value = transform(state.value)
    }
}

class FakeSettingsRepository(initial: AppSettings = AppSettings()) : SettingsRepository {
    private val state = MutableStateFlow(initial)

    override fun observe(): Flow<AppSettings> = state

    override suspend fun get(): AppSettings = state.value

    override suspend fun update(transform: (AppSettings) -> AppSettings) {
        state.value = transform(state.value)
    }
}

class FakeCupRepository : CupRepository {
    override fun observeActive(): Flow<List<Cup>> = MutableStateFlow(emptyList())

    override suspend fun getActive(): List<Cup> = emptyList()

    override suspend fun get(id: Long): Cup? = null

    override suspend fun upsert(cup: Cup): Long = cup.id

    override suspend fun reorder(idsInOrder: List<Long>) = Unit

    override suspend fun archive(id: Long) = Unit
}
