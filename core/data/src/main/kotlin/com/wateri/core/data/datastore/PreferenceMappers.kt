package com.wateri.core.data.datastore

import com.wateri.core.data.mapper.enumValueOrDefault
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.appearance.DarkMode
import com.wateri.core.model.appearance.HomeLayout
import com.wateri.core.model.appearance.ThemeId
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.reminder.AlarmClockMode
import com.wateri.core.model.reminder.ReminderDefaults
import com.wateri.core.model.reminder.ReminderMessage
import com.wateri.core.model.reminder.ReminderSettings
import com.wateri.core.model.reminder.ReminderSound
import com.wateri.core.model.reminder.ReminderType
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.WeightUnit
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime

fun Profile.toDto() = ProfileDto(
    name = name,
    gender = gender.name,
    weightKg = weightKg,
    weightUnit = weightUnit.name,
    activityLevel = activityLevel.name,
    climate = climate.name,
    goalMl = goal.value,
    goalIsManual = goalIsManual,
    volumeUnit = volumeUnit.name,
    characterId = characterId.value,
    dayStartAt = dayStartAt.toString(),
)

fun ProfileDto.toModel() = Profile(
    name = name,
    gender = enumValueOrDefault(gender, Gender.MALE),
    weightKg = weightKg,
    weightUnit = enumValueOrDefault(weightUnit, WeightUnit.KG),
    activityLevel = enumValueOrDefault(activityLevel, ActivityLevel.MODERATE),
    climate = enumValueOrDefault(climate, Climate.TEMPERATE),
    goal = Milliliters(goalMl),
    goalIsManual = goalIsManual,
    volumeUnit = enumValueOrDefault(volumeUnit, VolumeUnit.ML),
    characterId = characterId.takeIf { it.isNotBlank() }?.let(::CharacterId) ?: CharacterId.DEFAULT,
    dayStartAt = parseTime(dayStartAt, LocalTime.MIDNIGHT),
)

fun AppSettings.toDto() = AppSettingsDto(
    themeId = themeId.value,
    darkMode = darkMode.name,
    homeLayout = homeLayout.name,
    colorFill = colorFill,
    groupFillByType = groupFillByType,
    waterFillTilt = waterFillTilt,
    shakeToUndo = shakeToUndo,
    showCalendar = showCalendar,
    weekStart = weekStart.name,
    soundsEnabled = soundsEnabled,
    hapticsEnabled = hapticsEnabled,
    achievementNotifications = achievementNotifications,
    notificationStickers = notificationStickers,
    onboardingCompleted = onboardingCompleted,
    firstUseAt = firstUseAt?.toString(),
)

fun AppSettingsDto.toModel(defaultWeekStart: DayOfWeek = DayOfWeek.SUNDAY) = AppSettings(
    themeId = themeId.takeIf { it.isNotBlank() }?.let(::ThemeId) ?: ThemeId.DEFAULT,
    darkMode = enumValueOrDefault(darkMode, DarkMode.SYSTEM),
    homeLayout = enumValueOrDefault(homeLayout, HomeLayout.CHARACTER),
    colorFill = colorFill,
    groupFillByType = groupFillByType,
    waterFillTilt = waterFillTilt,
    shakeToUndo = shakeToUndo,
    showCalendar = showCalendar,
    weekStart = enumValueOrDefault(weekStart, defaultWeekStart),
    soundsEnabled = soundsEnabled,
    hapticsEnabled = hapticsEnabled,
    achievementNotifications = achievementNotifications,
    notificationStickers = notificationStickers,
    onboardingCompleted = onboardingCompleted,
    firstUseAt = firstUseAt?.let { runCatching { Instant.parse(it) }.getOrNull() },
)

fun ReminderSettings.toDto() = ReminderSettingsDto(
    isEnabled = isEnabled,
    type = type.name,
    start = start.toString(),
    end = end.toString(),
    intervalMinutes = intervalMinutes,
    weekDays = weekDays.sorted().map { it.name },
    stopAtGoal = stopAtGoal,
    snoozeAfterLogMinutes = snoozeAfterLogMinutes,
    summaryEnabled = summaryEnabled,
    messages = messages.map { ReminderMessageDto(it.id, it.text, it.isActive, it.isCustom) },
    soundId = sound.key,
    alarmClockMode = alarmClockMode.name,
    vibrate = vibrate,
    summaryTime = summaryTime?.toString(),
)

/** Out-of-range values fall back to the model defaults instead of failing the whole settings object. */
fun ReminderSettingsDto.toModel(): ReminderSettings {
    val defaults = ReminderSettings()
    return ReminderSettings(
        isEnabled = isEnabled,
        type = enumValueOrDefault(type, ReminderType.STATIC),
        start = parseTime(start, defaults.start),
        end = parseTime(end, defaults.end),
        intervalMinutes = intervalMinutes.takeIf { it in ReminderSettings.ALLOWED_INTERVAL_MINUTES }
            ?: defaults.intervalMinutes,
        weekDays = weekDays.mapNotNull { name -> DayOfWeek.entries.firstOrNull { it.name == name } }.toSet(),
        stopAtGoal = stopAtGoal,
        snoozeAfterLogMinutes = snoozeAfterLogMinutes?.takeIf { it > 0 },
        summaryEnabled = summaryEnabled,
        summaryTime = summaryTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() },
        messages =
            messages?.map { ReminderMessage(it.id, it.text, it.isActive, it.isCustom) } ?: ReminderDefaults.MESSAGES,
        sound = ReminderSound.fromKey(soundId),
        vibrate = vibrate,
        alarmClockMode = enumValueOrDefault(alarmClockMode, AlarmClockMode.AUTO),
    )
}

private fun parseTime(text: String, fallback: LocalTime): LocalTime = runCatching {
    LocalTime.parse(text)
}.getOrDefault(fallback)
