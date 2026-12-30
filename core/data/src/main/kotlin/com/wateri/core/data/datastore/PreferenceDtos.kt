package com.wateri.core.data.datastore

import kotlinx.serialization.Serializable

/** JSON shapes stored in DataStore and in backups. Every field has a default so old payloads still decode. */
@Serializable
data class ProfileDto(
    val name: String = "",
    val gender: String = "MALE",
    val weightKg: Double = 70.0,
    val weightUnit: String = "KG",
    val activityLevel: String = "MODERATE",
    val climate: String = "TEMPERATE",
    val goalMl: Double = 0.0,
    val goalIsManual: Boolean = false,
    val volumeUnit: String = "ML",
    val characterId: String = "female0",
    val dayStartAt: String = "00:00",
)

@Serializable
data class AppSettingsDto(
    val themeId: String = "ocean",
    val darkMode: String = "SYSTEM",
    val homeLayout: String = "CHARACTER",
    val colorFill: Boolean = true,
    val groupFillByType: Boolean = true,
    val waterFillTilt: Boolean = true,
    /** Retired setting (the indicator was never drawn); kept so old DataStore and backup payloads keep their shape. */
    val waterLevelIndicator: Boolean = false,
    val shakeToUndo: Boolean = false,
    val showCalendar: Boolean = true,
    /** Null until first stored: the locale's first day of the week (`WeekendDays`). */
    val weekStart: String? = null,
    val soundsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val achievementNotifications: Boolean = true,
    val notificationStickers: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val firstUseAt: String? = null,
)

@Serializable
data class ReminderMessageDto(
    val id: Long,
    val text: String,
    val isActive: Boolean = true,
    val isCustom: Boolean = false,
)

@Serializable
data class ReminderSettingsDto(
    val isEnabled: Boolean = true,
    val type: String = "STATIC",
    val start: String = "08:00",
    val end: String = "19:00",
    val intervalMinutes: Int = 60,
    val weekDays: List<String> = listOf("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"),
    val stopAtGoal: Boolean = false,
    val snoozeAfterLogMinutes: Int? = 30,
    val summaryEnabled: Boolean = true,
    val messages: List<ReminderMessageDto>? = null,
    /**
     * A `ReminderSound.key`. Null (files and DataStore from before backup version 4) and the old picker's `sound_*`
     * ids are read through `ReminderSound.fromKey`, so they still restore.
     */
    val soundId: String? = null,
    /** Added in backup version 3. */
    val alarmClockMode: String = "AUTO",
    /** Added in backup version 4. */
    val vibrate: Boolean = true,
    /** "HH:mm", added in backup version 4. Null (never chosen, or an older file) = the summary follows [end]. */
    val summaryTime: String? = null,
)
