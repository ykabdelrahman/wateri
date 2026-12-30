package com.wateri.core.domain.usecase

import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.domain.repository.AchievementRepository
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.model.achievement.Achievement
import com.wateri.core.model.achievement.AchievementId
import javax.inject.Inject

/** Settings → Reset data: deletes all drink history and achievement progress. Profile, cups and settings stay. */
class ResetDataUseCase @Inject constructor(
    private val logs: DrinkLogRepository,
    private val achievements: AchievementRepository,
    private val scheduler: ReminderScheduler,
) {
    suspend operator fun invoke() {
        logs.deleteAll()
        AchievementId.entries.forEach { achievements.upsert(Achievement(it)) }
        scheduler.rescheduleAll()
    }
}
