package com.wateri.core.domain.profile

import com.wateri.core.domain.goal.GoalCalculator
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.WeightUnit

/** The profile used before onboarding completes: 70 kg, moderate, temperate, computed goal, ml. */
object ProfileDefaults {
    val PROFILE: Profile by lazy {
        val base = Profile(
            name = "",
            gender = Gender.MALE,
            weightKg = 70.0,
            weightUnit = WeightUnit.KG,
            activityLevel = ActivityLevel.MODERATE,
            climate = Climate.TEMPERATE,
            goal = Milliliters.ZERO,
            goalIsManual = false,
            volumeUnit = VolumeUnit.ML,
            characterId = CharacterId.DEFAULT,
        )
        base.copy(goal = GoalCalculator(base))
    }
}
