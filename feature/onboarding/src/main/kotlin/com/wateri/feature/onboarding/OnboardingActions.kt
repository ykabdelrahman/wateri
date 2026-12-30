package com.wateri.feature.onboarding

import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.WeightUnit

/** Event callbacks of the stateless onboarding UI; [None] for previews. */
data class OnboardingActions(
    val onContinue: () -> Unit = {},
    val onBack: () -> Unit = {},
    val onValuePageChange: (Int) -> Unit = {},
    val onChooseCompanion: (CharacterId) -> Unit = {},
    val onSkipTour: () -> Unit = {},
    val onNameChange: (String) -> Unit = {},
    val onGenderSelect: (Gender) -> Unit = {},
    val onWeightChange: (Double) -> Unit = {},
    val onWeightUnitChange: (WeightUnit) -> Unit = {},
    val onActivitySelect: (ActivityLevel) -> Unit = {},
    val onClimateSelect: (Climate) -> Unit = {},
    val onVolumeUnitChange: (VolumeUnit) -> Unit = {},
    val onGoalOverride: (Milliliters?) -> Unit = {},
    val onNotificationsAsked: () -> Unit = {},
) {
    companion object {
        val None = OnboardingActions()
    }
}
