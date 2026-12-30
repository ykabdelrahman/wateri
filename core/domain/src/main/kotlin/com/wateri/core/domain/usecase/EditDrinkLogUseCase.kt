package com.wateri.core.domain.usecase

import com.wateri.core.domain.hydration.HydrationMath
import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.DrinkTypeRepository
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.unit.Milliliters
import java.time.Instant
import javax.inject.Inject

/**
 * Edits a logged drink. [newDrinkTypeId] = null (or the current type) keeps the snapshot; another type
 * re-snapshots name, icon, colour and factor from it. `hydrated` is recomputed, `goalAtLog` is kept.
 * Returns the updated log, or null when [logId] or the new drink type does not exist.
 */
class EditDrinkLogUseCase @Inject constructor(
    private val logs: DrinkLogRepository,
    private val drinkTypes: DrinkTypeRepository,
    private val evaluateAchievements: EvaluateAchievementsUseCase,
    private val scheduler: ReminderScheduler,
) {
    suspend operator fun invoke(
        logId: Long,
        newVolume: Milliliters,
        newLoggedAt: Instant,
        newDrinkTypeId: Long?,
    ): DrinkLog? {
        require(newVolume.value > 0.0) { "Volume must be positive, was ${newVolume.value}" }
        val current = logs.get(logId) ?: return null
        val retyped = if (newDrinkTypeId == null || newDrinkTypeId == current.drinkTypeId) {
            current
        } else {
            val type = drinkTypes.get(newDrinkTypeId) ?: return null
            current.copy(
                drinkTypeId = type.id,
                cupName = type.name,
                cupIcon = type.icon,
                cupColorHex = type.colorHex,
                hydrationFactor = type.hydrationFactor,
            )
        }
        val updated = retyped.copy(
            volume = newVolume,
            loggedAt = newLoggedAt,
            hydrated = HydrationMath.hydrated(newVolume, retyped.hydrationFactor),
        )
        logs.update(updated)
        evaluateAchievements()
        scheduler.rescheduleAll()
        return updated
    }
}
