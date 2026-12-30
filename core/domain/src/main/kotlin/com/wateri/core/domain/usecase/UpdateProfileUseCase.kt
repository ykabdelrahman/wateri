package com.wateri.core.domain.usecase

import com.wateri.core.domain.goal.GoalCalculator
import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.model.profile.Profile
import javax.inject.Inject

/**
 * Applies a profile edit. Unless the result has `goalIsManual`, the goal is recomputed from the body inputs.
 * To set a manual goal: `{ it.copy(goal = x, goalIsManual = true) }`; to go back to automatic: `goalIsManual = false`.
 */
class UpdateProfileUseCase @Inject constructor(
    private val profiles: ProfileRepository,
    private val scheduler: ReminderScheduler,
) {
    suspend operator fun invoke(transform: (Profile) -> Profile): Profile {
        profiles.update { old -> withGoal(transform(old)) }
        scheduler.rescheduleAll()
        return profiles.get()
    }

    companion object {
        fun withGoal(profile: Profile): Profile =
            if (profile.goalIsManual) profile else profile.copy(goal = GoalCalculator(profile))
    }
}
