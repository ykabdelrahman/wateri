package com.wateri.core.domain.testing

import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.domain.repository.AchievementRepository
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.domain.repository.DrinkTypeRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.model.achievement.Achievement
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.profile.Profile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeProfileRepository(initial: Profile = testProfile()) : ProfileRepository {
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

class FakeCupRepository(initial: List<Cup> = emptyList()) : CupRepository {
    val rows = MutableStateFlow(initial)

    override fun observeActive(): Flow<List<Cup>> = rows.map { list -> active(list) }

    override suspend fun getActive(): List<Cup> = active(rows.value)

    override suspend fun get(id: Long): Cup? = rows.value.firstOrNull { it.id == id }

    override suspend fun upsert(cup: Cup): Long {
        val id = if (cup.id == 0L) (rows.value.maxOfOrNull { it.id } ?: 0L) + 1 else cup.id
        rows.value = rows.value.filterNot { it.id == id } + cup.copy(id = id)
        return id
    }

    override suspend fun reorder(idsInOrder: List<Long>) {
        rows.value =
            rows.value.map { cup ->
                cup.copy(
                    orderIndex =
                        idsInOrder.indexOf(cup.id).takeIf { it >= 0 } ?: cup.orderIndex,
                )
            }
    }

    override suspend fun archive(id: Long) {
        rows.value = rows.value.map { if (it.id == id) it.copy(isArchived = true) else it }
    }

    private fun active(list: List<Cup>) = list.filterNot { it.isArchived }.sortedBy { it.orderIndex }
}

class FakeDrinkTypeRepository(initial: List<DrinkType> = emptyList()) : DrinkTypeRepository {
    val rows = MutableStateFlow(initial)

    override fun observeAll(): Flow<List<DrinkType>> = rows.map { list -> list.sortedBy { it.orderIndex } }

    override fun observeActive(): Flow<List<DrinkType>> = rows.map { list ->
        list.filter { it.isActive }.sortedBy { it.orderIndex }
    }

    override suspend fun get(id: Long): DrinkType? = rows.value.firstOrNull { it.id == id }

    override suspend fun upsert(type: DrinkType): Long {
        val id = if (type.id == 0L) (rows.value.maxOfOrNull { it.id } ?: 0L) + 1 else type.id
        rows.value = rows.value.filterNot { it.id == id } + type.copy(id = id)
        return id
    }

    override suspend fun setActive(id: Long, active: Boolean) {
        rows.value = rows.value.map { if (it.id == id) it.copy(isActive = active) else it }
    }

    override suspend fun reorder(idsInOrder: List<Long>) {
        rows.value =
            rows.value.map { t -> t.copy(orderIndex = idsInOrder.indexOf(t.id).takeIf { it >= 0 } ?: t.orderIndex) }
    }

    /** Archives when [referenced] says so (tests set it), otherwise deletes. */
    var referenced: (Long) -> Boolean = { false }

    override suspend fun removeCustom(id: Long): Boolean {
        val archive = referenced(id)
        rows.value = if (archive) {
            rows.value.map { if (it.id == id && it.isCustom) it.copy(isArchived = true, isActive = false) else it }
        } else {
            rows.value.filterNot { it.id == id && it.isCustom }
        }
        return archive
    }
}

class FakeAchievementRepository : AchievementRepository {
    val rows = MutableStateFlow<Map<AchievementId, Achievement>>(emptyMap())
    var upserts = 0

    /** Makes [upsert] throw, to test failures part-way through a write. */
    var failUpserts = false

    override fun observeAll(): Flow<List<Achievement>> = rows.map { all(it) }

    override suspend fun getAll(): List<Achievement> = all(rows.value)

    override suspend fun upsert(achievement: Achievement) {
        check(!failUpserts) { "achievement write failed" }
        upserts++
        rows.value = rows.value + (achievement.id to achievement)
    }

    private fun all(map: Map<AchievementId, Achievement>) = AchievementId.entries.map { map[it] ?: Achievement(it) }
}

class FakeReminderScheduler : ReminderScheduler {
    var rescheduleCount = 0
    var cancelCount = 0

    override suspend fun rescheduleAll() {
        rescheduleCount++
    }

    override suspend fun cancelAll() {
        cancelCount++
    }
}
