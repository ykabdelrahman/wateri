package com.wateri.core.domain.testing

import com.wateri.core.domain.repository.ReminderRepository
import com.wateri.core.model.reminder.Reminder
import com.wateri.core.model.reminder.ReminderSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeReminderRepository : ReminderRepository {
    val settings = MutableStateFlow(ReminderSettings())
    val statics = MutableStateFlow<List<Reminder>>(emptyList())

    override fun observeSettings(): Flow<ReminderSettings> = settings

    override suspend fun getSettings(): ReminderSettings = settings.value

    override suspend fun updateSettings(transform: (ReminderSettings) -> ReminderSettings) {
        settings.value = transform(settings.value)
    }

    override fun observeStaticReminders(): Flow<List<Reminder>> = statics

    override suspend fun getStaticReminders(): List<Reminder> = statics.value

    override suspend fun upsertStaticReminder(reminder: Reminder): Long {
        val id = if (reminder.id == 0L) (statics.value.maxOfOrNull { it.id } ?: 0L) + 1 else reminder.id
        statics.value = (statics.value.filterNot { it.id == id } + reminder.copy(id = id)).sortedBy { it.timeOfDay }
        return id
    }

    override suspend fun deleteStaticReminder(id: Long) {
        statics.value = statics.value.filterNot { it.id == id }
    }
}
