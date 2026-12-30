package com.wateri.core.domain.usecase

import com.wateri.core.domain.achievement.AchievementEvaluator
import com.wateri.core.domain.achievement.AchievementInput
import com.wateri.core.domain.repository.AchievementRepository
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.domain.time.DayWindow
import com.wateri.core.model.achievement.Achievement
import com.wateri.core.model.achievement.AchievementId
import java.time.Clock
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/**
 * Re-evaluates every achievement from the stored history, persists unlocks and progress, and returns the ids
 * unlocked by this call. Pass [progressShared] = true after the user shared their progress.
 */
class EvaluateAchievementsUseCase @Inject constructor(
    private val logs: DrinkLogRepository,
    private val profiles: ProfileRepository,
    private val cups: CupRepository,
    private val settings: SettingsRepository,
    private val achievements: AchievementRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(progressShared: Boolean = false): Set<AchievementId> {
        val now = clock.instant()
        val profile = profiles.get()
        val stored = achievements.getAll().associateBy { it.id }
        val input = AchievementInput(
            logs = logs.observeLogsBetween(Instant.EPOCH, ALL_TIME_END).first(),
            goal = profile.goal,
            today = DayWindow.dayOf(now, profile.dayStartAt, clock.zone),
            dayStartAt = profile.dayStartAt,
            zone = clock.zone,
            cups = cups.getActive(),
            firstUseDate = settings.get().firstUseAt?.let { DayWindow.dayOf(it, profile.dayStartAt, clock.zone) },
            progressShared = progressShared,
            alreadyUnlocked = stored.values.filter { it.isUnlocked }.map { it.id }.toSet(),
        )
        val unlocked = AchievementEvaluator.newlyUnlocked(input)
        AchievementEvaluator.progress(input).forEach { (id, progress) ->
            val previous = stored[id]
            val updated = when {
                previous?.isUnlocked == true -> null
                id in unlocked -> Achievement(id, unlockedAt = now, progress = 1f)
                previous?.progress != progress -> Achievement(id, progress = progress)
                else -> null
            }
            updated?.let { achievements.upsert(it) }
        }
        return unlocked
    }

    companion object {
        /** Upper bound for "all logs" queries (far future, still representable in epoch millis). */
        val ALL_TIME_END: Instant = Instant.parse("9999-12-31T23:59:59Z")
    }
}
