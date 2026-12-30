package com.wateri.core.domain.usecase

import com.wateri.core.domain.backup.BackupCodec
import com.wateri.core.domain.backup.BackupSnapshot
import com.wateri.core.domain.repository.AchievementRepository
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.DrinkTypeRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.ReminderRepository
import com.wateri.core.domain.repository.SettingsRepository
import java.time.Clock
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Builds a versioned backup of everything (archived logs and cups excluded) and returns the encoded text. */
class BackupUseCase @Inject constructor(
    private val profiles: ProfileRepository,
    private val settings: SettingsRepository,
    private val reminders: ReminderRepository,
    private val cups: CupRepository,
    private val drinkTypes: DrinkTypeRepository,
    private val logs: DrinkLogRepository,
    private val achievements: AchievementRepository,
    private val codec: BackupCodec,
    private val clock: Clock,
) {
    suspend fun snapshot(): BackupSnapshot = BackupSnapshot(
        exportedAt = clock.instant(),
        profile = profiles.get(),
        appSettings = settings.get(),
        reminderSettings = reminders.getSettings(),
        staticReminders = reminders.getStaticReminders(),
        cups = cups.getActive(),
        drinkTypes = drinkTypes.observeAll().first(),
        logs = logs.observeLogsBetween(Instant.EPOCH, EvaluateAchievementsUseCase.ALL_TIME_END).first(),
        achievements = achievements.getAll(),
    )

    suspend operator fun invoke(): String = codec.encode(snapshot())
}
