package com.wateri.core.data.mapper

import com.wateri.core.data.db.entity.AchievementEntity
import com.wateri.core.data.db.entity.CupEntity
import com.wateri.core.data.db.entity.DrinkLogEntity
import com.wateri.core.data.db.entity.DrinkTypeEntity
import com.wateri.core.data.db.entity.ReminderEntity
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

fun DrinkLogEntity.toModel() = DrinkLog(
    id = id,
    loggedAt = Instant.ofEpochMilli(loggedAt),
    volume = Milliliters(volumeMl),
    hydrated = Milliliters(hydratedMl),
    drinkTypeId = drinkTypeId,
    cupName = cupName,
    cupIcon = cupIcon,
    cupColorHex = cupColorHex,
    hydrationFactor = HydrationFactor(hydrationFactor.coerceIn(HydrationFactor.RANGE)),
    source = enumValueOrDefault(source, DrinkLogSource.APP),
    notes = notes,
    isArchived = isArchived,
    goalAtLog = goalAtLogMl?.takeIf { it.isFinite() && it > 0.0 }?.let(::Milliliters),
)

fun DrinkLog.toEntity() = DrinkLogEntity(
    id = id,
    loggedAt = loggedAt.toEpochMilli(),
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

fun CupEntity.toModel() = Cup(
    id = id,
    orderIndex = orderIndex,
    name = name,
    volume = Milliliters(volumeMl),
    icon = icon,
    colorHex = colorHex,
    drinkTypeId = drinkTypeId,
    hydrationFactor = HydrationFactor(hydrationFactor.coerceIn(HydrationFactor.RANGE)),
    isArchived = isArchived,
)

fun Cup.toEntity() = CupEntity(
    id = id,
    orderIndex = orderIndex,
    name = name,
    volumeMl = volume.value,
    icon = icon,
    colorHex = colorHex,
    drinkTypeId = drinkTypeId,
    hydrationFactor = hydrationFactor.value,
    isArchived = isArchived,
)

fun DrinkTypeEntity.toModel() = DrinkType(
    id = id,
    name = name,
    icon = icon,
    colorHex = colorHex,
    hydrationFactor = HydrationFactor(hydrationFactor.coerceIn(HydrationFactor.RANGE)),
    caffeineMgPer100ml = caffeineMgPer100ml,
    isActive = isActive,
    orderIndex = orderIndex,
    isCustom = isCustom,
    isArchived = isArchived,
)

fun DrinkType.toEntity() = DrinkTypeEntity(
    id = id,
    name = name,
    icon = icon,
    colorHex = colorHex,
    hydrationFactor = hydrationFactor.value,
    caffeineMgPer100ml = caffeineMgPer100ml,
    isActive = isActive,
    orderIndex = orderIndex,
    isCustom = isCustom,
    isArchived = isArchived,
)

fun ReminderEntity.toModel() = Reminder(
    id = id,
    timeOfDay = LocalTime.ofSecondOfDay(timeOfDaySeconds.toLong().coerceIn(0, SECONDS_PER_DAY - 1)),
    isEnabled = isEnabled,
    isDefault = isDefault,
)

fun Reminder.toEntity() = ReminderEntity(
    id = id,
    timeOfDaySeconds = timeOfDay.toSecondOfDay(),
    isEnabled = isEnabled,
    isDefault = isDefault,
)

/** Null for rows whose id no longer exists in [AchievementId]. */
fun AchievementEntity.toModelOrNull(): Achievement? {
    val achievementId = AchievementId.entries.firstOrNull { it.name == id } ?: return null
    return Achievement(achievementId, unlockedAt?.let(Instant::ofEpochMilli), progress.coerceIn(0f, 1f))
}

fun Achievement.toEntity() =
    AchievementEntity(id = id.name, unlockedAt = unlockedAt?.toEpochMilli(), progress = progress)

private const val SECONDS_PER_DAY = 86_400L

internal inline fun <reified E : Enum<E>> enumValueOrDefault(name: String?, default: E): E =
    enumValues<E>().firstOrNull { it.name == name } ?: default
