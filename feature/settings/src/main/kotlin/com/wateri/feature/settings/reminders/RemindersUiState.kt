package com.wateri.feature.settings.reminders

import com.wateri.core.domain.profile.ProfileDefaults
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.reminder.Reminder
import com.wateri.core.model.reminder.ReminderSettings
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import java.time.DayOfWeek
import java.time.LocalTime

/** One row of the water-level preview: by [time] the user should be at [percent] % ([amount]). */
data class WaterLevelPoint(val time: LocalTime, val percent: Int, val amount: Milliliters)

/**
 * Reminder editor state shared by the reminders screen and its sub-screens (messages, week days,
 * advanced, sounds). [customReminders] are user-added STATIC slots, [defaultReminders] the 16 seeded ones.
 */
data class RemindersUiState(
    val loading: Boolean = true,
    val settings: ReminderSettings = ReminderSettings(),
    val customReminders: List<Reminder> = emptyList(),
    val defaultReminders: List<Reminder> = emptyList(),
    val waterLevelPlan: List<WaterLevelPoint> = emptyList(),
    val intervalCount: Int = 0,
    val goal: Milliliters = ProfileDefaults.PROFILE.goal,
    val volumeUnit: VolumeUnit = VolumeUnit.ML,
    val name: String = "",
    val sticker: CharacterId? = CharacterId.DEFAULT,
    val weekStart: DayOfWeek = DayOfWeek.SUNDAY,
) {
    val snoozeEnabled: Boolean get() = settings.snoozeAfterLogMinutes != null

    /** Minutes shown on the snooze row even while snoozing is off (the value it will use when turned on). */
    val snoozeMinutes: Int get() = settings.snoozeAfterLogMinutes ?: ReminderSettings.DEFAULT_SNOOZE_AFTER_LOG_MINUTES
}
