package com.wateri.core.domain.usecase

import com.wateri.core.domain.hydration.HydrationMath
import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.drink.DrinkLog
import java.time.Clock
import javax.inject.Inject

/** The log that was written plus any achievements it unlocked (for the celebration sheet). */
data class LogDrinkResult(val log: DrinkLog, val newAchievements: Set<AchievementId>)

/**
 * Snapshots the cup/drink and the current daily goal, computes hydration, inserts, evaluates achievements and
 * re-plans reminders.
 */
class LogDrinkUseCase @Inject constructor(
    private val logs: DrinkLogRepository,
    private val profiles: ProfileRepository,
    private val evaluateAchievements: EvaluateAchievementsUseCase,
    private val scheduler: ReminderScheduler,
    private val clock: Clock,
) {
    suspend operator fun invoke(request: LogDrinkRequest): LogDrinkResult {
        require(request.volume.value > 0.0) { "Volume must be positive, was ${request.volume.value}" }
        // No new log counts for more than its volume, whatever an old cup or type still says.
        val factor = request.hydrationFactor.capped()
        val draft = DrinkLog(
            id = 0,
            loggedAt = request.loggedAt ?: clock.instant(),
            volume = request.volume,
            hydrated = HydrationMath.hydrated(request.volume, factor),
            drinkTypeId = request.drinkTypeId,
            cupName = request.name,
            cupIcon = request.icon,
            cupColorHex = request.colorHex,
            hydrationFactor = factor,
            source = request.source,
            notes = request.notes,
            goalAtLog = profiles.get().goal,
        )
        val id = logs.insert(draft)
        val unlocked = evaluateAchievements()
        scheduler.rescheduleAll()
        return LogDrinkResult(draft.copy(id = id), unlocked)
    }
}
