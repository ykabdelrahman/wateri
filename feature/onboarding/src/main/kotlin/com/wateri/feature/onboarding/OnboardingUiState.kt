package com.wateri.feature.onboarding

import com.wateri.core.domain.goal.GoalCalculator
import com.wateri.core.domain.profile.ProfileDefaults
import com.wateri.core.domain.usecase.OnboardingAnswers
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.core.model.profile.GoalBreakdown
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.WeightUnit

/**
 * Everything the onboarding flow shows. [forward] tells the step transition which way to slide.
 * [goal] is the calculated goal (or the user's manual override) revealed on [OnboardingStep.GOAL].
 */
data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.WELCOME,
    val forward: Boolean = true,
    val valuePage: Int = 0,
    val characterId: CharacterId = CharacterId.DEFAULT,
    val name: String = "",
    val gender: Gender? = null,
    val weightKg: Double = DEFAULT_WEIGHT_KG,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val activityLevel: ActivityLevel? = null,
    val climate: Climate = Climate.TEMPERATE,
    val volumeUnit: VolumeUnit = VolumeUnit.ML,
    val goal: Milliliters = Milliliters.ZERO,
    val goalOverride: Milliliters? = null,
    val checksDone: Int = 0,
    val notificationsAsked: Boolean = false,
    val completing: Boolean = false,
    val finished: Boolean = false,
) {
    val canContinue: Boolean
        get() = when (step) {
            OnboardingStep.GENDER -> gender != null
            OnboardingStep.ACTIVITY -> activityLevel != null
            OnboardingStep.CALCULATING -> false
            else -> !completing
        }

    val revealedGoal: Milliliters get() = goalOverride ?: goal

    /** The answers so far as a profile, for the "How is this calculated?" sheet. */
    val previewProfile: Profile
        get() = answers().let {
            ProfileDefaults.PROFILE.copy(
                gender = it.gender,
                weightKg = it.weightKg,
                weightUnit = it.weightUnit,
                activityLevel = it.activityLevel,
                climate = it.climate,
                volumeUnit = it.volumeUnit,
                goal = revealedGoal,
                goalIsManual = goalOverride != null,
            )
        }

    /** How the suggested goal for [previewProfile] is put together. */
    val goalBreakdown: GoalBreakdown get() = GoalCalculator.breakdown(previewProfile)

    fun answers(): OnboardingAnswers = OnboardingAnswers(
        name = name,
        characterId = characterId,
        gender = gender ?: Gender.OTHER,
        weightKg = weightKg,
        weightUnit = weightUnit,
        activityLevel = activityLevel ?: ActivityLevel.MODERATE,
        climate = climate,
        volumeUnit = volumeUnit,
        goalOverride = goalOverride,
    )

    companion object {
        const val DEFAULT_WEIGHT_KG = 70.0
        const val VALUE_PAGES = 3
        const val CALCULATION_CHECKS = 3
        const val MAX_NAME_LENGTH = 30
    }
}
