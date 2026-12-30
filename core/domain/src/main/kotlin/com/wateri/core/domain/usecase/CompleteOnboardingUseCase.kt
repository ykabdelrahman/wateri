package com.wateri.core.domain.usecase

import com.wateri.core.domain.goal.GoalCalculator
import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.WeightUnit
import java.time.Clock
import javax.inject.Inject

/** Answers collected by onboarding. [goalOverride] = the user changed the revealed goal (becomes manual). */
data class OnboardingAnswers(
    val name: String,
    val gender: Gender,
    val weightKg: Double,
    val weightUnit: WeightUnit,
    val activityLevel: ActivityLevel,
    val climate: Climate,
    val volumeUnit: VolumeUnit = VolumeUnit.ML,
    val characterId: CharacterId = CharacterId.DEFAULT,
    val goalOverride: Milliliters? = null,
)

/**
 * Saves the profile with its computed goal, marks onboarding done, records `AppSettings.firstUseAt` (only if not
 * already set) and schedules the default reminders.
 */
class CompleteOnboardingUseCase @Inject constructor(
    private val profiles: ProfileRepository,
    private val settings: SettingsRepository,
    private val scheduler: ReminderScheduler,
    private val clock: Clock,
) {
    suspend operator fun invoke(answers: OnboardingAnswers): Profile {
        profiles.update { current ->
            val updated = current.copy(
                name = answers.name.trim(),
                gender = answers.gender,
                weightKg = answers.weightKg,
                weightUnit = answers.weightUnit,
                activityLevel = answers.activityLevel,
                climate = answers.climate,
                volumeUnit = answers.volumeUnit,
                characterId = answers.characterId,
            )
            answers.goalOverride?.let { updated.copy(goal = it, goalIsManual = true) }
                ?: updated.copy(goal = GoalCalculator(updated), goalIsManual = false)
        }
        settings.update { it.copy(onboardingCompleted = true, firstUseAt = it.firstUseAt ?: clock.instant()) }
        scheduler.rescheduleAll()
        return profiles.get()
    }

    companion object {
        /** The goal the "Calculating daily goal" step should reveal for [answers]. */
        fun previewGoal(answers: OnboardingAnswers, base: Profile): Milliliters = GoalCalculator(
            base.copy(
                gender = answers.gender,
                weightKg = answers.weightKg,
                activityLevel = answers.activityLevel,
                climate = answers.climate,
            ),
        )
    }
}
