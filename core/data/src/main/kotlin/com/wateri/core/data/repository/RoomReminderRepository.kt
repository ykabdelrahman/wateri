package com.wateri.core.data.repository

import com.wateri.core.data.datastore.WateriPreferences
import com.wateri.core.data.db.dao.ReminderDao
import com.wateri.core.data.mapper.toEntity
import com.wateri.core.data.mapper.toModel
import com.wateri.core.domain.repository.ReminderRepository
import com.wateri.core.model.reminder.Reminder
import com.wateri.core.model.reminder.ReminderSettings
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Static slots live in Room (`reminder` table); the shared [ReminderSettings] live in DataStore. */
class RoomReminderRepository @Inject constructor(
    private val dao: ReminderDao,
    private val preferences: WateriPreferences,
) : ReminderRepository {
    override fun observeSettings(): Flow<ReminderSettings> = preferences.reminderSettings.flow

    override suspend fun getSettings(): ReminderSettings = preferences.reminderSettings.get()

    override suspend fun updateSettings(transform: (ReminderSettings) -> ReminderSettings) =
        preferences.reminderSettings.update(transform)

    override fun observeStaticReminders(): Flow<List<Reminder>> = dao.observeAll().map { rows ->
        rows.map { it.toModel() }
    }

    override suspend fun getStaticReminders(): List<Reminder> = dao.getAll().map { it.toModel() }

    override suspend fun upsertStaticReminder(reminder: Reminder): Long =
        upsertedId(reminder.id, dao.upsert(reminder.toEntity()))

    override suspend fun deleteStaticReminder(id: Long) = dao.delete(id)
}
