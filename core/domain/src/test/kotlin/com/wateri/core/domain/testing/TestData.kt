package com.wateri.core.domain.testing

import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.drink.Cup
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
import java.time.LocalDateTime
import java.time.ZoneId

val TEST_ZONE: ZoneId = ZoneId.of("Africa/Cairo")

fun instantAt(text: String): Instant = LocalDateTime.parse(text).atZone(TEST_ZONE).toInstant()

fun drinkLog(
    id: Long = 0,
    volume: Double = 250.0,
    factor: Double = 1.0,
    at: Instant = instantAt("2026-10-21T10:00"),
    drinkTypeId: Long = 3,
    archived: Boolean = false,
    cupName: String = "Water",
    goal: Double? = null,
) = DrinkLog(
    id = id,
    loggedAt = at,
    volume = Milliliters(volume),
    hydrated = Milliliters(volume * factor),
    drinkTypeId = drinkTypeId,
    cupName = cupName,
    cupIcon = "small_water",
    cupColorHex = "#3498db",
    hydrationFactor = HydrationFactor(factor),
    source = DrinkLogSource.APP,
    isArchived = archived,
    goalAtLog = goal?.let(::Milliliters),
)

fun cup(id: Long, volume: Double = 250.0, drinkTypeId: Long = 3, factor: Double = 1.0, name: String = "Water") = Cup(
    id = id,
    orderIndex = id.toInt(),
    name = name,
    volume = Milliliters(volume),
    icon = "small_water",
    colorHex = "#3498db",
    drinkTypeId = drinkTypeId,
    hydrationFactor = HydrationFactor(factor),
)

fun testProfile(goal: Double = 2_000.0, manual: Boolean = false) = Profile(
    name = "Sam",
    gender = Gender.MALE,
    weightKg = 70.2,
    weightUnit = WeightUnit.KG,
    activityLevel = ActivityLevel.MODERATE,
    climate = Climate.TEMPERATE,
    goal = Milliliters(goal),
    goalIsManual = manual,
    volumeUnit = VolumeUnit.ML,
    characterId = CharacterId.DEFAULT,
)
