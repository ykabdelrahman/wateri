package com.wateri.core.data.backup

import com.wateri.core.data.mapper.enumValueOrDefault
import com.wateri.core.model.achievement.Achievement
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.drink.DrinkLogSource
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.reminder.Reminder
import com.wateri.core.model.unit.Milliliters
import java.time.Instant
import java.time.LocalTime

internal fun Reminder.toDto() = ReminderDto(id, timeOfDay.toString(), isEnabled, isDefault)

internal fun ReminderDto.toModel() = Reminder(id, LocalTime.parse(time), isEnabled, isDefault)

internal fun Cup.toDto() =
    CupDto(id, orderIndex, name, volume.value, icon, colorHex, drinkTypeId, hydrationFactor.value, isArchived)

internal fun CupDto.toModel() = Cup(
    id = id,
    orderIndex = orderIndex,
    name = name,
    volume = Milliliters(volumeMl),
    icon = icon,
    colorHex = colorHex,
    drinkTypeId = drinkTypeId,
    hydrationFactor = HydrationFactor(hydrationFactor),
    isArchived = isArchived,
)

internal fun DrinkType.toDto() = DrinkTypeDto(
    id, name, icon, colorHex, hydrationFactor.value, caffeineMgPer100ml, isActive, orderIndex, isCustom, isArchived,
)

internal fun DrinkTypeDto.toModel() = DrinkType(
    id = id,
    name = name,
    icon = icon,
    colorHex = colorHex,
    hydrationFactor = HydrationFactor(hydrationFactor),
    caffeineMgPer100ml = caffeineMgPer100ml,
    isActive = isActive,
    orderIndex = orderIndex,
    isCustom = isCustom,
    isArchived = isArchived,
)

internal fun DrinkLog.toDto() = DrinkLogDto(
    id = id,
    loggedAt = loggedAt.toString(),
    volumeMl = volume.value,
    hydratedMl = hydrated.value,
    drinkTypeId = drinkTypeId,
    cupName = cupName,
    cupIcon = cupIcon,
    cupColorHex = cupColorHex,
    hydrationFactor = hydrationFactor.value,
    source = source.name,
    notes = notes,
    isArchived = isArchived,
    goalAtLogMl = goalAtLog?.value,
)

internal fun DrinkLogDto.toModel() = DrinkLog(
    id = id,
    loggedAt = Instant.parse(loggedAt),
    volume = Milliliters(volumeMl),
    hydrated = Milliliters(hydratedMl),
    drinkTypeId = drinkTypeId,
    cupName = cupName,
    cupIcon = cupIcon,
    cupColorHex = cupColorHex,
    hydrationFactor = HydrationFactor(hydrationFactor),
    source = enumValueOrDefault(source, DrinkLogSource.APP),
    notes = notes,
    isArchived = isArchived,
    goalAtLog = goalAtLogMl?.let(::Milliliters),
)

internal fun Achievement.toDto() = AchievementDto(id.name, unlockedAt?.toString(), progress)

/** Null for ids this version does not know. */
internal fun AchievementDto.toModelOrNull(): Achievement? = AchievementId.entries.firstOrNull { it.name == id }
    ?.let { Achievement(it, unlockedAt?.let(Instant::parse), progress.coerceIn(0f, 1f)) }
