package com.wateri.core.domain.usecase

import com.wateri.core.domain.backup.BackupCodec
import com.wateri.core.domain.backup.BackupFormatException
import com.wateri.core.domain.backup.BackupSnapshot
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.domain.drink.DrinkPolicy
import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.domain.repository.AchievementRepository
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.DrinkTypeRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.ReminderRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.domain.repository.TransactionRunner
import com.wateri.core.model.drink.Cup
import javax.inject.Inject

/**
 * Replaces local data with a backup: history and static reminders are replaced, cups not in the backup are
 * archived, drink types and achievements are upserted, profile and settings are overwritten. Drink types and cups
 * from older backups follow today's rules ([DrinkPolicy]: alcohol retired, factors capped at 1.0); logs are kept
 * exactly as they were.
 *
 * Safety: the text is decoded before anything is touched, so a bad file changes nothing ([BackupFormatException]).
 * Every database write runs in ONE transaction ([TransactionRunner]), so a failure part-way leaves the old history,
 * cups and reminders exactly as they were. Profile and settings (DataStore) are written only after that
 * transaction committed. The user always ends with at least one active cup.
 */
class RestoreUseCase @Inject constructor(
    private val profiles: ProfileRepository,
    private val settings: SettingsRepository,
    private val reminders: ReminderRepository,
    private val cups: CupRepository,
    private val drinkTypes: DrinkTypeRepository,
    private val logs: DrinkLogRepository,
    private val achievements: AchievementRepository,
    private val codec: BackupCodec,
    private val scheduler: ReminderScheduler,
    private val transactions: TransactionRunner,
) {
    suspend operator fun invoke(text: String): BackupSnapshot {
        val snapshot = codec.decode(text)
        if (snapshot.version > BackupSnapshot.CURRENT_VERSION) {
            throw BackupFormatException("Backup version ${snapshot.version} is newer than this app supports")
        }
        transactions.run { applyDatabase(snapshot) }
        profiles.update { snapshot.profile }
        settings.update { snapshot.appSettings }
        reminders.updateSettings { snapshot.reminderSettings }
        scheduler.rescheduleAll()
        return snapshot
    }

    private suspend fun applyDatabase(snapshot: BackupSnapshot) {
        reminders.getStaticReminders().forEach { reminders.deleteStaticReminder(it.id) }
        snapshot.staticReminders.forEach { reminders.upsertStaticReminder(it) }
        snapshot.drinkTypes.forEach { drinkTypes.upsert(DrinkPolicy.type(it)) }
        restoreCups(snapshot.cups.map(DrinkPolicy::cup))
        logs.deleteAll()
        snapshot.logs.forEach { logs.insert(it) }
        snapshot.achievements.forEach { achievements.upsert(it) }
    }

    /**
     * Local cups the backup lacks are archived, unless the backup has no active cup at all (then they stay). If
     * the result still has no active cup, a default Water cup is added.
     */
    private suspend fun restoreCups(backup: List<Cup>) {
        if (backup.any { !it.isArchived }) {
            val kept = backup.map { it.id }.toSet()
            cups.getActive().filter { it.id !in kept }.forEach { cups.archive(it.id) }
        }
        backup.forEach { cups.upsert(it) }
        if (cups.getActive().isEmpty()) cups.upsert(DefaultCups.all.first().copy(id = NEW_ID, orderIndex = 0))
    }

    private companion object {
        const val NEW_ID = 0L
    }
}
