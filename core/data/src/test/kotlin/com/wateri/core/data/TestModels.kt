package com.wateri.core.data

import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.drink.DrinkLogSource
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.WeightUnit
import java.time.Instant
import java.time.LocalTime

val SAMPLE_PROFILE = Profile(
    name = "Sam",
    gender = Gender.BREASTFEEDING,
    weightKg = 61.5,
    weightUnit = WeightUnit.LB,
    activityLevel = ActivityLevel.LIGHT,
    climate = Climate.HOT,
    goal = Milliliters(3_150.0),
    goalIsManual = true,
    volumeUnit = VolumeUnit.UK_OZ,
    characterId = CharacterId("robot2"),
    dayStartAt = LocalTime.of(4, 30),
)

val SAMPLE_LOG = DrinkLog(
    id = 7,
    loggedAt = Instant.parse("2026-10-21T08:15:30.123Z"),
    volume = Milliliters(330.0),
    hydrated = Milliliters(297.0),
    drinkTypeId = 1,
    cupName = "Mug, big",
    cupIcon = "small_coffee",
    cupColorHex = "#483521",
    hydrationFactor = HydrationFactor(0.9),
    source = DrinkLogSource.WIDGET,
    notes = "after gym",
    isArchived = true,
    goalAtLog = Milliliters(2_700.0),
)
