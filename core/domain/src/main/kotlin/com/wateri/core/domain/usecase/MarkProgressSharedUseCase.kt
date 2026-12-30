package com.wateri.core.domain.usecase

import com.wateri.core.model.achievement.AchievementId
import javax.inject.Inject

/** Call after the share sheet completes; unlocks "Progress Shared" (once). Returns newly unlocked ids. */
class MarkProgressSharedUseCase @Inject constructor(private val evaluateAchievements: EvaluateAchievementsUseCase) {
    suspend operator fun invoke(): Set<AchievementId> = evaluateAchievements(progressShared = true)
}
