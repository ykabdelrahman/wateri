package com.wateri.core.domain.backup

import com.wateri.core.model.achievement.Achievement
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.reminder.Reminder
import com.wateri.core.model.reminder.ReminderSettings
import java.time.Instant

/** Everything the user owns, as written to / read from a backup file. [logs] include archived rows. */
data class BackupSnapshot(
    val version: Int = CURRENT_VERSION,
    val exportedAt: Instant,
    val profile: Profile,
    val appSettings: AppSettings,
    val reminderSettings: ReminderSettings,
    val staticReminders: List<Reminder>,
    val cups: List<Cup>,
    val drinkTypes: List<DrinkType>,
    val logs: List<DrinkLog>,
    val achievements: List<Achievement>,
) {
    companion object {
        /**
         * 2 added `DrinkLog.goalAtLog` and `AppSettings.firstUseAt`; 3 added `ReminderSettings.alarmClockMode`;
         * 4 added `ReminderSettings.vibrate`, the optional `ReminderSettings.summaryTime` and stores
         * `ReminderSettings.sound` keys. Older files still restore.
         */
        const val CURRENT_VERSION = 4
    }
}
