package com.wateri.core.notifications

import com.wateri.core.common.time.AppClock
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.drink.Cup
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

val ZONE: ZoneId = ZoneId.of("Africa/Cairo")

fun at(text: String): Instant = LocalDateTime.parse(text).atZone(ZONE).toInstant()

fun Instant.local(): String = atZone(ZONE).toLocalDateTime().toString()

class FakeClock(var now: Instant = at("2026-10-21T09:00")) : AppClock {
    override fun now(): Instant = now

    override fun zone(): ZoneId = ZONE
}

fun profile(goal: Double = 2_000.0, name: String = "Sam") = Profile(
    name = name,
    gender = Gender.entries.first(),
    weightKg = 70.0,
    weightUnit = WeightUnit.entries.first(),
    activityLevel = ActivityLevel.entries.first(),
    climate = Climate.entries.first(),
    goal = Milliliters(goal),
    goalIsManual = true,
    volumeUnit = VolumeUnit.ML,
    characterId = CharacterId.DEFAULT,
)

fun cup(id: Long, volume: Double, name: String = "Water") = Cup(
    id = id,
    orderIndex = id.toInt(),
    name = name,
    volume = Milliliters(volume),
    icon = Cup.DEFAULT_ICON,
    colorHex = Cup.DEFAULT_COLOR_HEX,
    drinkTypeId = 1,
    hydrationFactor = HydrationFactor.WATER,
)
