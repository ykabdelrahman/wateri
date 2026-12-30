package com.wateri.feature.settings

import com.wateri.core.domain.profile.ProfileDefaults
import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.domain.repository.DrinkTypeRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.ReminderRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.reminder.Reminder
import com.wateri.core.model.reminder.ReminderDefaults
import com.wateri.core.model.reminder.ReminderSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeReminderRepository : ReminderRepository {
    val settings = MutableStateFlow(ReminderSettings())
    val slots = MutableStateFlow(
        (ReminderDefaults.STATIC_TIMES.map { it to true } + ReminderDefaults.DISABLED_STATIC_TIMES.map { it to false })
            .sortedBy { it.first }
            .mapIndexed { i, (time, on) -> Reminder(id = i + 1L, timeOfDay = time, isEnabled = on, isDefault = true) },
    )
    private var nextId = 100L

    override fun observeSettings(): Flow<ReminderSettings> = settings

    override suspend fun getSettings(): ReminderSettings = settings.value

    override suspend fun updateSettings(transform: (ReminderSettings) -> ReminderSettings) {
        settings.value = transform(settings.value)
    }

    override fun observeStaticReminders(): Flow<List<Reminder>> = slots

    override suspend fun getStaticReminders(): List<Reminder> = slots.value

    override suspend fun upsertStaticReminder(reminder: Reminder): Long {
        val id = if (reminder.id == 0L) nextId++ else reminder.id
        slots.value = slots.value.filterNot { it.id == id } + reminder.copy(id = id)
        return id
    }

    override suspend fun deleteStaticReminder(id: Long) {
        slots.value = slots.value.filterNot { it.id == id }
    }
}

class FakeProfileRepository(initial: Profile = ProfileDefaults.PROFILE) : ProfileRepository {
    val state = MutableStateFlow(initial)

    override fun observe(): Flow<Profile> = state

    override suspend fun get(): Profile = state.value

    override suspend fun update(transform: (Profile) -> Profile) {
        state.value = transform(state.value)
    }
}

class FakeSettingsRepository : SettingsRepository {
    val state = MutableStateFlow(AppSettings(onboardingCompleted = true))

    override fun observe(): Flow<AppSettings> = state

    override suspend fun get(): AppSettings = state.value

    override suspend fun update(transform: (AppSettings) -> AppSettings) {
        state.value = transform(state.value)
    }
}

class FakeCupRepository(initial: List<Cup> = emptyList()) : CupRepository {
    val rows = MutableStateFlow(initial)
    var lastOrder: List<Long>? = null
    private var nextId = 50L

    override fun observeActive(): Flow<List<Cup>> = rows.map { list ->
        list.filterNot { it.isArchived }.sortedBy { it.orderIndex }
    }

    override suspend fun getActive(): List<Cup> = rows.value.filterNot { it.isArchived }.sortedBy { it.orderIndex }

    override suspend fun get(id: Long): Cup? = rows.value.firstOrNull { it.id == id }

    override suspend fun upsert(cup: Cup): Long {
        val id = if (cup.id == 0L) nextId++ else cup.id
        rows.value = rows.value.filterNot { it.id == id } + cup.copy(id = id)
        return id
    }

    override suspend fun reorder(idsInOrder: List<Long>) {
        lastOrder = idsInOrder
        rows.value = rows.value.map { cup -> cup.copy(orderIndex = idsInOrder.indexOf(cup.id).coerceAtLeast(0)) }
    }

    override suspend fun archive(id: Long) {
        rows.value = rows.value.map { if (it.id == id) it.copy(isArchived = true) else it }
    }
}

class FakeDrinkTypeRepository(initial: List<DrinkType>) : DrinkTypeRepository {
    val rows = MutableStateFlow(initial)
    private var nextId = 1_000L

    override fun observeAll(): Flow<List<DrinkType>> = rows.map { list -> list.sortedBy { it.orderIndex } }

    override fun observeActive(): Flow<List<DrinkType>> = observeAll().map { list -> list.filter { it.isActive } }

    override suspend fun get(id: Long): DrinkType? = rows.value.firstOrNull { it.id == id }

    override suspend fun upsert(type: DrinkType): Long {
        val id = if (type.id == 0L) nextId++ else type.id
        rows.value = rows.value.filterNot { it.id == id } + type.copy(id = id)
        return id
    }

    override suspend fun setActive(id: Long, active: Boolean) {
        rows.value = rows.value.map { if (it.id == id) it.copy(isActive = active) else it }
    }

    override suspend fun reorder(idsInOrder: List<Long>) {
        rows.value = rows.value.map { type ->
            val at = idsInOrder.indexOf(type.id)
            if (at < 0) type else type.copy(orderIndex = at)
        }
    }

    /** Ids a log or cup points at: removing them archives instead of deleting. */
    var referencedIds: Set<Long> = emptySet()

    override suspend fun removeCustom(id: Long): Boolean {
        val archive = id in referencedIds
        rows.value = if (archive) {
            rows.value.map { if (it.id == id && it.isCustom) it.copy(isArchived = true, isActive = false) else it }
        } else {
            rows.value.filterNot { it.id == id && it.isCustom }
        }
        return archive
    }
}

class FakeReminderScheduler : ReminderScheduler {
    var rescheduleCount = 0

    /** Thrown by the next reschedules when set. */
    var failure: Exception? = null

    override suspend fun rescheduleAll() {
        failure?.let { throw it }
        rescheduleCount++
    }

    override suspend fun cancelAll() = Unit
}
