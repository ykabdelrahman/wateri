package com.wateri.core.model.profile

import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.WeightUnit
import java.time.LocalTime

/**
 * The single user profile. [goal] is either computed from the body inputs or manual ([goalIsManual]).
 * [dayStartAt] is when "today" rolls over (day-reset alarm).
 */
data class Profile(
    val name: String,
    val gender: Gender,
    val weightKg: Double,
    val weightUnit: WeightUnit,
    val activityLevel: ActivityLevel,
    val climate: Climate,
    val goal: Milliliters,
    val goalIsManual: Boolean,
    val volumeUnit: VolumeUnit,
    val characterId: CharacterId,
    val dayStartAt: LocalTime = LocalTime.MIDNIGHT,
)
