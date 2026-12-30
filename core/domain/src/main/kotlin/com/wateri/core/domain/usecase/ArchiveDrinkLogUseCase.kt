package com.wateri.core.domain.usecase

import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.domain.repository.DrinkLogRepository
import javax.inject.Inject

/** Soft-deletes one log (history "delete"), then re-evaluates achievements and re-plans reminders. */
class ArchiveDrinkLogUseCase @Inject constructor(
    private val logs: DrinkLogRepository,
    private val evaluateAchievements: EvaluateAchievementsUseCase,
    private val scheduler: ReminderScheduler,
) {
    /** Returns false when [logId] does not exist or is already archived (nothing changes then). */
    suspend operator fun invoke(logId: Long): Boolean {
        val log = logs.get(logId)?.takeUnless { it.isArchived } ?: return false
        logs.archive(log.id)
        evaluateAchievements()
        scheduler.rescheduleAll()
        return true
    }
}
