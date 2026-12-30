package com.wateri.feature.home

import com.wateri.core.domain.profile.ProfileDefaults
import com.wateri.core.domain.reminder.ReminderHealth
import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.domain.repository.AchievementRepository
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.DrinkTypeRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.domain.time.DayWindow
import com.wateri.core.model.achievement.Achievement
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.Milliliters
import com.wateri.feature.home.banner.BannerDismissal
import com.wateri.feature.home.banner.BannerDismissals
import com.wateri.feature.home.banner.ReminderHealthSource
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class FakeDrinkLogRepository : DrinkLogRepository {
    val rows = MutableStateFlow<List<DrinkLog>>(emptyList())
    private var nextId = 1L
    private fun visible() = rows.map { list -> list.filterNot { it.isArchived }.sortedBy { it.loggedAt } }

    override fun observeLogsForDay(day: LocalDate): Flow<List<DrinkLog>> {
        val window = DayWindow.forDay(day, java.time.LocalTime.MIDNIGHT, ZoneOffset.UTC)
        return visible().map { list -> list.filter { it.loggedAt in window } }
    }

    override fun observeLogsBetween(from: Instant, to: Instant): Flow<List<DrinkLog>> =
        visible().map { list -> list.filter { !it.loggedAt.isBefore(from) && !it.loggedAt.isAfter(to) } }

    override suspend fun get(id: Long): DrinkLog? = rows.value.firstOrNull { it.id == id }

    override suspend fun lastLoggedAt(): Instant? = visible().first().maxOfOrNull { it.loggedAt }

    override suspend fun totalHydratedForDay(day: LocalDate): Milliliters =
        observeLogsForDay(day).first().fold(Milliliters.ZERO) { sum, log -> sum + log.hydrated }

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

class FakeDrinkTypeRepository(initial: List<DrinkType>) : DrinkTypeRepository {
    val rows = MutableStateFlow(initial)

    override fun observeAll(): Flow<List<DrinkType>> = rows

    override fun observeActive(): Flow<List<DrinkType>> = rows.map { list -> list.filter { it.isActive } }

    override suspend fun get(id: Long): DrinkType? = rows.value.firstOrNull { it.id == id }

    override suspend fun upsert(type: DrinkType): Long = type.id

    override suspend fun setActive(id: Long, active: Boolean) = Unit

    override suspend fun reorder(idsInOrder: List<Long>) = Unit

    override suspend fun removeCustom(id: Long): Boolean = false
}

class FakeCupRepository(initial: List<Cup> = emptyList()) : CupRepository {
    val rows = MutableStateFlow(initial)

    override fun observeActive(): Flow<List<Cup>> = rows.map { list -> list.filterNot { it.isArchived } }

    override suspend fun getActive(): List<Cup> = rows.value.filterNot { it.isArchived }

    override suspend fun get(id: Long): Cup? = rows.value.firstOrNull { it.id == id }

    override suspend fun upsert(cup: Cup): Long = cup.id

    override suspend fun reorder(idsInOrder: List<Long>) = Unit

    override suspend fun archive(id: Long) = Unit
}

class FakeProfileRepository(initial: Profile = ProfileDefaults.PROFILE) : ProfileRepository {
    val state = MutableStateFlow(initial)

    override fun observe(): Flow<Profile> = state

    override suspend fun get(): Profile = state.value

    override suspend fun update(transform: (Profile) -> Profile) {
        state.value = transform(state.value)
    }
}

class FakeSettingsRepository(initial: AppSettings = AppSettings(onboardingCompleted = true)) : SettingsRepository {
    val state = MutableStateFlow(initial)

    override fun observe(): Flow<AppSettings> = state

    override suspend fun get(): AppSettings = state.value

    override suspend fun update(transform: (AppSettings) -> AppSettings) {
        state.value = transform(state.value)
    }
}

class FakeAchievementRepository : AchievementRepository {
    private val rows = MutableStateFlow<Map<AchievementId, Achievement>>(emptyMap())

    override fun observeAll(): Flow<List<Achievement>> = rows.map { all(it) }

    override suspend fun getAll(): List<Achievement> = all(rows.value)

    override suspend fun upsert(achievement: Achievement) {
        rows.value = rows.value + (achievement.id to achievement)
    }

    private fun all(map: Map<AchievementId, Achievement>) = AchievementId.entries.map { map[it] ?: Achievement(it) }
}

class FakeReminderScheduler : ReminderScheduler {
    var rescheduleCount = 0

    override suspend fun rescheduleAll() {
        rescheduleCount++
    }

    override suspend fun cancelAll() = Unit
}

class FakeReminderHealthSource(initial: ReminderHealth = ReminderHealth()) : ReminderHealthSource {
    val state = MutableStateFlow(initial)
    var refreshes = 0
    override val health: Flow<ReminderHealth> = state
    override val remindersEnabled = MutableStateFlow(true)

    override fun refresh() {
        refreshes++
    }
}

class FakeBannerDismissals : BannerDismissals {
    override val reminderBannerDismissal = MutableStateFlow<BannerDismissal?>(null)

    override fun dismissReminderBanner(dismissal: BannerDismissal) {
        reminderBannerDismissal.value = dismissal
    }

    override fun clear() {
        reminderBannerDismissal.value = null
    }
}
